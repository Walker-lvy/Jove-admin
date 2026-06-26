package com.jove.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jove.system.domain.entity.SysDict;
import org.apache.ibatis.annotations.Mapper;

/**
 * 字典 Mapper
 *
 * @author jove
 */
@Mapper
public interface SysDictMapper extends BaseMapper<SysDict> {
}
