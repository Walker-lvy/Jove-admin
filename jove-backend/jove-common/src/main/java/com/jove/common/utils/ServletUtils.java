package com.jove.common.utils;

import cn.hutool.core.util.StrUtil;
import com.jove.common.constants.HttpStatus;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * Servlet 工具类
 * <p>
 * 提供获取当前请求、响应、请求参数等便捷方法。
 * </p>
 *
 * @author jove
 */
public class ServletUtils {

    private ServletUtils() {
    }

    /**
     * 获取当前请求属性
     *
     * @return ServletRequestAttributes
     */
    public static Optional<ServletRequestAttributes> getRequestAttributes() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        return Optional.ofNullable((ServletRequestAttributes) attributes);
    }

    /**
     * 获取当前请求
     *
     * @return HttpServletRequest
     */
    public static HttpServletRequest getRequest() {
        return getRequestAttributes()
                .map(ServletRequestAttributes::getRequest)
                .orElse(null);
    }

    /**
     * 获取当前响应
     *
     * @return HttpServletResponse
     */
    public static HttpServletResponse getResponse() {
        return getRequestAttributes()
                .map(ServletRequestAttributes::getResponse)
                .orElse(null);
    }

    /**
     * 获取请求参数值
     *
     * @param name 参数名
     * @return 参数值
     */
    public static String getParameter(String name) {
        HttpServletRequest request = getRequest();
        return request != null ? request.getParameter(name) : null;
    }

    /**
     * 获取请求参数值并设置默认值
     *
     * @param name         参数名
     * @param defaultValue 默认值
     * @return 参数值
     */
    public static String getParameter(String name, String defaultValue) {
        return StrUtil.blankToDefault(getParameter(name), defaultValue);
    }

    /**
     * 获取请求头
     *
     * @param name Header 名称
     * @return Header 值
     */
    public static String getHeader(String name) {
        HttpServletRequest request = getRequest();
        return request != null ? request.getHeader(name) : null;
    }

    /**
     * URL 编码
     *
     * @param str 待编码字符串
     * @return 编码后的字符串
     */
    public static String urlEncode(String str) {
        return URLEncoder.encode(str, StandardCharsets.UTF_8);
    }

    /**
     * URL 解码
     *
     * @param str 待解码字符串
     * @return 解码后的字符串
     */
    public static String urlDecode(String str) {
        return URLDecoder.decode(str, StandardCharsets.UTF_8);
    }

    /**
     * 将字符串渲染到客户端（直接输出文本）
     *
     * @param response HttpServletResponse
     * @param string   待输出的字符串
     */
    public static void renderString(HttpServletResponse response, String string) {
        response.setStatus(HttpStatus.SUCCESS);
        response.setContentType("application/json;charset=" + StandardCharsets.UTF_8);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        try {
            response.getWriter().print(string);
        } catch (IOException e) {
        }
    }
}
