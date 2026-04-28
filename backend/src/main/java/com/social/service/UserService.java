package com.social.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.social.dto.LoginDTO;
import com.social.dto.RegisterDTO;
import com.social.entity.User;

import java.util.Map;

public interface UserService extends IService<User> {
    
    Map<String, Object> login(LoginDTO loginDTO);
    
    User register(RegisterDTO registerDTO);
    
    User getCurrentUser(Long userId);
    
    User updateUser(Long userId, User user);
    
    Page<User> searchUsers(String keyword, Integer page, Integer size);
    
    Long getFollowerCount(Long userId);
    
    Long getFollowingCount(Long userId);
    
    Long getPostCount(Long userId);
    
    Boolean isFollowed(Long currentUserId, Long targetUserId);
}
