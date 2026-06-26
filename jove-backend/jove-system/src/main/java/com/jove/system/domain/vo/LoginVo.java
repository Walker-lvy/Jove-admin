package com.jove.system.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应
 *
 * @author jove
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginVo {

    /** 访问令牌 */
    private String token;

    /** 是否须修改密码 */
    private boolean needChangePassword;
}
