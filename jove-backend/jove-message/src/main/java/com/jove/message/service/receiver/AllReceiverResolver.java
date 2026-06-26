package com.jove.message.service.receiver;

import com.jove.message.domain.SysMessage;
import com.jove.message.domain.enums.ReceiverType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AllReceiverResolver implements ReceiverResolver {

    @Autowired(required = false)
    private UserLookupGateway userLookup;

    @Override
    public ReceiverType supportType() {
        return ReceiverType.ALL;
    }

    @Override
    public List<Long> resolve(SysMessage message) {
        if (userLookup == null) return List.of();
        return userLookup.allActiveUserIds();
    }
}
