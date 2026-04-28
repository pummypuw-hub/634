package com.social.controller;

import com.social.dto.CommentCreateDTO;
import com.social.entity.Comment;
import com.social.service.CommentService;
import com.social.utils.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public Result<Comment> createComment(@RequestAttribute("userId") Long userId,
                                          @Valid @RequestBody CommentCreateDTO commentDTO) {
        Comment comment = commentService.createComment(userId, commentDTO);
        return Result.success(comment);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteComment(@PathVariable Long id,
                                        @RequestAttribute("userId") Long userId) {
        commentService.deleteComment(userId, id);
        return Result.success();
    }

    @GetMapping("/post/{postId}")
    public Result<List<Comment>> getCommentsByPost(@PathVariable Long postId,
                                                      @RequestAttribute(value = "userId", required = false) Long currentUserId) {
        List<Comment> comments = commentService.getCommentsByPost(postId, currentUserId);
        return Result.success(comments);
    }

    @PostMapping("/{id}/like")
    public Result<Void> likeComment(@PathVariable Long id,
                                      @RequestAttribute("userId") Long userId) {
        commentService.likeComment(userId, id);
        return Result.success();
    }

    @DeleteMapping("/{id}/like")
    public Result<Void> unlikeComment(@PathVariable Long id,
                                        @RequestAttribute("userId") Long userId) {
        commentService.unlikeComment(userId, id);
        return Result.success();
    }
}
