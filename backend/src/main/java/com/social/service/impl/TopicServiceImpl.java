package com.social.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.social.entity.*;
import com.social.mapper.*;
import com.social.service.PostService;
import com.social.service.TopicService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TopicServiceImpl extends ServiceImpl<TopicMapper, Topic> implements TopicService {

    private final PostTopicMapper postTopicMapper;
    private final UserTopicMapper userTopicMapper;
    private final PostService postService;

    @Override
    public Page<Topic> getHotTopics(Integer page, Integer size) {
        Page<Topic> topicPage = new Page<>(page, size);
        
        LambdaQueryWrapper<Topic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Topic::getStatus, 1)
                .orderByDesc(Topic::getPostCount)
                .orderByDesc(Topic::getFollowCount);
        
        return this.page(topicPage, wrapper);
    }

    @Override
    public Page<Topic> searchTopics(String keyword, Integer page, Integer size) {
        Page<Topic> topicPage = new Page<>(page, size);
        
        LambdaQueryWrapper<Topic> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Topic::getName, keyword)
                    .or().like(Topic::getDescription, keyword);
        }
        wrapper.eq(Topic::getStatus, 1)
                .orderByDesc(Topic::getPostCount);
        
        return this.page(topicPage, wrapper);
    }

    @Override
    public Topic getTopicById(Long topicId, Long currentUserId) {
        Topic topic = this.getById(topicId);
        if (topic == null) {
            return null;
        }
        
        if (currentUserId != null) {
            topic.setIsFollowed(isFollowed(currentUserId, topicId));
        } else {
            topic.setIsFollowed(false);
        }
        
        return topic;
    }

    @Override
    @Transactional
    public void followTopic(Long userId, Long topicId) {
        Topic topic = this.getById(topicId);
        if (topic == null) {
            throw new RuntimeException("话题不存在");
        }
        
        UserTopic exist = userTopicMapper.selectOne(new LambdaQueryWrapper<UserTopic>()
                .eq(UserTopic::getUserId, userId)
                .eq(UserTopic::getTopicId, topicId));
        
        if (exist != null) {
            return;
        }
        
        UserTopic userTopic = new UserTopic();
        userTopic.setUserId(userId);
        userTopic.setTopicId(topicId);
        userTopicMapper.insert(userTopic);
        
        this.update(new LambdaUpdateWrapper<Topic>()
                .setSql("follow_count = follow_count + 1")
                .eq(Topic::getId, topicId));
    }

    @Override
    @Transactional
    public void unfollowTopic(Long userId, Long topicId) {
        userTopicMapper.delete(new LambdaQueryWrapper<UserTopic>()
                .eq(UserTopic::getUserId, userId)
                .eq(UserTopic::getTopicId, topicId));
        
        this.update(new LambdaUpdateWrapper<Topic>()
                .setSql("follow_count = GREATEST(follow_count - 1, 0)")
                .eq(Topic::getId, topicId));
    }

    @Override
    public Boolean isFollowed(Long userId, Long topicId) {
        if (userId == null) {
            return false;
        }
        UserTopic userTopic = userTopicMapper.selectOne(new LambdaQueryWrapper<UserTopic>()
                .eq(UserTopic::getUserId, userId)
                .eq(UserTopic::getTopicId, topicId));
        return userTopic != null;
    }

    @Override
    public List<Topic> getTopicsByPost(Long postId) {
        List<PostTopic> postTopics = postTopicMapper.selectList(new LambdaQueryWrapper<PostTopic>()
                .eq(PostTopic::getPostId, postId));
        
        if (postTopics.isEmpty()) {
            return List.of();
        }
        
        List<Long> topicIds = postTopics.stream()
                .map(PostTopic::getTopicId)
                .collect(Collectors.toList());
        
        return this.listByIds(topicIds);
    }

    @Override
    @Transactional
    public void incrementPostCount(Long topicId) {
        this.update(new LambdaUpdateWrapper<Topic>()
                .setSql("post_count = post_count + 1")
                .eq(Topic::getId, topicId));
    }

    @Override
    @Transactional
    public void decrementPostCount(Long topicId) {
        this.update(new LambdaUpdateWrapper<Topic>()
                .setSql("post_count = GREATEST(post_count - 1, 0)")
                .eq(Topic::getId, topicId));
    }

    @Transactional
    public void addPostToTopics(Long postId, List<Long> topicIds) {
        if (topicIds == null || topicIds.isEmpty()) {
            return;
        }
        
        for (Long topicId : topicIds) {
            PostTopic exist = postTopicMapper.selectOne(new LambdaQueryWrapper<PostTopic>()
                    .eq(PostTopic::getPostId, postId)
                    .eq(PostTopic::getTopicId, topicId));
            
            if (exist == null) {
                PostTopic postTopic = new PostTopic();
                postTopic.setPostId(postId);
                postTopic.setTopicId(topicId);
                postTopicMapper.insert(postTopic);
                
                incrementPostCount(topicId);
            }
        }
    }

    public Page<Post> getPostsByTopic(Long topicId, Long currentUserId, Integer page, Integer size) {
        Page<PostTopic> postTopicPage = new Page<>(page, size);
        
        LambdaQueryWrapper<PostTopic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PostTopic::getTopicId, topicId)
                .orderByDesc(PostTopic::getCreatedAt);
        
        Page<PostTopic> result = postTopicMapper.selectPage(postTopicPage, wrapper);
        
        List<Long> postIds = result.getRecords().stream()
                .map(PostTopic::getPostId)
                .collect(Collectors.toList());
        
        Page<Post> postPage = new Page<>(page, size);
        if (postIds.isEmpty()) {
            postPage.setRecords(List.of());
            return postPage;
        }
        
        List<Post> posts = postService.listByIds(postIds);
        
        posts.sort((p1, p2) -> {
            int idx1 = postIds.indexOf(p1.getId());
            int idx2 = postIds.indexOf(p2.getId());
            return Integer.compare(idx1, idx2);
        });
        
        posts = postService.enrichPosts(posts, currentUserId);
        
        postPage.setRecords(posts);
        postPage.setTotal(result.getTotal());
        
        return postPage;
    }
}
