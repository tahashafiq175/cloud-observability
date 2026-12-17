package com.RatingService.service;

import com.RatingService.entities.Rating;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public interface RatingService {
    public Rating create(Rating rating);
    public List<Rating> getRatingByUserId(String userId);
    public List<Rating> findAll();
    public List<Rating> getRatingByHotelId(String hotelId);
}
