package com.jove.generator.meta;

import lombok.Data;

@Data
public class GenTableColumn {

    private String columnName;
    private String columnComment;
    private String columnType;
    private String dataType;
    private String javaType;
    private String javaField;
    private boolean isPk;
    private boolean isIncrement;
    private boolean isNullable;
    private boolean isRequired;
    private int length;
}
