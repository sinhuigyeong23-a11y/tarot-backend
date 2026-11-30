package com.springProject.tarot.dto.user;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
public class UserSignupRequest {
    private String userName;
    private String userPw;
    private String name;
    private String birthDay;
    private String birthTime;
    private String gender;
}
