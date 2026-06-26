package com.jove.framework.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jove.common.constants.HttpStatus;
import com.jove.common.core.R;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

/**
 * 首次登录强制改密过滤器
 * <p>
 * 须改密用户仅允许访问改密、登出、获取信息等接口。
 * </p>
 *
 * @author jove
 */
@Component
@RequiredArgsConstructor
public class PasswordChangeRequiredFilter extends OncePerRequestFilter {

    private static final Set<String> ALLOWED_PATHS = Set.of(
            "/auth/changePassword",
            "/auth/logout",
            "/auth/getInfo"
    );

    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser
                && loginUser.isMustChangePwd()) {
            String path = request.getServletPath();
            if (!ALLOWED_PATHS.contains(path) && !path.startsWith("/ws/")) {
                writePasswordChangeRequired(response);
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    private void writePasswordChangeRequired(HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.PASSWORD_CHANGE_REQUIRED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        R<Void> body = R.fail(HttpStatus.PASSWORD_CHANGE_REQUIRED, "首次登录须修改密码后才能访问系统");
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
