package com.springProject.tarot.service;

import com.springProject.tarot.common.CustomException;
import com.springProject.tarot.config.JwtTokenProvider;
import com.springProject.tarot.dto.user.UserSigninRequest;
import com.springProject.tarot.dto.user.UserSigninResponse;
import com.springProject.tarot.dto.user.UserSignupRequest;
import com.springProject.tarot.dto.user.UserUpdateRequest;
import com.springProject.tarot.entity.User;
import com.springProject.tarot.enums.ResultCode;
import com.springProject.tarot.enums.UserRole;
import com.springProject.tarot.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public Long signup(UserSignupRequest request) {
        if (userRepository.existsByUserName(request.getUserName())) {
            throw new CustomException(ResultCode.DUPLICATE_USERNAME);
        }

        User user = User.builder()
                .userName(request.getUserName())
                .userPw(passwordEncoder.encode(request.getUserPw()))
                .name(request.getName())
                .birthDay(request.getBirthDay())
                .birthTime(request.getBirthTime())
                .gender(request.getGender()) 
                .role(UserRole.USER)
                .build();

        return userRepository.save(user).getId();
    }

    @Transactional(readOnly = true)
    public UserSigninResponse signin(UserSigninRequest request) {
        User user = userRepository.findByUserName(request.getUserName())
                .orElseThrow(() -> new CustomException(ResultCode.USER_NOT_FOUND));

        if (!passwordEncoder.matches(request.getUserPw(), user.getUserPw())) {
            throw new CustomException(ResultCode.UNAUTHORIZED);
        }

        String token = jwtTokenProvider.generateToken(user.getId(), user.getUserName());

        return new UserSigninResponse(user.getId(), user.getUserName(), user.getName(), token);
    }

    @Transactional
    public void updateProfile(Long userId, UserUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(ResultCode.USER_NOT_FOUND));
        user.update(request.getName(), request.getBirthDay(), request.getBirthTime());
    }

}