package com.social.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.social.dto.LoginDTO;
import com.social.dto.RegisterDTO;
import com.social.entity.Follow;
import com.social.entity.Post;
import com.social.entity.User;
import com.social.mapper.UserMapper;
import com.social.service.FollowService;
import com.social.service.PostService;
import com.social.service.UserService;
import com.social.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final FollowService followService;
    private final PostService postService;

    @Override
    public Map<String, Object> login(LoginDTO loginDTO) {
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, loginDTO.getUsername()));
        
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        if (user.getStatus() != 1) {
            throw new RuntimeException("账号已被禁用");
        }
        
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        
        return result;
    }

    @Override
    public User register(RegisterDTO registerDTO) {
        User existUser = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, registerDTO.getUsername()));
        
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setNickname(StringUtils.hasText(registerDTO.getNickname()) ? registerDTO.getNickname() : registerDTO.getUsername());
        user.setEmail(registerDTO.getEmail());
        user.setPhone(registerDTO.getPhone());
        user.setStatus(1);
        user.setGender(0);
        
        this.save(user);
        
        user.setPassword(null);
        return user;
    }

    @Override
    public User getCurrentUser(Long userId) {
        User user = this.getById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    @Override
    public User updateUser(Long userId, User user) {
        User existUser = this.getById(userId);
        if (existUser == null) {
            throw new RuntimeException("用户不存在");
        }
        
        if (StringUtils.hasText(user.getNickname())) {
            existUser.setNickname(user.getNickname());
        }
        if (StringUtils.hasText(user.getAvatar())) {
            existUser.setAvatar(user.getAvatar());
        }
        if (StringUtils.hasText(user.getBio())) {
            existUser.setBio(user.getBio());
        }
        if (user.getGender() != null) {
            existUser.setGender(user.getGender());
        }
        if (user.getBirthday() != null) {
            existUser.setBirthday(user.getBirthday());
        }
        if (StringUtils.hasText(user.getLocation())) {
            existUser.setLocation(user.getLocation());
        }
        
        this.updateById(existUser);
        existUser.setPassword(null);
        return existUser;
    }

    @Override
    public Page<User> searchUsers(String keyword, Integer page, Integer size) {
        Page<User> userPage = new Page<>(page, size);
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getBio, keyword);
        }
        wrapper.orderByDesc(User::getCreatedAt);
        
        Page<User> result = this.page(userPage, wrapper);
        result.getRecords().forEach(user -> user.setPassword(null));
        
        return result;
    }

    @Override
    public Long getFollowerCount(Long userId) {
        return followService.getFollowerCount(userId);
    }

    @Override
    public Long getFollowingCount(Long userId) {
        return followService.getFollowingCount(userId);
    }

    @Override
    public Long getPostCount(Long userId) {
        return postService.count(new LambdaQueryWrapper<Post>()
                .eq(Post::getUserId, userId)
                .eq(Post::getStatus, 1)
                .eq(Post::getAuditStatus, 1));
    }

    @Override
    public Boolean isFollowed(Long currentUserId, Long targetUserId) {
        if (currentUserId == null) {
            return false;
        }
        return followService.isFollowed(currentUserId, targetUserId);
    }
}
