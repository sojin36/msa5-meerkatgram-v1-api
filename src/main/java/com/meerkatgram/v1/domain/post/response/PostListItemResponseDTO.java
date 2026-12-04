package com.meerkatgram.v1.domain.post.response;

import com.meerkatgram.v1.domain.post.entity.Post;

public record PostListItemResponseDTO(
    Long id,
    String image

) {
    // 팩토리 메소드
    public static PostListItemResponseDTO from(Post post){
        return new PostListItemResponseDTO(post.getId(), post.getImage());
    }
}

// 위의 레코드로 작성된 코드는 아래와 같은 Class 입니다.
// public class PostListItemResponseDTO {
//     private Long id;
//     private String image;
//
//     public PostListItemResponseDTO(Long id, String image) {
//         this.id = id;
//         this.image = image;
//     }
//     public static PostListItemResponseDTO from(Post post){
//         return new PostListItemResponseDTO(post.getId(), post.getImage());
//       }
//     }
//
//     public Long id() {
//         return id;
//     }
//
//     public String image() {
//         return image;
//     }
// }