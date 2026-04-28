package com.social.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("follows")
public class Follow implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long followerId;
    
    private Long followingId;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(exist = false)
    private User followingUser;
    
    @TableField(exist = false)
    private User followerUser;
}
