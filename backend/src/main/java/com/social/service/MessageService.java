package com.social.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.social.entity.Conversation;
import com.social.entity.Message;

import java.util.List;

public interface MessageService extends IService<Message> {
    
    Message sendMessage(Long fromUserId, Long toUserId, String content, Integer messageType, String mediaUrl);
    
    List<Conversation> getConversations(Long userId);
    
    Page<Message> getMessages(Long conversationId, Long userId, Integer page, Integer size);
    
    void markAsRead(Long conversationId, Long userId);
    
    Integer getUnreadCount(Long userId);
}
