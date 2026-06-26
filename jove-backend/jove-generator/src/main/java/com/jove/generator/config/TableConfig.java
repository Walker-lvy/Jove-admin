package com.jove.generator.config;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class TableConfig {

    private String tableName;

    private String tplCategory = "crud";

    private String businessName;

    private String module;

    private String functionName;

    private String tableComment;

    private List<String> skipColumns = new ArrayList<>();

    private List<String> formColumns = new ArrayList<>();

    private List<String> queryColumns = new ArrayList<>();

    public String resolveModule(String projectModule) {
        return (module == null || module.isBlank()) ? projectModule : module;
    }

    public String resolveBusinessName() {
        if (businessName != null && !businessName.isBlank()) {
            return businessName;
        }
        String name = tableName;
        if (name.contains("_")) {
            String[] parts = name.split("_");
            StringBuilder sb = new StringBuilder();
            for (String p : parts) {
                sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
            }
            name = sb.toString();
        }
        return Character.toLowerCase(name.charAt(0)) + name.substring(1);
    }
}
