package com.jove.common.core;

import cn.hutool.core.util.StrUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 分页请求参数
 * <p>
 * Controller 层接收分页查询时可直接继承或作为参数使用。
 * 支持单字段和多字段排序。
 * </p>
 *
 * @author jove
 */
@Data
public class PageQuery implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    /** 默认页码 */
    public static final int DEFAULT_PAGE_NUM = 1;

    /** 默认每页条数 */
    public static final int DEFAULT_PAGE_SIZE = 10;

    /** 最大每页条数 */
    public static final int MAX_PAGE_SIZE = 50;

    /** 合法列名正则：只允许字母、数字、下划线，防止 SQL 注入 */
    private static final Pattern COLUMN_PATTERN = Pattern.compile("^[a-zA-Z_][a-zA-Z0-9_]*$");

    /** 默认排序方向 */
    public static final String DEFAULT_ORDER = "ASC";
    /**
     * 当前页码（从1开始）
     */
    @Min(value = DEFAULT_PAGE_NUM, message = "页码最小值为" + DEFAULT_PAGE_NUM)
    private Integer pageNum = DEFAULT_PAGE_NUM;

    /**
     * 每页显示条数
     */
    @Min(value = DEFAULT_PAGE_NUM, message = "每页条数最小值为" + DEFAULT_PAGE_NUM)
    @Max(value = MAX_PAGE_SIZE, message = "每页条数最大值为" + MAX_PAGE_SIZE)
    private Integer pageSize = DEFAULT_PAGE_SIZE;

    /**
     * 排序字段列表（支持多字段排序）
     * <p>
     * 请求示例：
     * <pre>
     * orders[0].column=create_time&orders[0].asc=false
     * orders[1].column=id&orders[1].asc=true
     * </pre>
     * </p>
     */
    @Valid
    private List<OrderBy> orders = new ArrayList<>();

    /**
     * 单字段排序 - 排序列名（兼容简单场景）
     */
    private String orderByColumn;

    /**
     * 单字段排序 - 排序方向 "asc" 或 "desc"（兼容简单场景）
     */
    private String isAsc;

    /**
     * 排序字段
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderBy implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        /**
         * 排序列名
         */
        @NotBlank(message = "排序列名不能为空")
        private String column;

        /**
         * 是否升序，默认 true（升序）
         */
        private boolean asc = true;
    }
}
