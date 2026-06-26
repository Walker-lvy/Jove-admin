package com.jove.message.domain.dto;

import com.jove.message.domain.enums.SendStatus;
import com.jove.message.domain.enums.SendType;
import com.jove.message.domain.enums.ReceiverType;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class MessageDetailVo {

    private Long id;
    private String title;
    private String content;
    private String msgCategory;
    private Long senderId;
    private String senderName;
    private String link;
    private ReceiverType receiverType;
    private List<Long> receiverIds;
    private SendType sendType;
    private LocalDateTime scheduledTime;
    private SendStatus sendStatus;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    private Integer receiverCount;
    private Integer pushSuccess;
    private Integer pushPending;
    private Integer pushFailed;
    private Integer revokedCount;
    private Integer readCount;
}
