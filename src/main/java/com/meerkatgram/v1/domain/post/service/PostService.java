package com.meerkatgram.v1.domain.post.service;

import com.meerkatgram.v1.domain.post.request.PostIndexRequestDTO;
import org.springframework.stereotype.Service;

@Service
public class PostService {
    public String getPagination(PostIndexRequestDTO postIndexRequestDTO) {
        int page = postIndexRequestDTO.page();
        int limit = postIndexRequestDTO.limit();
        // page가 `0`일 경우 1페이지 반환
        // int offset = postIndexRequestDTO.page() * postIndexRequestDTO.limit();
        int offset = page * limit;

        return String.format("서비스: %d", postIndexRequestDTO.page());
    }
}
