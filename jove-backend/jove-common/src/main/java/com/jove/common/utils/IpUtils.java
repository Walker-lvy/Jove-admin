package com.jove.common.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * IP 地址查询工具类
 * <p>
 * 基于百度开放数据 API 查询 IP 地址归属地信息。
 * 接口地址：<a href="http://opendata.baidu.com/api.php">...</a>
 * </p>
 *
 * @author jove
 */
@Slf4j
public class IpUtils {

    private static final String BAIDU_IP_API = "http://opendata.baidu.com/api.php";
    private static final String RESOURCE_ID = "6006";
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * 默认超时时间（毫秒）
     */
    private static final int TIMEOUT = 5000;

    /**
     * IP 归属地查询结果缓存
     * <p>
     * 使用 LRU + TTL 策略，最多缓存 10000 条；同一 IP 的查询结果在 24 小时内复用，
     * 避免频繁调用外部接口被限流。
     * </p>
     */
    private static final long CACHE_TTL_MILLIS = 24L * 60 * 60 * 1000;
    private static final int CACHE_MAX_SIZE = 10_000;
    private static final ReentrantReadWriteLock CACHE_LOCK = new ReentrantReadWriteLock();
    private static final LinkedHashMap<String, CacheEntry> LOCATION_CACHE =
            new LinkedHashMap<>(CACHE_MAX_SIZE, 0.75f, false) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, CacheEntry> eldest) {
                    return size() > CACHE_MAX_SIZE;
                }
            };

    private IpUtils() {
    }

    /**
     * 查询 IP 归属地
     *
     * @param ip IP 地址
     * @return 归属地描述，如 "中国广东深圳"；查询失败返回 "未知"
     */
    public static String getIpLocation(String ip) {
        if (StrUtil.isBlank(ip)) {
            return "未知";
        }

        if (isInternalIp(ip)) {
            return "内网IP";
        }

        String cached = readCache(ip);
        if (cached != null) {
            return cached;
        }

        String location = fetchLocationFromApi(ip);
        writeCache(ip, location);
        return location;
    }

    /**
     * 实际调用百度接口查询 IP 归属地
     */
    private static String fetchLocationFromApi(String ip) {
        try {
            Map<String, Object> params = new HashMap<>(4);
            params.put("query", ip);
            params.put("resource_id", RESOURCE_ID);
            params.put("oe", "utf8");

            String response = HttpUtil.get(BAIDU_IP_API, params, TIMEOUT);
            if (StrUtil.isBlank(response)) {
                log.warn("IP查询接口返回空响应, ip={}", ip);
                return "未知";
            }

            JsonNode root = OBJECT_MAPPER.readTree(response);

            String status = root.path("status").asText();
            if (!"0".equals(status)) {
                log.warn("IP查询接口返回异常状态, ip={}, status={}", ip, status);
                return "未知";
            }

            JsonNode dataNode = root.path("data");
            if (dataNode.isArray() && !dataNode.isEmpty()) {
                String location = dataNode.get(0).path("location").asText("");
                return StrUtil.isNotBlank(location) ? location : "未知";
            }

            return "未知";
        } catch (Exception e) {
            log.error("IP归属地查询失败, ip={}", ip, e);
            return "未知";
        }
    }

    /**
     * 缓存查询（线程安全）
     */
    private static String readCache(String ip) {
        CACHE_LOCK.readLock().lock();
        try {
            CacheEntry entry = LOCATION_CACHE.get(ip);
            if (entry == null) {
                return null;
            }
            if (System.currentTimeMillis() - entry.timestamp > CACHE_TTL_MILLIS) {
                return null;
            }
            return entry.value;
        } finally {
            CACHE_LOCK.readLock().unlock();
        }
    }

    /**
     * 缓存写入（线程安全），并顺带清理过期项
     */
    private static void writeCache(String ip, String value) {
        CACHE_LOCK.writeLock().lock();
        try {
            long now = System.currentTimeMillis();
            LOCATION_CACHE.entrySet().removeIf(e -> now - e.getValue().timestamp > CACHE_TTL_MILLIS);
            LOCATION_CACHE.put(ip, new CacheEntry(value, now));
        } finally {
            CACHE_LOCK.writeLock().unlock();
        }
    }

    /**
     * 清空 IP 归属地缓存（供运维接口使用）
     */
    public static void clearLocationCache() {
        CACHE_LOCK.writeLock().lock();
        try {
            LOCATION_CACHE.clear();
        } finally {
            CACHE_LOCK.writeLock().unlock();
        }
    }

    /**
     * 缓存条目
     */
    private static final class CacheEntry {
        final String value;
        final long timestamp;

        CacheEntry(String value, long timestamp) {
            this.value = value;
            this.timestamp = timestamp;
        }
    }

    /**
     * 判断是否为内网 IP
     *
     * @param ip IP 地址
     * @return true=内网IP
     */
    public static boolean isInternalIp(String ip) {
        if (StrUtil.isBlank(ip)) {
            return true;
        }
        if ("127.0.0.1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip) || "localhost".equalsIgnoreCase(ip)) {
            return true;
        }
        return ip.startsWith("10.")
                || ip.startsWith("172.16.") || ip.startsWith("172.17.")
                || ip.startsWith("172.18.") || ip.startsWith("172.19.")
                || ip.startsWith("172.20.") || ip.startsWith("172.21.")
                || ip.startsWith("172.22.") || ip.startsWith("172.23.")
                || ip.startsWith("172.24.") || ip.startsWith("172.25.")
                || ip.startsWith("172.26.") || ip.startsWith("172.27.")
                || ip.startsWith("172.28.") || ip.startsWith("172.29.")
                || ip.startsWith("172.30.") || ip.startsWith("172.31.")
                || ip.startsWith("192.168.");
    }

    /**
     * 获取客户端真实 IP 地址
     * <p>
     * 支持 Nginx / Apache 等反向代理场景，依次从以下 Header 中获取：
     * X-Forwarded-For → X-Real-IP → Proxy-Client-IP → WL-Proxy-Client-IP → RemoteAddr
     * </p>
     *
     * @param request HTTP 请求
     * @return 客户端 IP
     */
    public static String getClientIp(jakarta.servlet.http.HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (isUnknown(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (isUnknown(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (isUnknown(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (isUnknown(ip)) {
            ip = request.getRemoteAddr();
        }
        if (StrUtil.isNotBlank(ip) && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private static boolean isUnknown(String value) {
        return StrUtil.isBlank(value) || "unknown".equalsIgnoreCase(value);
    }
}
