package com.social.controller;

import com.social.entity.User;
import com.social.service.FollowService;
import com.social.utils.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/follows")
@RequiredArgsConstructor
public class FollowController {

    private final FollowService followService;

    @PostMapping("/{followingId}")
    public Result<Void> follow(@PathVariable Long followingId,
                                @RequestAttribute("userId") Long userId) {
        followService.follow(userId, followingId);
        return Result.success();
    }

    @DeleteMapping("/{followingId}")
    public Result<Void> unfollow(@PathVariable Long followingId,
                                   @RequestAttribute("userId") Long userId) {
        followService.unfollow(userId, followingId);
        return Result.success();
    }

    @GetMapping("/followers/{userId}")
    public Result<List<User>> getFollowers(@PathVariable Long userId,
                                             @RequestAttribute(value = "userId", required = false) Long currentUserId) {
        List<User> followers = followService.getFollowers(userId, currentUserId);
        return Result.success(followers);
    }

    @GetMapping("/following/{userId}")
    public Result<List<User>> getFollowing(@PathVariable Long userId,
                                             @RequestAttribute(value = "userId", required = false) Long currentUserId) {
        List<User> following = followService.getFollowing(userId, currentUserId);
        return Result.success(following);
    }

    @GetMapping("/check/{followingId}")
    public Result<Boolean> isFollowed(@PathVariable Long followingId,
                                        @RequestAttribute("userId") Long userId) {
        Boolean isFollowed = followService.isFollowed(userId, followingId);
        return Result.success(isFollowed);
    }
}
