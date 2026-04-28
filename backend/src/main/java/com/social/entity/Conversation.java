package com.social.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("conversations")
public class Conversation implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long user1Id;
    
    private Long user2Id;
    
    private String lastMessage;
    
    private LocalDateTime lastMessageTime;
    
    private Integer unreadCountUser1;
    
    private Integer unreadCountUser2;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    @TableField(exist = false)
    private User targetUser;
    
    @TableField(exist = false)
    private Integer unreadCount;
}
