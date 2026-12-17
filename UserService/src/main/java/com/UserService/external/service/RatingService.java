package com.UserService.external.service;
import com.UserService.entity.Rating;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "RATINGSERVICE",
        url="${rating.service.url}")
public interface RatingService {
    @GetMapping("/ratings/getByUserId/{userId}")
    public Rating[] getRatingById(@PathVariable String userId);
}
