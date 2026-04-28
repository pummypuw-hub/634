package com.social.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.social.dto.CommentCreateDTO;
import com.social.entity.Comment;
import com.social.entity.CommentLike;
import com.social.entity.Post;
import com.social.entity.User;
import com.social.mapper.CommentLikeMapper;
import com.social.mapper.CommentMapper;
import com.social.mapper.PostMapper;
import com.social.service.CommentService;
import com.social.service.SensitiveWordService;
import com.social.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private final UserService userService;
    private final PostMapper postMapper;
    private final CommentLikeMapper commentLikeMapper;
    private final SensitiveWordService sensitiveWordService;

    @Override
    @Transactional
    public Comment createComment(Long userId, CommentCreateDTO commentDTO) {
        Post post = postMapper.selectById(commentDTO.getPostId());
        if (post == null) {
            throw new RuntimeException("内容不存在");
        }
        
        SensitiveWordService.AuditResult auditResult = sensitiveWordService.auditContent(
                commentDTO.getContent(), userId, 2, null);
        
        if (!auditResult.passed()) {
            log.warn("评论审核不通过，用户: {}, 原因: {}", userId, auditResult.reason());
            throw new RuntimeException("评论包含违规信息: " + auditResult.reason());
        }
        
        Comment comment = new Comment();
        comment.setPostId(commentDTO.getPostId());
        comment.setUserId(userId);
        comment.setParentId(commentDTO.getParentId() != null ? commentDTO.getParentId() : 0L);
        comment.setReplyToUserId(commentDTO.getReplyToUserId());
        comment.setContent(commentDTO.getContent());
        comment.setLikeCount(0L);
        comment.setAuditStatus(1);
        comment.setStatus(1);
        
        this.save(comment);
        
        postMapper.update(null, new LambdaUpdateWrapper<Post>()
                .setSql("comment_count = comment_count + 1")
                .eq(Post::getId, commentDTO.getPostId()));
        
        enrichComment(comment, userId);
        return comment;
    }

    @Override
    @Transactional
    public void deleteComment(Long userId, Long commentId) {
        Comment comment = this.getById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        
        if (!comment.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此评论");
        }
        
        this.removeById(commentId);
        
        postMapper.update(null, new LambdaUpdateWrapper<Post>()
                .setSql("comment_count = GREATEST(comment_count - 1, 0)")
                .eq(Post::getId, comment.getPostId()));
    }

    @Override
    public List<Comment> getCommentsByPost(Long postId, Long currentUserId) {
        List<Comment> comments = this.list(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getPostId, postId)
                .eq(Comment::getParentId, 0)
                .eq(Comment::getStatus, 1)
                .eq(Comment::getAuditStatus, 1)
                .orderByDesc(Comment::getCreatedAt));
        
        comments = enrichComments(comments, currentUserId);
        
        Map<Long, List<Comment>> childrenMap = this.list(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getPostId, postId)
                .eq(Comment::getStatus, 1)
                .eq(Comment::getAuditStatus, 1)
                .orderByAsc(Comment::getCreatedAt))
                .stream()
                .filter(c -> c.getParentId() != null && c.getParentId() > 0)
                .collect(Collectors.groupingBy(Comment::getParentId));
        
        for (Comment comment : comments) {
            List<Comment> children = childrenMap.get(comment.getId());
            if (children != null) {
                comment.setChildren(enrichComments(children, currentUserId));
            } else {
                comment.setChildren(new ArrayList<>());
            }
        }
        
        return comments;
    }

    @Override
    public List<Comment> getReplies(Long parentId, Long currentUserId) {
        List<Comment> replies = this.list(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getParentId, parentId)
                .eq(Comment::getStatus, 1)
                .eq(Comment::getAuditStatus, 1)
                .orderByAsc(Comment::getCreatedAt));
        
        return enrichComments(replies, currentUserId);
    }

    @Override
    @Transactional
    public void likeComment(Long userId, Long commentId) {
        CommentLike exist = commentLikeMapper.selectOne(new LambdaQueryWrapper<CommentLike>()
                .eq(CommentLike::getCommentId, commentId)
                .eq(CommentLike::getUserId, userId));
        
        if (exist != null) {
            return;
        }
        
        CommentLike commentLike = new CommentLike();
        commentLike.setCommentId(commentId);
        commentLike.setUserId(userId);
        commentLikeMapper.insert(commentLike);
        
        this.update(new LambdaUpdateWrapper<Comment>()
                .setSql("like_count = like_count + 1")
                .eq(Comment::getId, commentId));
    }

    @Override
    @Transactional
    public void unlikeComment(Long userId, Long commentId) {
        commentLikeMapper.delete(new LambdaQueryWrapper<CommentLike>()
                .eq(CommentLike::getCommentId, commentId)
                .eq(CommentLike::getUserId, userId));
        
        this.update(new LambdaUpdateWrapper<Comment>()
                .setSql("like_count = GREATEST(like_count - 1, 0)")
                .eq(Comment::getId, commentId));
    }

    @Override
    public Boolean isLiked(Long userId, Long commentId) {
        if (userId == null) {
            return false;
        }
        CommentLike commentLike = commentLikeMapper.selectOne(new LambdaQueryWrapper<CommentLike>()
                .eq(CommentLike::getCommentId, commentId)
                .eq(CommentLike::getUserId, userId));
        return commentLike != null;
    }

    private List<Comment> enrichComments(List<Comment> comments, Long currentUserId) {
        for (Comment comment : comments) {
            enrichComment(comment, currentUserId);
        }
        return comments;
    }

    private void enrichComment(Comment comment, Long currentUserId) {
        User user = userService.getCurrentUser(comment.getUserId());
        if (user != null) {
            user.setPassword(null);
            comment.setUser(user);
        }
        
        if (comment.getReplyToUserId() != null) {
            User replyToUser = userService.getCurrentUser(comment.getReplyToUserId());
            if (replyToUser != null) {
                replyToUser.setPassword(null);
                comment.setReplyToUser(replyToUser);
            }
        }
        
        if (currentUserId != null) {
            comment.setIsLiked(isLiked(currentUserId, comment.getId()));
        } else {
            comment.setIsLiked(false);
        }
    }
}
