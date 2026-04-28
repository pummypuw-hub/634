package com.social.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.social.entity.Conversation;
import com.social.entity.Message;
import com.social.service.MessageService;
import com.social.utils.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @PostMapping
    public Result<Message> sendMessage(@RequestParam Long toUserId,
                                         @RequestParam String content,
                                         @RequestParam(required = false, defaultValue = "1") Integer messageType,
                                         @RequestParam(required = false) String mediaUrl,
                                         @RequestAttribute("userId") Long fromUserId) {
        Message message = messageService.sendMessage(fromUserId, toUserId, content, messageType, mediaUrl);
        return Result.success(message);
    }

    @GetMapping("/conversations")
    public Result<List<Conversation>> getConversations(@RequestAttribute("userId") Long userId) {
        List<Conversation> conversations = messageService.getConversations(userId);
        return Result.success(conversations);
    }

    @GetMapping("/conversation/{conversationId}")
    public Result<Page<Message>> getMessages(@PathVariable Long conversationId,
                                                @RequestAttribute("userId") Long userId,
                                                @RequestParam(defaultValue = "1") Integer page,
                                                @RequestParam(defaultValue = "20") Integer size) {
        messageService.markAsRead(conversationId, userId);
        Page<Message> messages = messageService.getMessages(conversationId, userId, page, size);
        return Result.success(messages);
    }

    @GetMapping("/unread-count")
    public Result<Integer> getUnreadCount(@RequestAttribute("userId") Long userId) {
        Integer count = messageService.getUnreadCount(userId);
        return Result.success(count);
    }
}
