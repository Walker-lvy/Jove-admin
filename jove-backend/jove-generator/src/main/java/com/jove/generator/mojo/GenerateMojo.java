package com.jove.generator.mojo;

import com.jove.generator.config.GeneratorConfig;
import com.jove.generator.config.TableConfig;
import com.jove.generator.datasource.DataSourceFactory;
import com.jove.generator.meta.GenTable;
import com.jove.generator.meta.TableMetaReader;
import com.jove.generator.parser.XmlConfigParser;
import com.jove.generator.render.TemplateRenderer;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

import javax.sql.DataSource;
import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Mojo(name = "generate", defaultPhase = LifecyclePhase.NONE, threadSafe = true)
public class GenerateMojo extends AbstractMojo {

    @Parameter(defaultValue = "${project.basedir}", readonly = true)
    private File basedir;

    @Parameter(property = "config", defaultValue = "src/main/resources/generator.xml")
    private String configPath;

    @Parameter(property = "tables")
    private String tables;

    @Parameter(property = "dryRun", defaultValue = "false")
    private boolean dryRun;

    public void execute() throws MojoExecutionException, MojoFailureException {
        if (dryRun) {
            System.setProperty("dryRun", "true");
        }

        File configFile = resolveConfigFile();
        getLog().info("Reading config: " + configFile.getAbsolutePath());

        GeneratorConfig cfg = new XmlConfigParser().parse(configFile);
        if (cfg.getDatasource() == null || cfg.getDatasource().getUrl() == null) {
            throw new MojoFailureException("datasource.url is required in generator config");
        }
        if (cfg.getTables() == null || cfg.getTables().isEmpty()) {
            throw new MojoFailureException("No <table> entries in generator config");
        }

        List<TableConfig> selected = filterTables(cfg.getTables());
        getLog().info("Selected tables: " + selected.size() + " / " + cfg.getTables().size());

        DataSource ds = DataSourceFactory.create(cfg.getDatasource());
        try {
            TableMetaReader reader = new TableMetaReader(ds);
            TemplateRenderer renderer = new TemplateRenderer(getLog());

            int totalGen = 0, totalSkip = 0, totalErr = 0;
            for (TableConfig tc : selected) {
                try {
                    GenTable table = reader.read(cfg.getProject(), tc);
                    TemplateRenderer.RenderStats stats = renderer.renderAll(basedir, cfg, table);
                    totalGen += stats.generated();
                    totalSkip += stats.skipped();
                    totalErr += stats.errored();
                } catch (SQLException e) {
                    getLog().error("[ERR]  " + tc.getTableName() + " - " + e.getMessage());
                    totalErr++;
                }
            }

            getLog().info("Total: " + totalGen + " generated, "
                    + totalSkip + " skipped, " + totalErr + " errored");
            if (totalErr > 0) {
                throw new MojoFailureException("Generator completed with " + totalErr + " error(s)");
            }
        } catch (Exception e) {
            throw new MojoExecutionException("Generator failed", e);
        } finally {
            if (ds instanceof AutoCloseable) {
                try {
                    ((AutoCloseable) ds).close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private File resolveConfigFile() {
        File f = new File(configPath);
        if (f.isAbsolute()) return f;
        return new File(basedir, configPath);
    }

    private List<TableConfig> filterTables(List<TableConfig> all) {
        if (tables == null || tables.isBlank()) return all;
        List<String> names = Arrays.asList(tables.split(","));
        List<TableConfig> out = new ArrayList<>();
        for (TableConfig tc : all) {
            if (names.contains(tc.getTableName())) {
                out.add(tc);
            }
        }
        if (out.isEmpty()) {
            getLog().warn("No table matched the -Dtables filter: " + tables);
        }
        return out;
    }
}
