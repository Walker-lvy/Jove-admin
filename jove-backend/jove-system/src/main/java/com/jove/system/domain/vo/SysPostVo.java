package com.jove.system.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 岗位 VO
 *
 * @author jove
 */
@Data
public class SysPostVo {

    private Long id;
    private String postCode;
    private String postName;
    private Integer sort;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
}
