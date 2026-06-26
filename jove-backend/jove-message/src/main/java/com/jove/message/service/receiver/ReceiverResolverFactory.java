package com.jove.message.service.receiver;

import com.jove.message.domain.enums.ReceiverType;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class ReceiverResolverFactory {

    private final Map<ReceiverType, ReceiverResolver> resolvers = new EnumMap<>(ReceiverType.class);

    public ReceiverResolverFactory(List<ReceiverResolver> impls) {
        for (ReceiverResolver r : impls) {
            resolvers.put(r.supportType(), r);
        }
    }

    public ReceiverResolver get(ReceiverType type) {
        return resolvers.get(type);
    }
}
