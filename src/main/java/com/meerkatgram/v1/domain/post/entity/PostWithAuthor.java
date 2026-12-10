package com.meerkatgram.v1.domain.post.entity;

import lombok.Getter;

// 게시글과 작성자 정보를 함께 조회한 결과를 담는 entity
@Getter
public class PostWithAuthor extends Post{
    private Author author;

}
