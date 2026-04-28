package com.social.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("sensitive_words")
public class SensitiveWord implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String word;
    
    private Integer category;
    
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
