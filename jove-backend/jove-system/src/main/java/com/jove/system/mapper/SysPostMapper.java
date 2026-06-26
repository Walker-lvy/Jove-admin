package com.jove.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jove.system.domain.entity.SysPost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 岗位 Mapper
 *
 * @author jove
 */
@Mapper
public interface SysPostMapper extends BaseMapper<SysPost> {

    @Select("SELECT COUNT(*) FROM sys_user_post WHERE post_id = #{postId}")
    int countUserByPostId(@Param("postId") Long postId);
}
