package com.jove.generator.datasource;

import com.jove.generator.config.DatasourceConfig;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

public class DataSourceFactory {

    public static DataSource create(DatasourceConfig cfg) {
        if (cfg == null || cfg.getUrl() == null) {
            throw new IllegalStateException("datasource.url is required in generator config");
        }
        HikariConfig hc = new HikariConfig();
        String url = cfg.getUrl();
        if (url.contains("?")) {
            url = url + "&allowPublicKeyRetrieval=true&useSSL=false";
        } else {
            url = url + "?allowPublicKeyRetrieval=true&useSSL=false";
        }
        hc.setJdbcUrl(url);
        hc.setUsername(cfg.getUsername());
        hc.setPassword(cfg.getPassword());
        hc.setDriverClassName(cfg.getDriver());
        hc.setMaximumPoolSize(2);
        hc.setMinimumIdle(0);
        hc.setIdleTimeout(10_000);
        hc.setConnectionTimeout(10_000);
        return new HikariDataSource(hc);
    }
}
