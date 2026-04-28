package com.social.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("audit_logs")
public class AuditLog implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Integer contentType;
    
    private Long contentId;
    
    private Long userId;
    
    private Long auditorId;
    
    private Integer auditStatus;
    
    private String auditReason;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
