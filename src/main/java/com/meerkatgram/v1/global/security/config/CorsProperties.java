package com.meerkatgram.v1.global.security.config;


import org.springframework.boot.context.properties.ConfigurationProperties;
import java.util.List;

/**
 * `Application.yaml`의 `cors` 설정값 바인딩
 * @param allowedOrigins 요청을 허용할 화면 주소 목록
 * */
@ConfigurationProperties(prefix = "cors")
public record CorsProperties(
    List<String> allowedOrigins
) {
}
