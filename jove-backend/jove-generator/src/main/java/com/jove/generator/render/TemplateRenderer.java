package com.jove.generator.render;

import com.jove.generator.config.GeneratorConfig;
import com.jove.generator.config.TableConfig;
import com.jove.generator.engine.VelocityEngineHolder;
import com.jove.generator.meta.GenTable;
import com.jove.generator.path.PathResolver;
import org.apache.maven.plugin.logging.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TemplateRenderer {

    private static final List<String> TEMPLATE_KEYS = List.of(
            "entity", "query", "form", "vo.list", "vo.detail",
            "mapper", "mapper.xml", "service", "serviceImpl", "controller"
    );

    private static final Map<String, String> TPL_PATH = new LinkedHashMap<>();
    static {
        TPL_PATH.put("entity",      "template/entity.java.vm");
        TPL_PATH.put("query",       "template/query.java.vm");
        TPL_PATH.put("form",        "template/form.java.vm");
        TPL_PATH.put("vo.list",     "template/vo.list.java.vm");
        TPL_PATH.put("vo.detail",   "template/vo.detail.java.vm");
        TPL_PATH.put("mapper",      "template/mapper.java.vm");
        TPL_PATH.put("mapper.xml",  "template/mapper.xml.vm");
        TPL_PATH.put("service",     "template/service.java.vm");
        TPL_PATH.put("serviceImpl", "template/serviceImpl.java.vm");
        TPL_PATH.put("controller",  "template/controller.java.vm");
    }

    private final PathResolver pathResolver = new PathResolver();
    private final Log log;

    public TemplateRenderer(Log log) {
        this.log = log;
    }

    public RenderStats renderAll(File baseDir, GeneratorConfig cfg, GenTable table) {
        int gen = 0, skip = 0, err = 0;
        for (String key : TEMPLATE_KEYS) {
            File outFile = pathResolver.resolve(baseDir, cfg, table, key);
            String tplPath = TPL_PATH.get(key);
            try {
                if (outFile.exists()) {
                    log.warn("[SKIP] " + outFile.getAbsolutePath() + " (already exists)");
                    skip++;
                    continue;
                }
                Map<String, Object> model = buildModel(table, cfg);
                String content = VelocityEngineHolder.render(tplPath, model);
                if (Boolean.getBoolean("dryRun")) {
                    log.info("[DRY]  " + outFile.getAbsolutePath());
                    gen++;
                    continue;
                }
                writeFile(outFile, content);
                log.info("[GEN]  " + outFile.getAbsolutePath());
                gen++;
            } catch (Exception e) {
                log.error("[ERR]  " + outFile.getAbsolutePath() + " - " + e.getMessage());
                err++;
            }
        }
        return new RenderStats(gen, skip, err);
    }

    private Map<String, Object> buildModel(GenTable table, GeneratorConfig cfg) {
        Map<String, Object> model = new HashMap<>();
        model.put("table", table);
        model.put("basePackage", table.getBasePackage());
        model.put("author", table.getAuthor());
        boolean hasLocalDate = table.getColumns().stream()
                .anyMatch(c -> "LocalDateTime".equals(c.getJavaType()));
        boolean hasLocalDateOnly = table.getColumns().stream()
                .anyMatch(c -> "LocalDate".equals(c.getJavaType()));
        model.put("hasLocalDate", hasLocalDate);
        model.put("hasLocalDateOnly", hasLocalDateOnly);
        return model;
    }

    private void writeFile(File file, String content) throws Exception {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new RuntimeException("Failed to create directory: " + parent);
        }
        try (FileOutputStream fos = new FileOutputStream(file);
             Writer w = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
            w.write(content);
        }
    }

    public record RenderStats(int generated, int skipped, int errored) {}
}
