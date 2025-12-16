package com.synkup.campus.model;

import com.synkup.campus.model.enums.AccountStatus;
import com.synkup.campus.model.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    private String id;
    
    @Indexed(unique = true)
    private String email;
    
    private String phone;
    
    private String password;
    
    private UserRole role;
    
    private AccountStatus status;
    
    private boolean emailVerified;
    
    private LocalDateTime lastLogin;
    
    private int failedLoginAttempts;
    
    private LocalDateTime accountLockedUntil;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}

