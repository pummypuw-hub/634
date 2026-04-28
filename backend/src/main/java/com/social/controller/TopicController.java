package com.social.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.social.entity.Topic;
import com.social.service.TopicService;
import com.social.utils.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/topics")
@RequiredArgsConstructor
public class TopicController {

    private final TopicService topicService;

    @GetMapping("/hot")
    public Result<Page<Topic>> getHotTopics(@RequestParam(defaultValue = "1") Integer page,
                                               @RequestParam(defaultValue = "20") Integer size) {
        Page<Topic> topics = topicService.getHotTopics(page, size);
        return Result.success(topics);
    }

    @GetMapping("/search")
    public Result<Page<Topic>> searchTopics(@RequestParam String keyword,
                                               @RequestParam(defaultValue = "1") Integer page,
                                               @RequestParam(defaultValue = "20") Integer size) {
        Page<Topic> topics = topicService.searchTopics(keyword, page, size);
        return Result.success(topics);
    }

    @GetMapping("/{id}")
    public Result<Topic> getTopicById(@PathVariable Long id,
                                        @RequestAttribute(value = "userId", required = false) Long currentUserId) {
        Topic topic = topicService.getTopicById(id, currentUserId);
        return Result.success(topic);
    }

    @PostMapping("/{id}/follow")
    public Result<Void> followTopic(@PathVariable Long id,
                                      @RequestAttribute("userId") Long userId) {
        topicService.followTopic(userId, id);
        return Result.success();
    }

    @DeleteMapping("/{id}/follow")
    public Result<Void> unfollowTopic(@PathVariable Long id,
                                         @RequestAttribute("userId") Long userId) {
        topicService.unfollowTopic(userId, id);
        return Result.success();
    }
}
