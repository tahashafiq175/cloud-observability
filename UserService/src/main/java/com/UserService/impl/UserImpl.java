
package com.UserService.impl;

import com.UserService.Service.UserService;
import com.UserService.entity.Hotel;
import com.UserService.entity.Rating;
import com.UserService.entity.User;
import com.UserService.exception.ResourceNotFoundException;
import com.UserService.external.service.HotelService;
import com.UserService.external.service.RatingService;
import com.UserService.repository.UserRepository;
import com.UserService.metric.UserMetrics;

import io.github.resilience4j.timelimiter.annotation.TimeLimiter;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.baggage.Baggage;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

@Service
@Slf4j
public class UserImpl implements UserService {

    private final RatingService ratingService;

    private final UserMetrics userMetrics;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HotelService hotelService;

    private final Tracer tracer =
            GlobalOpenTelemetry.getTracer("UserService");

    public UserImpl(
            RatingService ratingService,
            UserMetrics userMetrics
    ) {
        this.ratingService = ratingService;
        this.userMetrics = userMetrics;
    }

    @Override
    public User saveUser(User user) {
        return userRepository.save(user);
    }

    @Override
    @TimeLimiter(
            name = "ratingHotelTimeLimiter",
            fallbackMethod = "ratingHotelFallback"
    )
    public CompletableFuture<User> findById(String userId) {

        log.info("User with id {} is requesting services", userId);

        userMetrics.RequestCounter();

        long startTime = System.nanoTime();

        // ------------------------------------------------
        // 1. CAPTURE CURRENT CONTEXT AND ADD BAGGAGE
        // ------------------------------------------------

        Baggage baggage = Baggage.builder()
                .put("userId", userId)
                .build();

        Context parentContext =
                baggage.storeInContext(Context.current());

        // ------------------------------------------------
        // 2. CREATE MAIN OPERATION SPAN
        // ------------------------------------------------

        // If the Java agent has already created an HTTP
        // server span, this becomes its child.
        // Otherwise, it becomes a root span.

        Span userSpan = tracer.spanBuilder("findUser")
                .setParent(parentContext)
                .startSpan();

        Context userContext = parentContext.with(userSpan);

        // ------------------------------------------------
        // 3. EXECUTE ASYNCHRONOUS OPERATION
        // ------------------------------------------------

        return CompletableFuture.supplyAsync(
                userContext.wrapSupplier(() -> {

                    try {

                        logContext("INSIDE ASYNC");

                        // --------------------------------
                        // 4. FIND USER IN MONGODB
                        // --------------------------------

                        User user = userRepository.findById(userId)
                                .orElseThrow(() ->
                                        new ResourceNotFoundException(
                                                "User not found: " + userId
                                        )
                                );

                        // --------------------------------
                        // 5. CALL RATING SERVICE
                        // --------------------------------

                        Rating[] ratings;

                        Span ratingSpan =
                                tracer.spanBuilder("getRatings")
                                        .startSpan();

                        try (Scope ratingScope =
                                     ratingSpan.makeCurrent()) {

                            logContext("RATING SERVICE CALL");

                            log.info(
                                    "Calling Rating Service for user {}",
                                    userId
                            );

                            ratings =
                                    ratingService.getRatingById(userId);

                            if (ratings == null) {
                                ratings = new Rating[0];
                            }

                        } catch (Exception e) {

                            log.error(
                                    "Rating Service call failed for user {}",
                                    userId,
                                    e
                            );

                            userMetrics.FailCounter();

                            ratingSpan.recordException(e);

                            ratingSpan.setAttribute(
                                    "failure.causing.service",
                                    "RatingService"
                            );

                            ratingSpan.setStatus(
                                    StatusCode.ERROR,
                                    "Rating Service failed"
                            );

                            throw e;

                        } finally {

                            ratingSpan.end();
                        }

                        // --------------------------------
                        // 6. CONVERT RATINGS INTO LIST
                        // --------------------------------

                        List<Rating> allRatings =
                                new ArrayList<>(
                                        Arrays.asList(ratings)
                                );

                        // --------------------------------
                        // 7. CALL HOTEL SERVICE
                        // --------------------------------

                        log.info(
                                "Calling Hotel Service for {} ratings",
                                allRatings.size()
                        );

                        for (Rating rating : allRatings) {

                            Span hotelSpan =
                                    tracer.spanBuilder("getHotel")
                                            .startSpan();

                            try (Scope hotelScope =
                                         hotelSpan.makeCurrent()) {

                                logContext("HOTEL SERVICE CALL");

                                Hotel hotel =
                                        hotelService.getHotelById(
                                                rating.getHotelId()
                                        );

                                rating.setHotel(hotel);

                            } catch (Exception e) {

                                log.error(
                                        "Hotel Service call failed for hotel {}",
                                        rating.getHotelId(),
                                        e
                                );

                                userMetrics.FailCounter();

                                hotelSpan.recordException(e);

                                hotelSpan.setAttribute(
                                        "failure.causing.service",
                                        "HotelService"
                                );

                                hotelSpan.setStatus(
                                        StatusCode.ERROR,
                                        "Hotel Service failed"
                                );

                                throw e;

                            } finally {

                                hotelSpan.end();
                            }
                        }

                        // --------------------------------
                        // 8. ATTACH RATINGS TO USER
                        // --------------------------------

                        user.setRatings(allRatings);

                        logContext("ASYNC OPERATION FINISHED");

                        return user;

                    } catch (Exception e) {

                        // Record application-level failures
                        // on the main operation span.

                        userSpan.recordException(e);

                        userSpan.setStatus(
                                StatusCode.ERROR,
                                "User operation failed"
                        );

                        throw new CompletionException(e);

                    } finally {

                        // --------------------------------
                        // 9. RECORD TOTAL DURATION
                        // --------------------------------

                        long totalDuration =
                                System.nanoTime() - startTime;

                        double durationMs =
                                totalDuration / 1_000_000.0;

                        userMetrics.userRequestDuration.record(
                                durationMs
                        );

                        log.info(
                                "Total UserService request duration: {} ms",
                                durationMs
                        );

                        // End parent span after all work finishes.
                        userSpan.end();
                    }
                })
        );
    }

