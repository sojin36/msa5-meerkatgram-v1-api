package com.meerkatgram.v1.global.security.jwt;

import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import com.meerkatgram.v1.global.security.constant.RolePolicy;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import com.meerkatgram.v1.global.security.jwt.constant.TokenType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtProvider {
    private final String TOKEN_TYPE_CLAIM = "token-type";
    private final JwtProperties jwtProperties;
    private final SecretKey secretKey;

    public JwtProvider(JwtProperties jwtProperties){
        this.jwtProperties = jwtProperties;
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtProperties.secret()));
    }

    /**
     * API 요청에서 사용하는 Access Token 작성
     * @param userId 유저 PK
     * @param role 유저권한
     * @return 생성 된 Access Token
     * */

    public String generateAccessToken(long userId, RolePolicy role){
            return this.generateToken(userId, role, TokenType.ACCESS, jwtProperties.accessTokenExpiry());
    }

    /**
     * Access Token을 재발급 받을 때 사용하는 Refresh Token 생성
     * @param userId 유저 PK
     * @param role 유저권한
     * @return 생성 된 Refresh Token
     * */
    public String generateRefreshToken(long userId, RolePolicy role){
        return this.generateToken(userId, role, TokenType.REFRESH, jwtProperties.refreshTokenExpiry());
    }

    private String generateToken(long userId, RolePolicy role, TokenType tokenType, int expiry){
        Date now = new Date();

        return Jwts.builder()
                .header() // 헤더를 세팅하겠다.
                .type(jwtProperties.type()) // 토근유형
                .and() // 여기까지가 헤더 세팅이었다.
                .id(UUID.randomUUID().toString()) // payload.jti 설정 (토큰의 고유한 ID)
                .subject(String.valueOf(userId)) // payload.sub 설정 (유저를 특정할 수 있는 값)
                .issuer(jwtProperties.issuer())  // payload.iss 설정 (토큰 발급자를 설정)
                .issuedAt(now)                   // payload.iat 설정 (토큰 발급 시간 설정)
                .expiration(new Date(now.getTime()+expiry)) // payload.exp (토큰 만료 시간)
                .claim("role", role)       // payload.role 설정 (유저 권한)
                .claim(TOKEN_TYPE_CLAIM, tokenType) // payload.token-type 설정 (토큰 유형)
                .signWith(this.secretKey) // 시그니처 설정
                .compact();
    }

    /**
     * Access Token을 검증하고 Claims 추출
     */
    public JwtPayloadDTO extractAccessTokenClaims(String token) {
        return this.extractClaims(token, TokenType.ACCESS);
    }

    /**
     * Refresh Token을 검증하고 Claims 추출
     */
    public JwtPayloadDTO extractRefreshTokenClaims(String token) {
        return this.extractClaims(token, TokenType.REFRESH);
    }

    /**
     * 서명과 만료 시간을 확인한 뒤 용도까지 확인
     *   - 하나라도 맞지 않으면 토큰 오류(`E04`)
     *   - 예외에 적은 문장은 로그용이며 응답에는 담지 않음
     */
    private JwtPayloadDTO extractClaims(String token, TokenType expectedType) {
        try {
            Claims claims = Jwts.parser() // JWT를 파싱하기 위한 준비
                    .verifyWith(this.secretKey) // JWT의 시그니처를 암호화 할 때 사용한 시크릿 키를 설정
                    .build()
                    .parseSignedClaims(token)// 토큰을 위변조 검증 & 클레임들을 추출해서 저장
                    .getPayload() // 추출한 클렘들을 반환
                    ;

            // 토큰 용도 확인
            if(!expectedType.name().equals(claims.get(TOKEN_TYPE_CLAIM, String.class))) {
                throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "토큰 종류가 맞지 않습니다.");
            }


            return JwtPayloadDTO.builder()
                    .userId(Long.parseLong(claims.getSubject()))
                    .role(claims.get("role", String.class))
                    .build();

        } catch (ExpiredJwtException e) {
            throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "토큰이 만료됐습니다.");
        } catch (JwtException | IllegalArgumentException e) {
            throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "토큰 검증에 실패했습니다.");
        }
    }

}










