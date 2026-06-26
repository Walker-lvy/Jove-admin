package com.jove.message.service.receiver;

import com.jove.message.domain.SysMessage;
import com.jove.message.domain.enums.ReceiverType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DeptReceiverResolver implements ReceiverResolver {

    @Autowired(required = false)
    private UserLookupGateway userLookup;

    @Override
    public ReceiverType supportType() {
        return ReceiverType.DEPT;
    }

    @Override
    public List<Long> resolve(SysMessage message) {
        if (userLookup == null) return List.of();
        String value = message.getReceiverValue();
        if (value == null || value.isBlank()) return List.of();
        String json = value.trim();
        if (!json.startsWith("[")) return List.of();
        try {
            String inner = json.substring(1, json.length() - 1).trim();
            if (inner.isEmpty()) return List.of();
            List<Long> deptIds = java.util.Arrays.stream(inner.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(Long::parseLong)
                    .toList();
            return userLookup.activeUserIdsByDeptIds(deptIds);
        } catch (Exception e) {
            return List.of();
        }
    }
}
