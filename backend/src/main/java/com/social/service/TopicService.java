package com.social.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.social.entity.Post;
import com.social.entity.Topic;

import java.util.List;

public interface TopicService extends IService<Topic> {
    
    Page<Topic> getHotTopics(Integer page, Integer size);
    
    Page<Topic> searchTopics(String keyword, Integer page, Integer size);
    
    Topic getTopicById(Long topicId, Long currentUserId);
    
    void followTopic(Long userId, Long topicId);
    
    void unfollowTopic(Long userId, Long topicId);
    
    Boolean isFollowed(Long userId, Long topicId);
    
    List<Topic> getTopicsByPost(Long postId);
    
    void incrementPostCount(Long topicId);
    
    void decrementPostCount(Long topicId);
    
    void addPostToTopics(Long postId, List<Long> topicIds);
    
    Page<Post> getPostsByTopic(Long topicId, Long currentUserId, Integer page, Integer size);
}
