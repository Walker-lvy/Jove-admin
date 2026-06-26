package com.jove.framework.security.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jove.common.constants.HttpStatus;
import com.jove.common.core.R;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 权限不足处理器
 * <p>
 * 当用户已登录但权限不足时，返回 403 JSON 响应。
 * </p>
 *
 * @author jove
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AccessDeniedHandlerImpl implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        log.warn("权限不足 - URI: {}, message: {}", request.getRequestURI(), accessDeniedException.getMessage());

        response.setStatus(HttpStatus.FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        R<Void> body = R.fail(HttpStatus.FORBIDDEN, "没有权限，请联系管理员授权");
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
