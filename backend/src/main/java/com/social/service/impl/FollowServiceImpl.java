package com.social.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.social.entity.Follow;
import com.social.entity.User;
import com.social.mapper.FollowMapper;
import com.social.service.FollowService;
import com.social.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FollowServiceImpl extends ServiceImpl<FollowMapper, Follow> implements FollowService {

    private final UserService userService;

    @Override
    public void follow(Long followerId, Long followingId) {
        if (followerId.equals(followingId)) {
            throw new RuntimeException("不能关注自己");
        }
        
        Follow exist = this.getOne(new LambdaQueryWrapper<Follow>()
                .eq(Follow::getFollowerId, followerId)
                .eq(Follow::getFollowingId, followingId));
        
        if (exist != null) {
            return;
        }
        
        Follow follow = new Follow();
        follow.setFollowerId(followerId);
        follow.setFollowingId(followingId);
        this.save(follow);
    }

    @Override
    public void unfollow(Long followerId, Long followingId) {
        this.remove(new LambdaQueryWrapper<Follow>()
                .eq(Follow::getFollowerId, followerId)
                .eq(Follow::getFollowingId, followingId));
    }

    @Override
    public List<User> getFollowers(Long userId, Long currentUserId) {
        List<Follow> follows = this.list(new LambdaQueryWrapper<Follow>()
                .eq(Follow::getFollowingId, userId)
                .orderByDesc(Follow::getCreatedAt));
        
        return follows.stream()
                .map(follow -> {
                    User user = userService.getCurrentUser(follow.getFollowerId());
                    if (user != null && currentUserId != null) {
                        user.setIsFollowed(isFollowed(currentUserId, follow.getFollowerId()));
                    }
                    return user;
                })
                .filter(user -> user != null)
                .collect(Collectors.toList());
    }

    @Override
    public List<User> getFollowing(Long userId, Long currentUserId) {
        List<Follow> follows = this.list(new LambdaQueryWrapper<Follow>()
                .eq(Follow::getFollowerId, userId)
                .orderByDesc(Follow::getCreatedAt));
        
        return follows.stream()
                .map(follow -> {
                    User user = userService.getCurrentUser(follow.getFollowingId());
                    if (user != null && currentUserId != null) {
                        user.setIsFollowed(isFollowed(currentUserId, follow.getFollowingId()));
                    }
                    return user;
                })
                .filter(user -> user != null)
                .collect(Collectors.toList());
    }

    @Override
    public Long getFollowerCount(Long userId) {
        return this.count(new LambdaQueryWrapper<Follow>()
                .eq(Follow::getFollowingId, userId));
    }

    @Override
    public Long getFollowingCount(Long userId) {
        return this.count(new LambdaQueryWrapper<Follow>()
                .eq(Follow::getFollowerId, userId));
    }

    @Override
    public Boolean isFollowed(Long followerId, Long followingId) {
        if (followerId == null || followingId == null) {
            return false;
        }
        Follow follow = this.getOne(new LambdaQueryWrapper<Follow>()
                .eq(Follow::getFollowerId, followerId)
                .eq(Follow::getFollowingId, followingId));
        return follow != null;
    }
}
