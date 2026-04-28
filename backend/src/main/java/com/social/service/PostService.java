package com.social.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.social.dto.PostCreateDTO;
import com.social.entity.Post;

import java.util.List;

public interface PostService extends IService<Post> {
    
    Post createPost(Long userId, PostCreateDTO postDTO);
    
    Post getPostById(Long postId, Long currentUserId);
    
    Page<Post> getPostsByUser(Long userId, Long currentUserId, Integer page, Integer size);
    
    Page<Post> getPostsByTopic(Long topicId, Long currentUserId, Integer page, Integer size);
    
    Page<Post> getHotPosts(Long currentUserId, Integer page, Integer size);
    
    Page<Post> getRecommendPosts(Long userId, Integer page, Integer size);
    
    Page<Post> getPostsByFollowedUsers(Long userId, Integer page, Integer size);
    
    Page<Post> searchPosts(String keyword, Long currentUserId, Integer page, Integer size);
    
    void deletePost(Long userId, Long postId);
    
    void incrementViewCount(Long postId);
    
    List<Post> enrichPosts(List<Post> posts, Long currentUserId);
    
    void likePost(Long userId, Long postId);
    
    void unlikePost(Long userId, Long postId);
    
    void favoritePost(Long userId, Long postId);
    
    void unfavoritePost(Long userId, Long postId);
    
    Page<Post> getFavoritePosts(Long userId, Integer page, Integer size);
    
    double calculateHotScore(Post post);
}
