package com.social.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.social.dto.PostCreateDTO;
import com.social.entity.Post;
import com.social.service.PostService;
import com.social.utils.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    public Result<Post> createPost(@RequestAttribute("userId") Long userId,
                                    @Valid @RequestBody PostCreateDTO postDTO) {
        Post post = postService.createPost(userId, postDTO);
        return Result.success(post);
    }

    @GetMapping("/{id}")
    public Result<Post> getPostById(@PathVariable Long id,
                                      @RequestAttribute(value = "userId", required = false) Long currentUserId) {
        postService.incrementViewCount(id);
        Post post = postService.getPostById(id, currentUserId);
        return Result.success(post);
    }

    @GetMapping("/user/{userId}")
    public Result<Page<Post>> getPostsByUser(@PathVariable Long userId,
                                                @RequestAttribute(value = "userId", required = false) Long currentUserId,
                                                @RequestParam(defaultValue = "1") Integer page,
                                                @RequestParam(defaultValue = "20") Integer size) {
        Page<Post> posts = postService.getPostsByUser(userId, currentUserId, page, size);
        return Result.success(posts);
    }

    @GetMapping("/topic/{topicId}")
    public Result<Page<Post>> getPostsByTopic(@PathVariable Long topicId,
                                                 @RequestAttribute(value = "userId", required = false) Long currentUserId,
                                                 @RequestParam(defaultValue = "1") Integer page,
                                                 @RequestParam(defaultValue = "20") Integer size) {
        Page<Post> posts = postService.getPostsByTopic(topicId, currentUserId, page, size);
        return Result.success(posts);
    }

    @GetMapping("/hot")
    public Result<Page<Post>> getHotPosts(@RequestAttribute(value = "userId", required = false) Long currentUserId,
                                             @RequestParam(defaultValue = "1") Integer page,
                                             @RequestParam(defaultValue = "20") Integer size) {
        Page<Post> posts = postService.getHotPosts(currentUserId, page, size);
        return Result.success(posts);
    }

    @GetMapping("/recommend")
    public Result<Page<Post>> getRecommendPosts(@RequestAttribute(value = "userId", required = false) Long userId,
                                                  @RequestParam(defaultValue = "1") Integer page,
                                                  @RequestParam(defaultValue = "20") Integer size) {
        Page<Post> posts = postService.getRecommendPosts(userId, page, size);
        return Result.success(posts);
    }

    @GetMapping("/following")
    public Result<Page<Post>> getPostsByFollowedUsers(@RequestAttribute("userId") Long userId,
                                                         @RequestParam(defaultValue = "1") Integer page,
                                                         @RequestParam(defaultValue = "20") Integer size) {
        Page<Post> posts = postService.getPostsByFollowedUsers(userId, page, size);
        return Result.success(posts);
    }

    @GetMapping("/search")
    public Result<Page<Post>> searchPosts(@RequestParam String keyword,
                                            @RequestAttribute(value = "userId", required = false) Long currentUserId,
                                            @RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "20") Integer size) {
        Page<Post> posts = postService.searchPosts(keyword, currentUserId, page, size);
        return Result.success(posts);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deletePost(@PathVariable Long id,
                                     @RequestAttribute("userId") Long userId) {
        postService.deletePost(userId, id);
        return Result.success();
    }

    @PostMapping("/{id}/like")
    public Result<Void> likePost(@PathVariable Long id,
                                   @RequestAttribute("userId") Long userId) {
        postService.likePost(userId, id);
        return Result.success();
    }

    @DeleteMapping("/{id}/like")
    public Result<Void> unlikePost(@PathVariable Long id,
                                     @RequestAttribute("userId") Long userId) {
        postService.unlikePost(userId, id);
        return Result.success();
    }

    @PostMapping("/{id}/favorite")
    public Result<Void> favoritePost(@PathVariable Long id,
                                       @RequestAttribute("userId") Long userId) {
        postService.favoritePost(userId, id);
        return Result.success();
    }

    @DeleteMapping("/{id}/favorite")
    public Result<Void> unfavoritePost(@PathVariable Long id,
                                         @RequestAttribute("userId") Long userId) {
        postService.unfavoritePost(userId, id);
        return Result.success();
    }

    @GetMapping("/favorites")
    public Result<Page<Post>> getFavoritePosts(@RequestAttribute("userId") Long userId,
                                                  @RequestParam(defaultValue = "1") Integer page,
                                                  @RequestParam(defaultValue = "20") Integer size) {
        Page<Post> posts = postService.getFavoritePosts(userId, page, size);
        return Result.success(posts);
    }
}
