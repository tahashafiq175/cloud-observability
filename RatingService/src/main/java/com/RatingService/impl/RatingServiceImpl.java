package com.RatingService.impl;

import com.RatingService.entities.Hotel;
import com.RatingService.entities.Rating;
import com.RatingService.repository.RatingRepository;
import com.RatingService.service.RatingService;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.baggage.Baggage;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Slf4j
@Service
public class RatingServiceImpl implements RatingService {

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    RestTemplate restTemplate;

    private final Tracer tracer =
            GlobalOpenTelemetry.getTracer("RatingService");

    @Override
    public Rating create(Rating rating) {
        return ratingRepository.save(rating);
    }

    @Override
    public List<Rating> getRatingByUserId(String userId) {
        return ratingRepository.findByUserId(userId);
    }

    @Override
    public List<Rating> findAll() {
        return ratingRepository.findAll();
    }

    @Override
    public List<Rating> getRatingByHotelId(String hotelId) {
        Span span = tracer.spanBuilder("getRatingByHotelId").startSpan();
        try (Scope scope = span.makeCurrent()) {
            String userId = Baggage.current().getEntryValue("userId");
            logSampling("RATING SERVICE", span, userId);
            /*
             * This attribute is deliberately placed on the span so you
             * can compare what the application sees with Jaeger.
             */
            if (userId != null) {span.setAttribute("baggage.userId", userId);}
            span.setAttribute("thread.name", Thread.currentThread().getName());
            log.info("🔥 RatingService → HotelService | userId={} | thread={}", userId, Thread.currentThread().getName());
            restTemplate.getForObject("""
                    http://127.0.0.1:8082/hotels/1a285652-adda-48fc-8589-704de27c81c2""", Hotel.class);
            return ratingRepository.findByHotelId(hotelId);}
        catch (Exception ex) {
            span.recordException(ex);
            span.setStatus(StatusCode.ERROR, ex.getMessage());
            throw ex;
        } finally {
            span.end();}}

    private void logSampling(String location, Span span, String userId) {SpanContext spanContext = span.getSpanContext();
        boolean valid = spanContext.isValid();
        boolean sampled = valid && spanContext.isSampled();
        String traceId = valid ? spanContext.getTraceId() : "NO-TRACE";
        String spanId = valid ? spanContext.getSpanId() : "NO-SPAN";
        String traceFlags = valid ? String.format("0x%02x", spanContext.getTraceFlags().asByte()) : "NO-FLAGS";
        log.info("""

                ============================================================
                🔥 RATING SERVICE — CONTEXT + SAMPLING
                Location       : {}
                Thread         : {}
                Trace ID       : {}
                Span ID        : {}
                Valid          : {}
                Sampled        : {}
                Trace Flags    : {}
                Baggage userId : {}
                ============================================================
                """,
                location, Thread.currentThread().getName(), traceId, spanId, valid, sampled, traceFlags, userId);}}
