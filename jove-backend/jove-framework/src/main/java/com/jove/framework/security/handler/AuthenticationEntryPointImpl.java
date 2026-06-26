package com.jove.framework.security.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jove.common.constants.HttpStatus;
import com.jove.common.core.R;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 认证失败处理器
 * <p>
 * 当未登录或 Token 无效时，返回 401 JSON 响应。
 * </p>
 *
 * @author jove
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthenticationEntryPointImpl implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        log.warn("认证失败 - URI: {}, message: {}", request.getRequestURI(), authException.getMessage());

        response.setStatus(HttpStatus.UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        R<Void> body = R.fail(HttpStatus.UNAUTHORIZED, "认证失败，请重新登录");
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
