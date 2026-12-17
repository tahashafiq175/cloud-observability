package com.UserService.Service;

import com.UserService.entity.User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public interface UserService {
    public User saveUser(User user);
    public CompletableFuture<User>  findById(String userId);
    public List<User>  findAll();
}
