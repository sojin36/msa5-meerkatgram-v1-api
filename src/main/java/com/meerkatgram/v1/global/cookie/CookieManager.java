package com.meerkatgram.v1.global.cookie;

import com.meerkatgram.v1.global.cookie.config.CookieProperties;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CookieManager {
    private final CookieProperties cookieProperties;
    private final JwtProperties jwtProperties;

    /**
     * 리프레시 토큰 쿠키에 저장
     * @param refreshToken 저장할 리프레시 토큰
     */
    public void setRefreshTokenCookie(HttpServletResponse response, String refreshToken) {
        this.addCookie(
                response,
                cookieProperties.refreshTokenName(),
                refreshToken,
                jwtProperties.refreshTokenExpiry() / 1000,
                "/api/auth/reissue-token"
        );
    }

    /**
     * Request Header에서 리프레시 토큰 쿠키의 값을 추추
     * @param request
     * @return 쿠키 값(없으면 empty)
     * */

    //리퀘스트 객체에서 쿠키를 어떻게 가져오는가
    public Optional<String> getRefreshToken(HttpServletRequest request){
        // 쿠키 존재 여부 체크
        if (request.getCookies() == null){
            return Optional.empty();
        }

        // 리프레시 토큰 추출
        return Arrays.stream(request.getCookies()) // `Cookie[]`을 Stream으로 변경
                // Cookie[] 스트림에서 쿠키명이 `리프레시토큰 쿠키명` 과 일치한 Cookie 객체를 찾기
                .filter(cookie -> cookie.getName().equals(cookieProperties.refreshTokenName()))
                .findFirst().map(Cookie::getValue); // 쿠키 값만 추출
    }

    /**
     * 리프레시 토큰 쿠키 제거 (주의: 쿠키를 생성할 때와 같은 쿠키명과 경로를 사용해야 제거가 된다.)
     * - 제거의 원리는 기존의 쿠리를 새로운 쿠키 정보로 덮어쓰기하는 것이다.
     * @param response 리퀘스트 객체
     * */

    public void removeRefreshToken(HttpServletResponse response){
        this.addCookie(response, cookieProperties.refreshTokenName(), null, 0, "/api/auth/reisse-token");

    }

    /**
     * 쿠키를 설정하고 Response에 추가
     * @param name 쿠키명
     * @param value 쿠키값
     * @param maxAge 쿠키 유효 시간(초 단위)
     * @param path 쿠키 전송 허가 Path
     */
    private void addCookie(HttpServletResponse response, String name, String value, int maxAge, String path) {
        Cookie cookie = new Cookie(name, value); // 해당 이름과 값으로 쿠키 인스턴스 생성
        cookie.setPath(path); // 쿠키를 설정한 path에서만 보내도록 하는 설정
        cookie.setSecure(cookieProperties.secure()); // 시큐어 설정
        cookie.setHttpOnly(true); // HTTP Only 설정
        cookie.setMaxAge(maxAge); // 쿠키 유효 시간 설정(초 단위)

        response.addCookie(cookie);
    }
}