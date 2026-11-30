package com.springProject.tarot.entity;

import com.springProject.tarot.enums.UserRole;
import jakarta.persistence.Entity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name="users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="username", nullable = false, unique = true, length = 50)
    private String userName;

    @Column(name="password", nullable = false, length = 255)
    private String userPw;

    @Column(name="name", nullable = false, length = 50)
    private String name;

    @Column(name="birthdate", columnDefinition = "CHAR(8)")
    private String birthDay;

    @Column(name="birthtime", columnDefinition = "CHAR(4)")
    private String birthTime;

    @Column(name="gender", length = 10)
    private String gender;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @Builder
    public User(String userName, String userPw, String name, String birthDay, String birthTime, String gender, UserRole role) {
        this.userName = userName;
        this.userPw = userPw;
        this.name = name;
        this.birthDay = birthDay;
        this.birthTime = birthTime;
        this.gender = gender;
        this.role = role != null ? role : UserRole.USER;
    }

    public void update(String name, String birthDay, String birthTime) {
        if (name != null && !name.isBlank()) this.name = name;
        if (birthDay != null && !birthDay.isBlank()) this.birthDay = birthDay;
        if (birthTime != null && !birthTime.isBlank()) this.birthTime = birthTime;
    }

}
