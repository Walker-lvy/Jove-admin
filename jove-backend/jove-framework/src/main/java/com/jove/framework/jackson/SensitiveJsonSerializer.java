package com.jove.framework.jackson;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.jove.common.annotation.Sensitive;
import com.jove.common.utils.DesensitizeUtils;

import java.io.IOException;

/**
 * 数据脱敏 JSON 序列化器
 * <p>
 * 配合 @Sensitive 注解使用，在 JSON 序列化时自动对敏感字段脱敏。
 * </p>
 *
 * @author jove
 */
public class SensitiveJsonSerializer extends JsonSerializer<String> implements ContextualSerializer {

    private Sensitive sensitive;

    public SensitiveJsonSerializer() {
    }

    public SensitiveJsonSerializer(Sensitive sensitive) {
        this.sensitive = sensitive;
    }

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value != null && sensitive != null) {
            gen.writeString(DesensitizeUtils.desensitize(value, sensitive.strategy()));
        } else {
            gen.writeString(value);
        }
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property) throws JsonMappingException {
        if (property != null) {
            if (property.getType().getRawClass().equals(String.class)) {
                Sensitive annotation = property.getAnnotation(Sensitive.class);
                if (annotation == null) {
                    annotation = property.getContextAnnotation(Sensitive.class);
                }
                if (annotation != null) {
                    return new SensitiveJsonSerializer(annotation);
                }
            }
            return prov.findValueSerializer(property.getType(), property);
        }
        return this;
    }
}
