package com.springProject.tarot.dto.user;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class UserSigninRequest {
    private String userName;
    private String userPw;

}
