package com.jove.message.domain.dto;

import com.jove.message.domain.enums.PushStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReceiverDetailVo {

    private Long id;
    private Long messageId;
    private Long userId;
    private String title;
    private String content;
    private String msgCategory;
    private String link;
    private String username;
    private String nickname;
    private Long deptId;
    private String deptName;
    private PushStatus pushStatus;
    private String pushChannel;
    private LocalDateTime pushTime;
    private Integer isRead;
    private LocalDateTime readTime;
    private Integer isRevoked;
    private LocalDateTime revokeTime;
}
