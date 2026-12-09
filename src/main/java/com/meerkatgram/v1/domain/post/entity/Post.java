package com.meerkatgram.v1.domain.post.entity;

import lombok.Getter;

import java.time.LocalDateTime;

// @Getter : 자동생성하게 해주는
@Getter
public class Post {
    private Long id;
    private Long userId;
    private String content;
    private String image;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}
