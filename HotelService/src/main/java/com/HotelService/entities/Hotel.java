package com.HotelService.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "hotels")
public class Hotel {
    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String hotelId;
    private String name;
    private String location;
    private String about;
}
