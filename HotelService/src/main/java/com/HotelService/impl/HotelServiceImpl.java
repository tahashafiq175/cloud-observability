package com.HotelService.impl;

import com.HotelService.entities.Hotel;
import com.HotelService.exceptions.ResourceNotFoundException;
import com.HotelService.repository.HotelRepository;
import com.HotelService.services.HotelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class HotelServiceImpl implements HotelService {
    @Autowired
    private HotelRepository hotelRepository;

    @Override
    public Hotel create(Hotel hotel) {
        return hotelRepository.save(hotel);
    }

    @Override
    public List<Hotel> getAll() {
        return List.of();
    }

    @Override
    public Hotel getById(String id) {
        return hotelRepository.findById(id).orElseThrow(() ->new  ResourceNotFoundException("Resource with desired id does not exists"));
    }
}
