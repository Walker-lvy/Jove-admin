package com.jove.generator.engine;

import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.Velocity;
import org.apache.velocity.runtime.RuntimeConstants;
import org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader;

import java.io.InputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class VelocityEngineHolder {

    private static volatile boolean initialized = false;

    public static synchronized void init() {
        if (initialized) return;
        Properties props = new Properties();
        props.setProperty(RuntimeConstants.RESOURCE_LOADERS, "classpath");
        props.setProperty("resource.loader.classpath.class", ClasspathResourceLoader.class.getName());
        props.setProperty(RuntimeConstants.INPUT_ENCODING, StandardCharsets.UTF_8.name());
        props.setProperty(RuntimeConstants.ENCODING_DEFAULT, StandardCharsets.UTF_8.name());
        Velocity.init(props);
        initialized = true;
    }

    public static String render(String templatePath, Object model) {
        init();
        Template t = Velocity.getTemplate(templatePath, StandardCharsets.UTF_8.name());
        VelocityContext ctx = new VelocityContext();
        copy(ctx, model);
        StringWriter sw = new StringWriter();
        t.merge(ctx, sw);
        return sw.toString();
    }

    public static InputStream openTemplateStream(String templatePath) {
        return VelocityEngineHolder.class.getClassLoader().getResourceAsStream(templatePath);
    }

    @SuppressWarnings("unchecked")
    private static void copy(VelocityContext ctx, Object model) {
        if (model instanceof java.util.Map) {
            ((java.util.Map<String, Object>) model).forEach(ctx::put);
            return;
        }
        try {
            for (java.lang.reflect.Field f : model.getClass().getDeclaredFields()) {
                f.setAccessible(true);
                ctx.put(f.getName(), f.get(model));
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Failed to copy model to velocity context", e);
        }
    }
}
