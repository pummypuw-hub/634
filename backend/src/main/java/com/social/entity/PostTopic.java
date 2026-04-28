package com.social.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("post_topics")
public class PostTopic implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long postId;
    
    private Long topicId;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
