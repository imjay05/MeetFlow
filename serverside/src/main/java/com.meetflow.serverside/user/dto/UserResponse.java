package com.meetflow.serverside.user.dto;

import com.meetflow.serverside.user.entity.Role;
import com.meetflow.serverside.user.entity.User;

import java.time.Instant;

public record UserResponse(Long id, 
                           String fullName, 
                           String email, 
                           Role role, 
                           boolean active, 
                           String timezone, 
                           Instant createdAt) {
    
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), 
                                user.getFullName(), 
                                user.getEmail(), 
                                user.getRole(), 
                                user.isActive(), 
                                user.getTimezone(), 
                                user.getCreatedAt()
        );
    }
}