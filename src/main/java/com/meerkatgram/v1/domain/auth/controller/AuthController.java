package com.meerkatgram.v1.domain.auth.controller;


import com.meerkatgram.v1.domain.auth.request.LoginRequestDTO;
import com.meerkatgram.v1.domain.auth.response.AuthResponseDTO;
import com.meerkatgram.v1.domain.auth.service.AuthService;
import com.meerkatgram.v1.global.cookie.CookieManager;
import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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
}
