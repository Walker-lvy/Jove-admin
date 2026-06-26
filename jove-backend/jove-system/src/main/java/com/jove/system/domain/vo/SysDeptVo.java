package com.jove.system.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 部门 VO
 *
 * @author jove
 */
@Data
public class SysDeptVo {

    private Long id;
    private Long parentId;
    private String ancestors;
    private String deptName;
    private Integer sort;
    private String leader;
    private Long leaderId;
    private String phone;
    private String email;
    private Integer status;
    private LocalDateTime createTime;

    /** 子部门列表 */
    private List<SysDeptVo> children = new ArrayList<>();
}
