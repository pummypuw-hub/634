package com.social.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("users")
public class User implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String username;
    
    private String password;
    
    private String nickname;
    
    private String avatar;
    
    private String email;
    
    private String phone;
    
    private String bio;
    
    private Integer gender;
    
    private LocalDate birthday;
    
    private String location;
    
    @TableLogic
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    @TableField(exist = false)
    private Long followerCount;
    
    @TableField(exist = false)
    private Long followingCount;
    
    @TableField(exist = false)
    private Long postCount;
    
    @TableField(exist = false)
    private Boolean isFollowed;
}
