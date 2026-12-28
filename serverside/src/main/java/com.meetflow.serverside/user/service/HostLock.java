package com.meetflow.serverside.user.service;

import com.meetflow.serverside.common.exception.UnauthorizedException;
import com.meetflow.serverside.user.entity.User;
import com.meetflow.serverside.user.repository.UserRepository;
import org.springframework.stereotype.Component;

@Component
public class HostLock {
    private final UserRepository users;
    
    public HostLock(UserRepository users) { 
        this.users = users; 
    }
    
    public User acquire(Long hostId) { 
        return users.findByIdForUpdate(hostId)
                .orElseThrow(() -> new UnauthorizedException("Account not found")); 
    }
}
