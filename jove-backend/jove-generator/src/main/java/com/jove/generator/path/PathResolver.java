package com.jove.generator.path;

import com.jove.generator.config.GeneratorConfig;
import com.jove.generator.config.ProjectConfig;
import com.jove.generator.config.TableConfig;
import com.jove.generator.meta.GenTable;

import java.io.File;
import java.util.Map;

public class PathResolver {

    private static final Map<String, String> JAVA_LOC = Map.of(
            "entity",       "domain/entity/{ClassName}.java",
            "query",        "domain/dto/query/{ClassName}Query.java",
            "form",         "domain/dto/form/{ClassName}Form.java",
            "vo.list",      "domain/vo/list/{ClassName}ListVo.java",
            "vo.detail",    "domain/vo/detail/{ClassName}DetailVo.java",
            "mapper",       "mapper/{ClassName}Mapper.java",
            "mapper.xml",   "resources/mapper/{ModuleName}/{ClassName}Mapper.xml",
            "service",      "service/I{ClassName}Service.java",
            "serviceImpl",  "service/impl/{ClassName}ServiceImpl.java",
            "controller",   "controller/{ClassName}Controller.java"
    );

    private static final Map<String, Boolean> IS_RESOURCE = Map.of(
            "mapper.xml", true
    );

    public File resolve(File baseDir, GeneratorConfig cfg, GenTable table, String templateKey) {
        ProjectConfig pc = cfg.getProject();
        String moduleName = table.getModuleName();
        String pkgPath = pc.getPackageName().replace('.', '/');
        String pattern = JAVA_LOC.get(templateKey);
        String filePath = pattern
                .replace("{ClassName}", table.getClassName())
                .replace("{ModuleName}", moduleName);

        String fullPath;
        if (Boolean.TRUE.equals(IS_RESOURCE.get(templateKey))) {
            fullPath = "jove-" + moduleName + "/src/main/resources/mapper/" + moduleName
                    + "/" + table.getClassName() + "Mapper.xml";
        } else {
            fullPath = "jove-" + moduleName + "/src/main/java/" + pkgPath + "/" + moduleName + "/"
                    + filePath;
        }

        String basePath = pc.getBasePath();
        if (!basePath.endsWith("/")) basePath = basePath + "/";
        return new File(baseDir, basePath + fullPath);
    }
}
