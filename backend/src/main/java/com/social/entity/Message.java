package com.social.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("messages")
public class Message implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long conversationId;
    
    private Long fromUserId;
    
    private Long toUserId;
    
    private String content;
    
    private Integer messageType;
    
    private String mediaUrl;
    
    private Integer isRead;
    
    private LocalDateTime readTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(exist = false)
    private User fromUser;
    
    @TableField(exist = false)
    private User toUser;
}
