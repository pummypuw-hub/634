package com.social.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.social.dto.PostCreateDTO;
import com.social.entity.*;
import com.social.mapper.*;
import com.social.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    private final UserService userService;
    private final TopicService topicService;
    private final SensitiveWordService sensitiveWordService;
    private final PostLikeMapper postLikeMapper;
    private final FavoriteMapper favoriteMapper;
    private final FollowMapper followMapper;
    private final CommentMapper commentMapper;

    @Override
    @Transactional
    public Post createPost(Long userId, PostCreateDTO postDTO) {
        String title = postDTO.getTitle();
        String content = postDTO.getContent();
        
        String fullContent = (title != null ? title : "") + " " + content;
        SensitiveWordService.AuditResult auditResult = sensitiveWordService.auditContent(fullContent, userId, 1, null);
        
        if (!auditResult.passed()) {
            log.warn("内容审核不通过，用户: {}, 原因: {}", userId, auditResult.reason());
            throw new RuntimeException("内容包含违规信息: " + auditResult.reason());
        }
        
        Post post = new Post();
        post.setUserId(userId);
        post.setTitle(title);
        post.setContent(content);
        post.setPostType(postDTO.getPostType() != null ? postDTO.getPostType() : 1);
        
        if (postDTO.getImageUrls() != null && !postDTO.getImageUrls().isEmpty()) {
            post.setImageUrls(JSON.toJSONString(postDTO.getImageUrls()));
        }
        
        post.setViewCount(0L);
        post.setLikeCount(0L);
        post.setCommentCount(0L);
        post.setFavoriteCount(0L);
        post.setShareCount(0L);
        post.setAuditStatus(1);
        post.setStatus(1);
        
        this.save(post);
        
        if (postDTO.getTopicIds() != null && !postDTO.getTopicIds().isEmpty()) {
            topicService.addPostToTopics(post.getId(), postDTO.getTopicIds());
        }
        
        return post;
    }

    @Override
    public Post getPostById(Long postId, Long currentUserId) {
        Post post = this.getById(postId);
        if (post == null) {
            return null;
        }
        
        enrichPost(post, currentUserId);
        return post;
    }

    @Override
    public Page<Post> getPostsByUser(Long userId, Long currentUserId, Integer page, Integer size) {
        Page<Post> postPage = new Page<>(page, size);
        
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Post::getUserId, userId)
                .eq(Post::getStatus, 1)
                .eq(Post::getAuditStatus, 1)
                .orderByDesc(Post::getCreatedAt);
        
        Page<Post> result = this.page(postPage, wrapper);
        result.setRecords(enrichPosts(result.getRecords(), currentUserId));
        
        return result;
    }

    @Override
    public Page<Post> getPostsByTopic(Long topicId, Long currentUserId, Integer page, Integer size) {
        return topicService.getPostsByTopic(topicId, currentUserId, page, size);
    }

    @Override
    public Page<Post> getHotPosts(Long currentUserId, Integer page, Integer size) {
        Page<Post> postPage = new Page<>(page, size);
        
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Post::getStatus, 1)
                .eq(Post::getAuditStatus, 1)
                .orderByDesc(Post::getLikeCount)
                .orderByDesc(Post::getCreatedAt);
        
        Page<Post> result = this.page(postPage, wrapper);
        result.setRecords(enrichPosts(result.getRecords(), currentUserId));
        
        return result;
    }

    @Override
    public Page<Post> getRecommendPosts(Long userId, Integer page, Integer size) {
        Page<Post> postPage = new Page<>(page, size);
        
        List<Follow> follows = followMapper.selectList(new LambdaQueryWrapper<Follow>()
                .eq(Follow::getFollowerId, userId));
        
        List<Long> followedUserIds = follows.stream()
                .map(Follow::getFollowingId)
                .collect(Collectors.toList());
        
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Post::getStatus, 1)
                .eq(Post::getAuditStatus, 1);
        
        if (!followedUserIds.isEmpty()) {
            wrapper.and(w -> w.in(Post::getUserId, followedUserIds)
                    .or().apply("true"));
        }
        
        wrapper.orderByDesc(Post::getCreatedAt);
        
        Page<Post> result = this.page(postPage, wrapper);
        result.setRecords(enrichPosts(result.getRecords(), userId));
        
        return result;
    }

    @Override
    public Page<Post> getPostsByFollowedUsers(Long userId, Integer page, Integer size) {
        Page<Post> postPage = new Page<>(page, size);
        
        List<Follow> follows = followMapper.selectList(new LambdaQueryWrapper<Follow>()
                .eq(Follow::getFollowerId, userId));
        
        List<Long> followedUserIds = follows.stream()
                .map(Follow::getFollowingId)
                .collect(Collectors.toList());
        
        if (followedUserIds.isEmpty()) {
            postPage.setRecords(new ArrayList<>());
            return postPage;
        }
        
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Post::getUserId, followedUserIds)
                .eq(Post::getStatus, 1)
                .eq(Post::getAuditStatus, 1)
                .orderByDesc(Post::getCreatedAt);
        
        Page<Post> result = this.page(postPage, wrapper);
        result.setRecords(enrichPosts(result.getRecords(), userId));
        
        return result;
    }

    @Override
    public Page<Post> searchPosts(String keyword, Long currentUserId, Integer page, Integer size) {
        Page<Post> postPage = new Page<>(page, size);
        
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Post::getTitle, keyword)
                    .or().like(Post::getContent, keyword);
        }
        wrapper.eq(Post::getStatus, 1)
                .eq(Post::getAuditStatus, 1)
                .orderByDesc(Post::getCreatedAt);
        
        Page<Post> result = this.page(postPage, wrapper);
        result.setRecords(enrichPosts(result.getRecords(), currentUserId));
        
        return result;
    }

    @Override
    @Transactional
    public void deletePost(Long userId, Long postId) {
        Post post = this.getById(postId);
        if (post == null) {
            throw new RuntimeException("内容不存在");
        }
        
        if (!post.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此内容");
        }
        
        this.removeById(postId);
    }

    @Override
    @Transactional
    public void incrementViewCount(Long postId) {
        this.update(new LambdaUpdateWrapper<Post>()
                .setSql("view_count = view_count + 1")
                .eq(Post::getId, postId));
    }

    @Override
    public List<Post> enrichPosts(List<Post> posts, Long currentUserId) {
        for (Post post : posts) {
            enrichPost(post, currentUserId);
        }
        return posts;
    }

    private void enrichPost(Post post, Long currentUserId) {
        if (StringUtils.hasText(post.getImageUrls())) {
            try {
                post.setImageList(JSON.parseArray(post.getImageUrls(), String.class));
            } catch (Exception e) {
                post.setImageList(new ArrayList<>());
            }
        }
        
        User author = userService.getCurrentUser(post.getUserId());
        if (author != null) {
            author.setPassword(null);
            post.setAuthor(author);
        }
        
        if (currentUserId != null) {
            PostLike postLike = postLikeMapper.selectOne(new LambdaQueryWrapper<PostLike>()
                    .eq(PostLike::getPostId, post.getId())
                    .eq(PostLike::getUserId, currentUserId));
            post.setIsLiked(postLike != null);
            
            Favorite favorite = favoriteMapper.selectOne(new LambdaQueryWrapper<Favorite>()
                    .eq(Favorite::getPostId, post.getId())
                    .eq(Favorite::getUserId, currentUserId));
            post.setIsFavorited(favorite != null);
        } else {
            post.setIsLiked(false);
            post.setIsFavorited(false);
        }
        
        List<Topic> topics = topicService.getTopicsByPost(post.getId());
        post.setTopics(topics);
    }

    public void likePost(Long userId, Long postId) {
        PostLike exist = postLikeMapper.selectOne(new LambdaQueryWrapper<PostLike>()
                .eq(PostLike::getPostId, postId)
                .eq(PostLike::getUserId, userId));
        
        if (exist != null) {
            return;
        }
        
        PostLike postLike = new PostLike();
        postLike.setPostId(postId);
        postLike.setUserId(userId);
        postLikeMapper.insert(postLike);
        
        this.update(new LambdaUpdateWrapper<Post>()
                .setSql("like_count = like_count + 1")
                .eq(Post::getId, postId));
    }

    public void unlikePost(Long userId, Long postId) {
        postLikeMapper.delete(new LambdaQueryWrapper<PostLike>()
                .eq(PostLike::getPostId, postId)
                .eq(PostLike::getUserId, userId));
        
        this.update(new LambdaUpdateWrapper<Post>()
                .setSql("like_count = GREATEST(like_count - 1, 0)")
                .eq(Post::getId, postId));
    }

    public void favoritePost(Long userId, Long postId) {
        Favorite exist = favoriteMapper.selectOne(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getPostId, postId)
                .eq(Favorite::getUserId, userId));
        
        if (exist != null) {
            return;
        }
        
        Favorite favorite = new Favorite();
        favorite.setPostId(postId);
        favorite.setUserId(userId);
        favoriteMapper.insert(favorite);
        
        this.update(new LambdaUpdateWrapper<Post>()
                .setSql("favorite_count = favorite_count + 1")
                .eq(Post::getId, postId));
    }

    public void unfavoritePost(Long userId, Long postId) {
        favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getPostId, postId)
                .eq(Favorite::getUserId, userId));
        
        this.update(new LambdaUpdateWrapper<Post>()
                .setSql("favorite_count = GREATEST(favorite_count - 1, 0)")
                .eq(Post::getId, postId));
    }

    public Page<Post> getFavoritePosts(Long userId, Integer page, Integer size) {
        Page<Post> postPage = new Page<>(page, size);
        
        List<Favorite> favorites = favoriteMapper.selectList(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .orderByDesc(Favorite::getCreatedAt));
        
        if (favorites.isEmpty()) {
            postPage.setRecords(new ArrayList<>());
            return postPage;
        }
        
        List<Long> postIds = favorites.stream()
                .map(Favorite::getPostId)
                .collect(Collectors.toList());
        
        List<Post> posts = this.listByIds(postIds);
        posts.sort((p1, p2) -> {
            int idx1 = postIds.indexOf(p1.getId());
            int idx2 = postIds.indexOf(p2.getId());
            return Integer.compare(idx1, idx2);
        });
        
        posts = enrichPosts(posts, userId);
        postPage.setRecords(posts);
        postPage.setTotal(posts.size());
        
        return postPage;
    }

    public double calculateHotScore(Post post) {
        if (post == null) return 0.0;
        
        long now = System.currentTimeMillis();
        long createTime = java.sql.Timestamp.valueOf(post.getCreatedAt()).getTime();
        double hours = (now - createTime) / (1000.0 * 60.0 * 60.0);
        
        long likes = post.getLikeCount() != null ? post.getLikeCount() : 0;
        long comments = post.getCommentCount() != null ? post.getCommentCount() : 0;
        long favorites = post.getFavoriteCount() != null ? post.getFavoriteCount() : 0;
        long views = post.getViewCount() != null ? post.getViewCount() : 0;
        
        double score = (likes * 10 + comments * 5 + favorites * 8 + views * 0.1) 
                / Math.pow(hours + 2, 1.5);
        
        return score;
    }
}
