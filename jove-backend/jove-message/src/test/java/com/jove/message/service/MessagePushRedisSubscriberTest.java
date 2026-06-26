package com.jove.message.service;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.Message;

import java.nio.charset.StandardCharsets;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class MessagePushRedisSubscriberTest {

    @Test
    void deliversMessageLocallyWhenRedisEventArrives() {
        MessagePushService pushService = mock(MessagePushService.class);
        MessagePushRedisSubscriber subscriber = new MessagePushRedisSubscriber(pushService);
        Message message = new Message() {
            @Override
            public byte[] getBody() {
                return "42".getBytes(StandardCharsets.UTF_8);
            }

            @Override
            public byte[] getChannel() {
                return MessagePushRedisSubscriber.CHANNEL.getBytes(StandardCharsets.UTF_8);
            }
        };

        subscriber.onMessage(message, null);

        verify(pushService).deliverLocal(42L);
    }
}
