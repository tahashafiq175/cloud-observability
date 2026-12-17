package com.UserService.entity;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "userDb")
public class User {

    @Id
    private String userId;
    private String userName;
    private String email;
    private String about;

    @Transient
    private List<Rating> ratings=new ArrayList<>();
}
