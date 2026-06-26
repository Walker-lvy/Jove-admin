package com.jove.file.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文件存储记录实体
 * <p>sys_file 表无 deleted 字段，不继承 BasePO</p>
 *
 * @author jove
 */
@Data
@TableName("sys_file")
public class SysFile implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 业务模块（如 system/user, file/attachment） */
    private String bizModule;

    /** 业务实体ID */
    private String bizId;

    /** 原始文件名 */
    private String originalName;

    /** 存储文件名（UUID） */
    private String storedName;

    /** 存储路径 */
    private String filePath;

    /** 文件大小（字节） */
    private Long fileSize;

    /** MIME 类型 */
    private String fileType;

    /** 文件后缀 */
    private String fileSuffix;

    /** 存储类型（local/minio/oss） */
    private String storageType;

    /** 访问URL */
    private String url;

    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
