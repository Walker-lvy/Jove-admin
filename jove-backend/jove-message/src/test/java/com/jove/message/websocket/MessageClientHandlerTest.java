package com.jove.message.websocket;

import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.HashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.ArgumentCaptor;

class MessageClientHandlerTest {

    @Test
    void repliesPongWhenClientSendsPing() throws Exception {
        MessageClientHandler handler = new MessageClientHandler(mock(ApplicationEventPublisher.class));
        WebSocketSession session = mock(WebSocketSession.class);
        HashMap<String, Object> attributes = new HashMap<>();
        attributes.put("userId", 100L);
        when(session.getAttributes()).thenReturn(attributes);

        handler.handleTextMessage(session, new TextMessage("{\"type\":\"ping\",\"ts\":123}"));

        ArgumentCaptor<TextMessage> captor = ArgumentCaptor.forClass(TextMessage.class);
        verify(session).sendMessage(captor.capture());
        assertThat(captor.getValue().getPayload()).contains("\"type\":\"pong\"", "\"ts\":123");
    }
}
