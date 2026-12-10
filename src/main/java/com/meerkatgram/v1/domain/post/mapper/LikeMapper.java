package com.meerkatgram.v1.domain.post.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface LikeMapper {
    Long countByPostId(@Param("id") long id);
}
