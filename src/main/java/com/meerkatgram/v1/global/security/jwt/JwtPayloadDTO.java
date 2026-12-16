package com.meerkatgram.v1.global.security.jwt;

import lombok.Builder;

@Builder
public record JwtPayloadDTO(
        Long userId,
        String role
) {}
