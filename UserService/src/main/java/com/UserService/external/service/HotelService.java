package com.UserService.external.service;

import com.UserService.entity.Hotel;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "HOTELSERVICE",
url="${hotel.service.url}")
//url="http://localhost:8082")
public interface HotelService {
    @GetMapping("/hotels/{hotelId}")
    public Hotel getHotelById(@PathVariable  String hotelId);
}
