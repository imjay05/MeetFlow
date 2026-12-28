package com.meetflow.serverside.user.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(name = "uk_users_email", columnNames = "email"),
        indexes = @Index(name = "idx_users_role_active", columnList = "role, active"))
@Getter
@Setter
@NoArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, length = 255) 
    private String email;
    
    @Column(nullable = false, length = 100) 
    private String passwordHash;
    
    @Enumerated(EnumType.STRING) 
    @Column(nullable = false, length = 20) 
    private Role role;
    
    @Column(nullable = false) 
    private boolean active = true;
    
    @Column(nullable = false, length = 60) 
    private String timezone = "UTC";
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;
}
