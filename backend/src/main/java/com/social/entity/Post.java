package com.social.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("posts")
public class Post implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private String title;
    
    private String content;
    
    private Integer postType;
    
    private String imageUrls;
    
    private Long viewCount;
    
    private Long likeCount;
    
    private Long commentCount;
    
    private Long favoriteCount;
    
    private Long shareCount;
    
    private Integer auditStatus;
    
    private String auditReason;
    
    @TableLogic
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    @TableField(exist = false)
    private User author;
    
    @TableField(exist = false)
    private List<String> imageList;
    
    @TableField(exist = false)
    private List<Topic> topics;
    
    @TableField(exist = false)
    private Boolean isLiked;
    
    @TableField(exist = false)
    private Boolean isFavorited;
}
