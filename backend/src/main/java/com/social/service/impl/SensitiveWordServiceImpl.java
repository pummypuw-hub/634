package com.social.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.social.entity.AuditLog;
import com.social.entity.SensitiveWord;
import com.social.mapper.AuditLogMapper;
import com.social.mapper.SensitiveWordMapper;
import com.social.service.SensitiveWordService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class SensitiveWordServiceImpl implements SensitiveWordService {

    private final SensitiveWordMapper sensitiveWordMapper;
    private final AuditLogMapper auditLogMapper;
    
    private Map<Character, Object> sensitiveWordTree;
    private final Set<String> sensitiveWordSet = ConcurrentHashMap.newKeySet();
    
    private static final String DEFAULT_REPLACE = "*";
    private static final int MIN_MATCH_TYPE = 1;
    private static final int MAX_MATCH_TYPE = 2;

    @PostConstruct
    public void init() {
        loadSensitiveWords();
        log.info("敏感词库初始化完成，共加载 {} 个敏感词", sensitiveWordSet.size());
    }

    @Override
    public void loadSensitiveWords() {
        List<SensitiveWord> words = sensitiveWordMapper.selectList(
                new LambdaQueryWrapper<SensitiveWord>()
                        .eq(SensitiveWord::getStatus, 1)
        );
        
        sensitiveWordSet.clear();
        for (SensitiveWord word : words) {
            if (StringUtils.hasText(word.getWord())) {
                sensitiveWordSet.add(word.getWord().trim());
            }
        }
        
        buildSensitiveWordTree();
    }

    private void buildSensitiveWordTree() {
        sensitiveWordTree = new HashMap<>();
        
        for (String word : sensitiveWordSet) {
            if (word == null || word.isEmpty()) {
                continue;
            }
            
            Map<Character, Object> currentMap = sensitiveWordTree;
            
            for (int i = 0; i < word.length(); i++) {
                char c = word.charAt(i);
                
                @SuppressWarnings("unchecked")
                Map<Character, Object> nextMap = (Map<Character, Object>) currentMap.get(c);
                
                if (nextMap == null) {
                    nextMap = new HashMap<>();
                    currentMap.put(c, nextMap);
                }
                
                currentMap = nextMap;
                
                if (i == word.length() - 1) {
                    currentMap.put('\0', true);
                }
            }
        }
    }

    @Override
    public boolean containsSensitiveWord(String text) {
        if (!StringUtils.hasText(text)) {
            return false;
        }
        
        for (int i = 0; i < text.length(); i++) {
            if (checkSensitiveWord(text, i, MIN_MATCH_TYPE) > 0) {
                return true;
            }
        }
        
        return false;
    }

    @Override
    public String filterSensitiveWord(String text, String replaceChar) {
        if (!StringUtils.hasText(text)) {
            return text;
        }
        
        String replace = StringUtils.hasText(replaceChar) ? replaceChar : DEFAULT_REPLACE;
        StringBuilder result = new StringBuilder(text);
        
        int position = 0;
        while (position < text.length()) {
            int length = checkSensitiveWord(text, position, MAX_MATCH_TYPE);
            
            if (length > 0) {
                String replacement = replace.repeat(length);
                result.replace(position, position + length, replacement);
                position += length;
            } else {
                position++;
            }
        }
        
        return result.toString();
    }

    @Override
    public Set<String> findSensitiveWords(String text) {
        Set<String> foundWords = new HashSet<>();
        
        if (!StringUtils.hasText(text)) {
            return foundWords;
        }
        
        int position = 0;
        while (position < text.length()) {
            int length = checkSensitiveWord(text, position, MAX_MATCH_TYPE);
            
            if (length > 0) {
                foundWords.add(text.substring(position, position + length));
                position += length;
            } else {
                position++;
            }
        }
        
        return foundWords;
    }

    private int checkSensitiveWord(String text, int beginIndex, int matchType) {
        boolean flag = false;
        int matchFlag = 0;
        Map<Character, Object> currentMap = sensitiveWordTree;
        
        for (int i = beginIndex; i < text.length(); i++) {
            char c = text.charAt(i);
            
            @SuppressWarnings("unchecked")
            Map<Character, Object> nextMap = (Map<Character, Object>) currentMap.get(c);
            
            if (nextMap == null) {
                break;
            }
            
            matchFlag++;
            currentMap = nextMap;
            
            if (currentMap.containsKey('\0')) {
                flag = true;
                if (matchType == MIN_MATCH_TYPE) {
                    break;
                }
            }
        }
        
        if (!flag) {
            matchFlag = 0;
        }
        
        return matchFlag;
    }

    @Override
    public void addSensitiveWord(String word, Integer category) {
        if (!StringUtils.hasText(word)) {
            return;
        }
        
        SensitiveWord exist = sensitiveWordMapper.selectOne(
                new LambdaQueryWrapper<SensitiveWord>()
                        .eq(SensitiveWord::getWord, word.trim())
        );
        
        if (exist != null) {
            return;
        }
        
        SensitiveWord sensitiveWord = new SensitiveWord();
        sensitiveWord.setWord(word.trim());
        sensitiveWord.setCategory(category != null ? category : 4);
        sensitiveWord.setStatus(1);
        
        sensitiveWordMapper.insert(sensitiveWord);
        
        loadSensitiveWords();
    }

    @Override
    public void removeSensitiveWord(String word) {
        if (!StringUtils.hasText(word)) {
            return;
        }
        
        sensitiveWordMapper.delete(
                new LambdaQueryWrapper<SensitiveWord>()
                        .eq(SensitiveWord::getWord, word.trim())
        );
        
        loadSensitiveWords();
    }

    @Override
    public List<String> getAllSensitiveWords() {
        return new ArrayList<>(sensitiveWordSet);
    }

    @Override
    public AuditResult auditContent(String content, Long userId, Integer contentType, Long contentId) {
        if (!StringUtils.hasText(content)) {
            return new AuditResult(true, content, new HashSet<>(), "内容为空");
        }
        
        Set<String> foundWords = findSensitiveWords(content);
        
        AuditLog auditLog = new AuditLog();
        auditLog.setContentType(contentType);
        auditLog.setContentId(contentId);
        auditLog.setUserId(userId);
        auditLog.setCreatedAt(LocalDateTime.now());
        
        if (foundWords.isEmpty()) {
            auditLog.setAuditStatus(1);
            auditLog.setAuditReason("审核通过");
            auditLogMapper.insert(auditLog);
            
            return new AuditResult(true, content, foundWords, "审核通过");
        } else {
            String filteredContent = filterSensitiveWord(content, DEFAULT_REPLACE);
            String reason = "包含敏感词: " + String.join(", ", foundWords);
            
            auditLog.setAuditStatus(2);
            auditLog.setAuditReason(reason);
            auditLogMapper.insert(auditLog);
            
            return new AuditResult(false, filteredContent, foundWords, reason);
        }
    }
}
