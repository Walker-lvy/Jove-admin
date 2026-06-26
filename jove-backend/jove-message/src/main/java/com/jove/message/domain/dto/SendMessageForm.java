package com.jove.message.domain.dto;

import com.jove.message.domain.enums.ReceiverType;
import com.jove.message.domain.enums.SendType;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SendMessageForm {

    @NotBlank(message = "消息标题不能为空")
    private String title;

    @NotBlank(message = "消息内容不能为空")
    private String content;

    private String msgCategory;

    private String link;

    private ReceiverType receiverType;

    private List<Long> receiverIds;

    private SendType sendType;

    private LocalDateTime scheduledTime;
}
