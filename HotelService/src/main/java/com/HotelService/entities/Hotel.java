package com.HotelService.entities;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor


@Builder
@Document(collection = "hotelDb")
public class Hotel {
    @Id
    private String hotelId;
    private String name;
    private String location;
    private String about;
}
