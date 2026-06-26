package com.jove.message.service.receiver;

import com.jove.message.domain.SysMessage;
import com.jove.message.domain.enums.ReceiverType;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class UserReceiverResolver implements ReceiverResolver {

    @Override
    public ReceiverType supportType() {
        return ReceiverType.USER;
    }

    @Override
    public List<Long> resolve(SysMessage message) {
        if (message.getReceiverValue() == null || message.getReceiverValue().isBlank()) {
            return List.of();
        }
        try {
            String json = message.getReceiverValue().trim();
            if (json.startsWith("[")) {
                return parseLongList(json);
            }
            return List.of(Long.parseLong(json));
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private List<Long> parseLongList(String json) {
        String inner = json.substring(1, json.length() - 1).trim();
        if (inner.isEmpty()) return List.of();
        return java.util.Arrays.stream(inner.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::parseLong)
                .toList();
    }
}
