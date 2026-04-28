package com.social.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.social.entity.Follow;
import com.social.entity.User;

import java.util.List;

public interface FollowService extends IService<Follow> {
    
    void follow(Long followerId, Long followingId);
    
    void unfollow(Long followerId, Long followingId);
    
    List<User> getFollowers(Long userId, Long currentUserId);
    
    List<User> getFollowing(Long userId, Long currentUserId);
    
    Long getFollowerCount(Long userId);
    
    Long getFollowingCount(Long userId);
    
    Boolean isFollowed(Long followerId, Long followingId);
}
