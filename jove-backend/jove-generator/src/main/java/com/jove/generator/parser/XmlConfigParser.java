package com.jove.generator.parser;

import com.jove.generator.config.DatasourceConfig;
import com.jove.generator.config.GeneratorConfig;
import com.jove.generator.config.ProjectConfig;
import com.jove.generator.config.TableConfig;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class XmlConfigParser {

    public GeneratorConfig parse(File xmlFile) {
        if (!xmlFile.exists()) {
            throw new IllegalArgumentException("generator config not found: " + xmlFile.getAbsolutePath());
        }
        try {
            SAXReader reader = new SAXReader();
            Document doc = reader.read(xmlFile);
            Element root = doc.getRootElement();

            GeneratorConfig config = new GeneratorConfig();
            config.setProject(parseProject(root.element("project")));
            config.setDatasource(parseDatasource(root.element("datasource")));
            config.setTables(parseTables(root.element("tables")));
            return config;
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse generator config: " + xmlFile, e);
        }
    }

    private ProjectConfig parseProject(Element el) {
        ProjectConfig p = new ProjectConfig();
        if (el == null) return p;
        p.setName(text(el, "name"));
        p.setBasePath(text(el, "basePath", "../"));
        p.setAuthor(text(el, "author", "jove"));
        p.setPackageName(text(el, "packageName", "com.jove"));
        p.setModuleName(text(el, "moduleName"));
        p.setTablePrefix(text(el, "tablePrefix", ""));
        return p;
    }

    private DatasourceConfig parseDatasource(Element el) {
        DatasourceConfig d = new DatasourceConfig();
        if (el == null) return d;
        d.setUrl(text(el, "url"));
        d.setUsername(text(el, "username"));
        d.setPassword(text(el, "password"));
        d.setDriver(text(el, "driver", "com.mysql.cj.jdbc.Driver"));
        return d;
    }

    private List<TableConfig> parseTables(Element el) {
        List<TableConfig> list = new ArrayList<>();
        if (el == null) return list;
        for (Element t : el.elements("table")) {
            TableConfig tc = new TableConfig();
            tc.setTableName(t.attributeValue("tableName"));
            tc.setTplCategory(t.attributeValue("tplCategory", "crud"));
            tc.setBusinessName(t.attributeValue("businessName"));
            tc.setModule(t.attributeValue("module"));
            tc.setFunctionName(t.attributeValue("functionName"));
            tc.setTableComment(t.attributeValue("tableComment"));
            tc.setSkipColumns(elements(t.element("skipColumns"), "column"));
            tc.setFormColumns(elements(t.element("formColumns"), "column"));
            tc.setQueryColumns(elements(t.element("queryColumns"), "column"));
            list.add(tc);
        }
        return list;
    }

    private List<String> elements(Element el, String tag) {
        List<String> list = new ArrayList<>();
        if (el == null) return list;
        for (Element e : el.elements(tag)) {
            list.add(e.getTextTrim());
        }
        return list;
    }

    private String text(Element el, String tag) {
        if (el == null) return null;
        Element child = el.element(tag);
        return child == null ? null : child.getTextTrim();
    }

    private String text(Element el, String tag, String def) {
        String v = text(el, tag);
        return v == null ? def : v;
    }
}
