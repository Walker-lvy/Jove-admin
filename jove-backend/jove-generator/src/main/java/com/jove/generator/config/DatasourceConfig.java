package com.jove.generator.config;

import lombok.Data;

@Data
public class DatasourceConfig {

    private String url;

    private String username;

    private String password;

    private String driver = "com.mysql.cj.jdbc.Driver";
}
