package com.jove.framework.datascope;

/**
 * 数据权限 SQL 条件持有者（ThreadLocal）
 * <p>
 * DataScopeAspect 在方法执行前将数据权限 SQL 条件存入 ThreadLocal，
 * Mapper XML 通过 ${dataScope} 引用此条件，方法执行后自动清理。
 * </p>
 *
 * @author jove
 */
public class DataScopeContextHolder {

    private static final ThreadLocal<String> CONTEXT = new ThreadLocal<>();

    private DataScopeContextHolder() {
    }

    /**
     * 设置数据权限 SQL 条件
     *
     * @param condition SQL WHERE 片段，例如 " AND (d.dept_id IN (1,2,3))"
     */
    public static void set(String condition) {
        CONTEXT.set(condition);
    }

    /**
     * 获取数据权限 SQL 条件
     *
     * @return SQL WHERE 片段，无权限控制时返回空字符串
     */
    public static String get() {
        String condition = CONTEXT.get();
        return condition != null ? condition : "";
    }

    /**
     * 清理 ThreadLocal，防止内存泄漏
     */
    public static void clear() {
        CONTEXT.remove();
    }
}
