package com.jove.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jove.system.domain.entity.SysDept;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 部门 Mapper
 *
 * @author jove
 */
@Mapper
public interface SysDeptMapper extends BaseMapper<SysDept> {

    /**
     * 查询部门下是否存在关联用户
     */
    @Select("SELECT COUNT(*) FROM sys_user WHERE dept_id = #{deptId} AND deleted = 0")
    int countUserByDeptId(@Param("deptId") Long deptId);
}
