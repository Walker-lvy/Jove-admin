package com.jove.generator.engine;

import java.util.HashMap;
import java.util.Map;

public class TypeMapper {

    private static final Map<String, String> SIMPLE = new HashMap<>();
    static {
        SIMPLE.put("tinyint", "Integer");
        SIMPLE.put("smallint", "Integer");
        SIMPLE.put("mediumint", "Integer");
        SIMPLE.put("int", "Integer");
        SIMPLE.put("integer", "Integer");
        SIMPLE.put("bigint", "Long");
        SIMPLE.put("float", "Float");
        SIMPLE.put("double", "Double");
        SIMPLE.put("decimal", "BigDecimal");
        SIMPLE.put("numeric", "BigDecimal");
        SIMPLE.put("char", "String");
        SIMPLE.put("varchar", "String");
        SIMPLE.put("text", "String");
        SIMPLE.put("mediumtext", "String");
        SIMPLE.put("longtext", "String");
        SIMPLE.put("date", "LocalDate");
        SIMPLE.put("datetime", "LocalDateTime");
        SIMPLE.put("timestamp", "LocalDateTime");
        SIMPLE.put("time", "LocalTime");
        SIMPLE.put("tinytext", "String");
        SIMPLE.put("json", "String");
        SIMPLE.put("bit", "Boolean");
        SIMPLE.put("boolean", "Boolean");
    }

    public static String toJavaType(String dataType, int length) {
        if (dataType == null) return "String";
        String dt = dataType.toLowerCase();
        if (dt.equals("tinyint") && length == 1) {
            return "Boolean";
        }
        return SIMPLE.getOrDefault(dt, "String");
    }
}
