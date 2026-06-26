package com.jove.generator.config;

import lombok.Data;

import java.util.List;

@Data
public class GeneratorConfig {

    private ProjectConfig project;

    private DatasourceConfig datasource;

    private List<TableConfig> tables;
}