    @Override
    public List<User> findAll() {
        return List.of();
    }

    // ------------------------------------------------
    // 10. OPENTELEMETRY CONTEXT DEBUGGING
    // ------------------------------------------------

    private void logContext(String location) {

        Span currentSpan = Span.current();

        io.opentelemetry.api.trace.SpanContext spanContext =
                currentSpan.getSpanContext();

        boolean valid = spanContext.isValid();

        boolean sampled =
                valid && spanContext.isSampled();

        String traceId =
                valid ? spanContext.getTraceId() : "NO-TRACE";

        String spanId =
                valid ? spanContext.getSpanId() : "NO-SPAN";

        String traceFlags =
                valid
                        ? String.format(
                        "0x%02x",
                        spanContext.getTraceFlags().asByte()
                )
                        : "NO-FLAGS";

        String traceState =
                valid
                        ? spanContext.getTraceState().toString()
                        : "NO-TRACESTATE";

        String baggageUserId =
                Baggage.current().getEntryValue("userId");

        log.info(
                """

                ============================================================
                OPENTELEMETRY CONTEXT + SAMPLING
                Location       : {}
                Thread         : {}
                Trace ID       : {}
                Span ID        : {}
                Valid          : {}
                Sampled        : {}
                Trace Flags    : {}
                Trace State    : {}
                Baggage userId : {}
                ============================================================

                """,
                location,
                Thread.currentThread().getName(),
                traceId,
                spanId,
                valid,
                sampled,
                traceFlags,
                traceState,
                baggageUserId
        );
    }

    // ------------------------------------------------
    // 11. RESILIENCE4J FALLBACK
    // ------------------------------------------------

    public CompletableFuture<User> ratingHotelFallback(
            String userId,
            Throwable ex
    ) {

        // Unwrap exceptions originating from CompletableFuture.
        Throwable actualException = ex;

        while ((actualException instanceof CompletionException
                || actualException instanceof ExecutionException)
                && actualException.getCause() != null) {

            actualException = actualException.getCause();
        }

        log.error(
                "Rating/Hotel fallback executed for user {}. Cause: {}",
                userId,
                actualException.getMessage(),
                actualException
        );

        // A missing user is a business error, not a
        // downstream-service failure.
        if (actualException instanceof ResourceNotFoundException) {

            return CompletableFuture.failedFuture(
                    actualException
            );
        }

        // Create fallback span.
        Span fallbackSpan =
                tracer.spanBuilder("ratingHotelFallback")
                        .startSpan();

        try (Scope fallbackScope =
                     fallbackSpan.makeCurrent()) {

            fallbackSpan.setAttribute(
                    "user.id",
                    userId
            );

            fallbackSpan.setAttribute(
                    "exception.type",
                    actualException.getClass().getSimpleName()
            );

            fallbackSpan.setAttribute(
                    "fallback.executed",
                    true
            );

            fallbackSpan.recordException(actualException);

            fallbackSpan.setStatus(
                    StatusCode.ERROR,
                    "Rating/Hotel fallback executed"
            );

        } finally {

            fallbackSpan.end();
        }

        // Degraded response for downstream failures.
        // This is a placeholder fallback response.
        User fallbackUser = User.builder()
                .userId(userId)
                .email("fallback@gmail.com")
                .userName("Fallback User")
                .ratings(Collections.emptyList())
                .build();

        return CompletableFuture.completedFuture(
                fallbackUser
        );
    }
}
