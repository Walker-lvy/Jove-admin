package com.jove.generator.engine;

public class NamingStrategy {

    public static String tableToClassName(String tableName) {
        if (tableName == null || tableName.isEmpty()) return "";
        String[] parts = tableName.split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
        }
        return sb.toString();
    }

    public static String columnToField(String columnName) {
        if (columnName == null || columnName.isEmpty()) return "";
        String[] parts = columnName.split("_");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i];
            if (p.isEmpty()) continue;
            if (i == 0) {
                sb.append(p);
            } else {
                sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
            }
        }
        return sb.toString();
    }
}
