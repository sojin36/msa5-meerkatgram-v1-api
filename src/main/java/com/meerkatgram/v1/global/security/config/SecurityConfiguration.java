package com.meerkatgram.v1.global.security.config;

import com.meerkatgram.v1.global.security.filter.JwtAuthenticationFilter;
import com.meerkatgram.v1.global.security.jwt.JwtProvider;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tools.jackson.databind.ObjectMapper;

@Configuration // Spring boot가 `@Bean` 메소드를 자동으로 관리하고 의존성 주입할 수 있도록 지정하는 클래스 레벨의 어노테이션
@EnableWebSecurity // 해당 클래스를 Spring Security로 등록해서 사용하겠다.
@EnableMethodSecurity // 메소드 레벨 권한 제어 활성화
public class SecurityConfiguration {
    @Bean // 메소드의 반환하는 객체를 Spring Boot가 Bean으로 등록해서 자동으로 관리
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity, JwtProvider jwtProvider, JwtProperties jwtProperties, ObjectMapper objectMapper) {
        return httpSecurity
                .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // 세션 비활성
                .httpBasic(AbstractHttpConfigurer::disable) // 화면 생성 기능 비활성화
                .formLogin(AbstractHttpConfigurer::disable) // 폰 로그인 기능 비활성화
                .logout(AbstractHttpConfigurer::disable) // 기본 로그아웃 기능 비활성화
                .csrf(AbstractHttpConfigurer::disable) // CSRF 토근인증 비활성화

                // 컨트롤러에 도착하기 전에 Access Token 확인 필터를 실행
                .addFilterBefore(
                        new JwtAuthenticationFilter(jwtProvider, jwtProperties, objectMapper), // 실행할 필터 인스턴스
                        UsernamePasswordAuthenticationFilter.class // 해당 필터에서 생성한 인증 정보 객체의 리터럴
                )
                .authorizeHttpRequests(request -> request.anyRequest().permitAll()) // 인증 여부와 무관하게 모든 요청 통과
                .build();
    }
}
