package com.jove.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jove.message.domain.SysMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * 站内信 Mapper
 *
 * @author jove
 */
@Mapper
public interface SysMessageMapper extends BaseMapper<SysMessage> {
}
