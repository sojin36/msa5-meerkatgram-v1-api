package com.meerkatgram.v1.domain.post.response;

import com.meerkatgram.v1.domain.post.entity.Author;

public record AuthorResponseDTO(
        Long id,
        String nickname,
        String profile
) {
    public static AuthorResponseDTO form(Author author){
        // 'author' 가 NULL일 경우, 참조에러가 발생할 수 있으므로 사전에 NULL체크를한다.
        if (author == null){
            return null;
        }

        return new AuthorResponseDTO(author.getId(), author.getNickname(), author.getProfile());
    }
}
