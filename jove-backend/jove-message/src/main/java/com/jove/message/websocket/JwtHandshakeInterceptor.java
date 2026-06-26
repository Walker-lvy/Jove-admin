package com.jove.message.websocket;

import com.jove.framework.security.LoginUser;
import com.jove.framework.security.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * WebSocket JWT 握手拦截器
 * <p>
 * 在 WebSocket 握手阶段验证 JWT Token，确保连接来自已认证的合法用户。
 * 客户端通过 URL 查询参数传递 token：/ws/message?token=xxx
 * </p>
 *
 * @author jove
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtHandshakeInterceptor implements HandshakeInterceptor {

    private final TokenService tokenService;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        if (!(request instanceof ServletServerHttpRequest servletRequest)) {
            return false;
        }

        String token = servletRequest.getServletRequest().getParameter("token");
        if (token == null || token.isBlank()) {
            log.warn("WebSocket 握手拒绝：缺少 token 参数");
            return false;
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring("Bearer ".length()).trim();
        }

        LoginUser loginUser = tokenService.getLoginUser(token);
        if (loginUser == null) {
            log.warn("WebSocket 握手拒绝：token 无效或已过期");
            return false;
        }

        attributes.put("userId", String.valueOf(loginUser.getUserId()));
        attributes.put("username", loginUser.getUsername());
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
    }
}
