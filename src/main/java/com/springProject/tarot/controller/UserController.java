package com.springProject.tarot.controller;

import com.springProject.tarot.common.ApiResponse;
import com.springProject.tarot.config.UserPrincipal;
import com.springProject.tarot.dto.user.UserSigninRequest;
import com.springProject.tarot.dto.user.UserSigninResponse;
import com.springProject.tarot.dto.user.UserSignupRequest;
import com.springProject.tarot.dto.user.UserUpdateRequest;
import com.springProject.tarot.enums.ResultCode;
import com.springProject.tarot.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/auth/signup")
    public ApiResponse<Long> signup(@RequestBody UserSignupRequest request) {
        Long savedUserId = userService.signup(request);
        return ApiResponse.success(ResultCode.CREATED, savedUserId);
    }

    @PostMapping("/auth/signin")
    public ApiResponse<UserSigninResponse> signin(@RequestBody UserSigninRequest reqeust) {
        UserSigninResponse response = userService.signin(reqeust);
        return ApiResponse.success(response);
    }

    @PutMapping("/me")
    public ApiResponse<Void> updateProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody UserUpdateRequest request) {
        userService.updateProfile(principal.getId(), request);
        return ApiResponse.success(null);
    }
}
