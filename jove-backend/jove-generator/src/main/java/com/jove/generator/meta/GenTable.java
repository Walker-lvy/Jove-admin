package com.jove.generator.meta;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class GenTable {

    private String tableName;
    private String tableComment;
    private String className;
    private String classNameLower;
    private String moduleName;
    private String businessName;
    private String functionName;
    private String author;
    private String packageName;
    private String basePackage;
    private String createTime;
    private List<GenTableColumn> columns;
    private List<GenTableColumn> queryColumns;
    private List<GenTableColumn> formColumns;
    private GenTableColumn primaryKey;
}
