package com.jove.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jove.file.domain.SysFile;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文件存储 Mapper
 *
 * @author jove
 */
@Mapper
public interface SysFileMapper extends BaseMapper<SysFile> {
}
