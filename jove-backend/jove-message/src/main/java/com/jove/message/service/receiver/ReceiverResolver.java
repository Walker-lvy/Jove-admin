package com.jove.message.service.receiver;

import com.jove.message.domain.SysMessage;
import com.jove.message.domain.enums.ReceiverType;

import java.util.List;

public interface ReceiverResolver {

    ReceiverType supportType();

    List<Long> resolve(SysMessage message);
}
