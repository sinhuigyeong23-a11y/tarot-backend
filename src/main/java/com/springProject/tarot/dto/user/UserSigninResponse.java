package com.springProject.tarot.dto.user;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserSigninResponse {
    private Long userId;
    private String userName;
    private String name;
    private String token;
}
