package com.meerkatgram.v1.domain.auth.controller;


import com.meerkatgram.v1.domain.auth.request.LoginRequestDTO;
import com.meerkatgram.v1.domain.auth.response.AuthResponseDTO;
import com.meerkatgram.v1.domain.auth.service.AuthService;
import com.meerkatgram.v1.global.cookie.CookieManager;
import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final CookieManager cookieManager;

    @PostMapping("/login")
    public ResponseEntity<GlobalResponseDTO<AuthResponseDTO>> login(
            @Valid @RequestBody LoginRequestDTO loginRequestDTO,
            HttpServletResponse response
    ){
        AuthResponseDTO result = authService.login(loginRequestDTO);

        cookieManager.setRefreshTokenCookie(response, result.refreshToken());

        return ResponseEntity.ok(GlobalResponseDTO.success(result));
    }

    @PostMapping("/reissue-token")
    public ResponseEntity<GlobalResponseDTO<AuthResponseDTO>> reissue (
            HttpServletRequest request,
            //클라이언트가 보낸 요청 정보 (URL, 헤더, 쿠키, 파라미터, IP 등)
            HttpServletResponse response
            //클라이언트에게 보낼 응답 (상태 코드, 헤더, 쿠키, 본문)
    ) {
        //쿠키에서 리프레시 토큰 획득
        String refreshToken = cookieManager.getRefreshToken(request)
                .orElseThrow(()-> new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "리프레시 토큰 없음"));

        // 서비스 호출
        AuthResponseDTO result = authService.reissue(refreshToken);

        // 리프레시 토큰 쿠기에 저장
        cookieManager.setRefreshTokenCookie(response, result.refreshToken());

        return ResponseEntity.ok(GlobalResponseDTO.success(result));
    }

    @PreAuthorize("isAuthenticated()") // 로그인 한 요청만 통과
    @PostMapping("/logout")
    public ResponseEntity<GlobalResponseDTO<Void>> logout(
            Authentication authentication, // Spring Security에서 생성한 인증 정보 객체
            HttpServletResponse response
    ){
        // 인증 정보 객체에서 userId를 획득
        long userId = Long.parseLong(authentication.getName());

        // 로그아웃 처리 서비스 호출
        authService.logout(userId);

        // Cookie에 저장한 리프레시 토큰 파기
        cookieManager.removeRefreshToken(response);

        return ResponseEntity.ok(GlobalResponseDTO.success());

    }
}
