package com.jove.message.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jove.message.domain.enums.PushStatus;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("sys_message_receiver")
public class SysMessageReceiver implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long messageId;

    private Long userId;

    private PushStatus pushStatus;

    private String pushChannel;

    private LocalDateTime pushTime;

    private Integer isRead;

    private LocalDateTime readTime;

    private Integer isRevoked;

    private LocalDateTime revokeTime;

    private LocalDateTime createTime;
}
