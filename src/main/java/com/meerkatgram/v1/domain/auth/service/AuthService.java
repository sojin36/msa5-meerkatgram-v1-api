package com.meerkatgram.v1.domain.auth.service;

import com.meerkatgram.v1.domain.auth.request.LoginRequestDTO;
import com.meerkatgram.v1.domain.auth.response.AuthResponseDTO;
import com.meerkatgram.v1.domain.user.entity.User;
import com.meerkatgram.v1.domain.user.mapper.UserMapper;
import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import com.meerkatgram.v1.global.security.jwt.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    public AuthResponseDTO login(LoginRequestDTO loginRequestDTO) {
        // 이메일로 유저 정보를 획득 & 가입 여부 체크
        User user = userMapper.findByEmail(loginRequestDTO.email())
                .orElseThrow(() ->
                        new BusinessException(CustomErrorCode.LOGIN_FAILED_ERROR, "아이디와 비밀번호를 확인해주세요.")
                );

        // 탈퇴 여부 확인
        if(user.getIsWithdraw()) {
            throw new BusinessException(CustomErrorCode.LOGIN_FAILED_ERROR, "탈퇴한 회원입니다.");
        }

        // 비밀번호 체크
        if(!passwordEncoder.matches(loginRequestDTO.password(), user.getPassword())) {
            throw new BusinessException(CustomErrorCode.LOGIN_FAILED_ERROR, "아이디와 비밀번호를 확인해주세요.");
        }

        // 토큰 생성
        String accessToken = jwtProvider.generateAccessToken(user.getId(), user.getRole());
        String refreshToken = jwtProvider.generateRefreshToken(user.getId(), user.getRole());


        // 리프레시 토큰 DB 저장
        userMapper.updateRefreshToken(user.getId(), refreshToken);

        // 컨트롤러에 유저정보와 토큰 반환
        return AuthResponseDTO.from(user, accessToken, refreshToken);
    }
}
