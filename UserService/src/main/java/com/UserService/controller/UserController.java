package com.UserService.controller;

import com.UserService.Service.UserService;
import com.UserService.entity.User;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/users")
@Slf4j
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        userService.saveUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }


    @GetMapping
    public ResponseEntity<List<User>> findAll() {
        return ResponseEntity.ok(userService.findAll());
    }

    int retryCount = 1;

    @GetMapping("/{userId}")
//    @CircuitBreaker(name="ratingHotelBreaker",fallbackMethod = "ratingHotelFallback")
//    @Retry(name="ratingHotelBreaker",fallbackMethod = "ratingHotelFallback"
//    @RateLimiter(name="ratingHotelLimiter",fallbackMethod = "ratingHotelFallback")
    public ResponseEntity<User> findById(@PathVariable String userId) throws ExecutionException,
            InterruptedException {
//        log.info("retryCount {} ",retryCount);
//        retryCount++;



        CompletableFuture<User> byId = userService.findById(userId);

        User user = byId.get();
        return ResponseEntity.ok(user);
    }


    //creating fall back method for CircuitBreaker


}
