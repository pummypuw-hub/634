package com.social.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.social.entity.User;
import com.social.service.UserService;
import com.social.utils.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/current")
    public Result<User> getCurrentUser(@RequestAttribute("userId") Long userId) {
        User user = userService.getCurrentUser(userId);
        return Result.success(user);
    }

    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id, 
                                     @RequestAttribute(value = "userId", required = false) Long currentUserId) {
        User user = userService.getCurrentUser(id);
        if (currentUserId != null) {
            user.setIsFollowed(userService.isFollowed(currentUserId, id));
        }
        user.setFollowerCount(userService.getFollowerCount(id));
        user.setFollowingCount(userService.getFollowingCount(id));
        user.setPostCount(userService.getPostCount(id));
        user.setPassword(null);
        return Result.success(user);
    }

    @PutMapping("/current")
    public Result<User> updateCurrentUser(@RequestAttribute("userId") Long userId, 
                                            @RequestBody User user) {
        User updatedUser = userService.updateUser(userId, user);
        return Result.success(updatedUser);
    }

    @GetMapping("/search")
    public Result<Page<User>> searchUsers(@RequestParam(required = false) String keyword,
                                            @RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "20") Integer size,
                                            @RequestAttribute(value = "userId", required = false) Long currentUserId) {
        Page<User> users = userService.searchUsers(keyword, page, size);
        if (currentUserId != null) {
            users.getRecords().forEach(user -> {
                user.setIsFollowed(userService.isFollowed(currentUserId, user.getId()));
                user.setPassword(null);
            });
        }
        return Result.success(users);
    }
}
