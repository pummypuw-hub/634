package com.social.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.social.entity.Comment;
import com.social.dto.CommentCreateDTO;

import java.util.List;

public interface CommentService extends IService<Comment> {
    
    Comment createComment(Long userId, CommentCreateDTO commentDTO);
    
    void deleteComment(Long userId, Long commentId);
    
    List<Comment> getCommentsByPost(Long postId, Long currentUserId);
    
    List<Comment> getReplies(Long parentId, Long currentUserId);
    
    void likeComment(Long userId, Long commentId);
    
    void unlikeComment(Long userId, Long commentId);
    
    Boolean isLiked(Long userId, Long commentId);
}
