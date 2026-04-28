package com.social.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.social.entity.Conversation;
import com.social.entity.Message;
import com.social.entity.User;
import com.social.mapper.ConversationMapper;
import com.social.mapper.MessageMapper;
import com.social.service.MessageService;
import com.social.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    private final ConversationMapper conversationMapper;
    private final UserService userService;

    @Override
    @Transactional
    public Message sendMessage(Long fromUserId, Long toUserId, String content, Integer messageType, String mediaUrl) {
        if (fromUserId.equals(toUserId)) {
            throw new RuntimeException("不能给自己发送消息");
        }
        
        Long conversationId = getOrCreateConversation(fromUserId, toUserId);
        
        Message message = new Message();
        message.setConversationId(conversationId);
        message.setFromUserId(fromUserId);
        message.setToUserId(toUserId);
        message.setContent(content);
        message.setMessageType(messageType != null ? messageType : 1);
        message.setMediaUrl(mediaUrl);
        message.setIsRead(0);
        
        this.save(message);
        
        updateConversationLastMessage(conversationId, fromUserId, toUserId, content);
        
        enrichMessage(message, fromUserId);
        return message;
    }

    @Override
    public List<Conversation> getConversations(Long userId) {
        List<Conversation> conversations = conversationMapper.selectList(new LambdaQueryWrapper<Conversation>()
                .eq(Conversation::getUser1Id, userId)
                .or()
                .eq(Conversation::getUser2Id, userId)
                .orderByDesc(Conversation::getLastMessageTime));
        
        List<Conversation> result = new ArrayList<>();
        for (Conversation conv : conversations) {
            enrichConversation(conv, userId);
            result.add(conv);
        }
        
        return result;
    }

    @Override
    public Page<Message> getMessages(Long conversationId, Long userId, Integer page, Integer size) {
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) {
            throw new RuntimeException("会话不存在");
        }
        
        if (!conversation.getUser1Id().equals(userId) && !conversation.getUser2Id().equals(userId)) {
            throw new RuntimeException("无权访问此会话");
        }
        
        Page<Message> messagePage = new Page<>(page, size);
        
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getConversationId, conversationId)
                .orderByDesc(Message::getCreatedAt);
        
        Page<Message> result = this.page(messagePage, wrapper);
        
        List<Message> messages = result.getRecords();
        for (Message message : messages) {
            enrichMessage(message, userId);
        }
        
        return result;
    }

    @Override
    @Transactional
    public void markAsRead(Long conversationId, Long userId) {
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) {
            return;
        }
        
        boolean isUser1 = conversation.getUser1Id().equals(userId);
        boolean isUser2 = conversation.getUser2Id().equals(userId);
        
        if (!isUser1 && !isUser2) {
            throw new RuntimeException("无权访问此会话");
        }
        
        this.update(new LambdaUpdateWrapper<Message>()
                .eq(Message::getConversationId, conversationId)
                .eq(Message::getToUserId, userId)
                .eq(Message::getIsRead, 0)
                .set(Message::getIsRead, 1)
                .set(Message::getReadTime, LocalDateTime.now()));
        
        if (isUser1) {
            conversationMapper.update(null, new LambdaUpdateWrapper<Conversation>()
                    .eq(Conversation::getId, conversationId)
                    .set(Conversation::getUnreadCountUser1, 0));
        } else {
            conversationMapper.update(null, new LambdaUpdateWrapper<Conversation>()
                    .eq(Conversation::getId, conversationId)
                    .set(Conversation::getUnreadCountUser2, 0));
        }
    }

    @Override
    public Integer getUnreadCount(Long userId) {
        List<Conversation> conversations = conversationMapper.selectList(new LambdaQueryWrapper<Conversation>()
                .eq(Conversation::getUser1Id, userId)
                .or()
                .eq(Conversation::getUser2Id, userId));
        
        int total = 0;
        for (Conversation conv : conversations) {
            if (conv.getUser1Id().equals(userId) && conv.getUnreadCountUser1() != null) {
                total += conv.getUnreadCountUser1();
            }
            if (conv.getUser2Id().equals(userId) && conv.getUnreadCountUser2() != null) {
                total += conv.getUnreadCountUser2();
            }
        }
        
        return total;
    }

    private Long getOrCreateConversation(Long user1Id, Long user2Id) {
        Long smallId = Math.min(user1Id, user2Id);
        Long bigId = Math.max(user1Id, user2Id);
        
        Conversation exist = conversationMapper.selectOne(new LambdaQueryWrapper<Conversation>()
                .eq(Conversation::getUser1Id, smallId)
                .eq(Conversation::getUser2Id, bigId));
        
        if (exist != null) {
            return exist.getId();
        }
        
        Conversation conversation = new Conversation();
        conversation.setUser1Id(smallId);
        conversation.setUser2Id(bigId);
        conversation.setUnreadCountUser1(0);
        conversation.setUnreadCountUser2(0);
        
        conversationMapper.insert(conversation);
        
        return conversation.getId();
    }

    @Transactional
    private void updateConversationLastMessage(Long conversationId, Long fromUserId, Long toUserId, String content) {
        LocalDateTime now = LocalDateTime.now();
        
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) {
            return;
        }
        
        boolean isUser1Sender = conversation.getUser1Id().equals(fromUserId);
        
        LambdaUpdateWrapper<Conversation> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Conversation::getId, conversationId)
                .set(Conversation::getLastMessage, content)
                .set(Conversation::getLastMessageTime, now);
        
        if (isUser1Sender) {
            wrapper.setSql("unread_count_user2 = unread_count_user2 + 1");
        } else {
            wrapper.setSql("unread_count_user1 = unread_count_user1 + 1");
        }
        
        conversationMapper.update(null, wrapper);
    }

    private void enrichConversation(Conversation conversation, Long currentUserId) {
        Long targetUserId;
        int unreadCount = 0;
        
        if (conversation.getUser1Id().equals(currentUserId)) {
            targetUserId = conversation.getUser2Id();
            unreadCount = conversation.getUnreadCountUser1() != null ? conversation.getUnreadCountUser1() : 0;
        } else {
            targetUserId = conversation.getUser1Id();
            unreadCount = conversation.getUnreadCountUser2() != null ? conversation.getUnreadCountUser2() : 0;
        }
        
        User targetUser = userService.getCurrentUser(targetUserId);
        if (targetUser != null) {
            targetUser.setPassword(null);
            conversation.setTargetUser(targetUser);
        }
        
        conversation.setUnreadCount(unreadCount);
    }

    private void enrichMessage(Message message, Long currentUserId) {
        User fromUser = userService.getCurrentUser(message.getFromUserId());
        if (fromUser != null) {
            fromUser.setPassword(null);
            message.setFromUser(fromUser);
        }
        
        User toUser = userService.getCurrentUser(message.getToUserId());
        if (toUser != null) {
            toUser.setPassword(null);
            message.setToUser(toUser);
        }
    }
}
