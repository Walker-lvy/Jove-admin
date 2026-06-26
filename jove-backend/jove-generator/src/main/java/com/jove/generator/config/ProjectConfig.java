package com.jove.generator.config;

import lombok.Data;

@Data
public class ProjectConfig {

    private String name;

    private String basePath = "../";

    private String author = "jove";

    private String packageName = "com.jove";

    private String moduleName;

    private String tablePrefix = "";
}
