package com.jove.message.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jove.message.domain.enums.ReceiverType;
import com.jove.message.domain.enums.SendStatus;
import com.jove.message.domain.enums.SendType;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("sys_message")
public class SysMessage implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String content;

    private String msgCategory;

    private Long senderId;

    private String senderName;

    private String link;

    private ReceiverType receiverType;

    private String receiverValue;

    private String receiverSnapshot;

    private SendType sendType;

    private LocalDateTime scheduledTime;

    private SendStatus sendStatus;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
