package com.meerkatgram.v1.domain.auth.response;

import com.meerkatgram.v1.domain.user.entity.User;
import com.meerkatgram.v1.domain.user.response.UserResponseDTO;

public record AuthResponseDTO(
        UserResponseDTO user,
        String accessToken,
        String refreshToken
){
    public static AuthResponseDTO from(User user, String accessToken, String refreshToken){
        return new AuthResponseDTO(
                UserResponseDTO.from(user),
                accessToken,
                refreshToken
        );
    }
}