package com.meerkatgram.v1.domain.post.response;

import com.meerkatgram.v1.domain.post.entity.PostWithAuthor;

import java.time.LocalDateTime;

public record PostDetailResponseDTO(
        Long id,
        String content,
        String image,
        AuthorResponseDTO author,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        long likeCount,
        boolean liked

) {
    // TODO: 게시글 상세 기능의 코멘트 기능이 추가되면, 아래의 from()에도 코멘트 추가할 것
    public static PostDetailResponseDTO from(PostWithAuthor post, long likeCount, boolean liked){
        return new PostDetailResponseDTO(
                post.getId(),
                post.getContent(),
                post.getImage(),
                AuthorResponseDTO.form(post.getAuthor()),
                post.getCreatedAt(),
                post.getUpdatedAt(),
                likeCount,
                liked
        );
    }
}
