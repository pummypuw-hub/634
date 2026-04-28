package com.social.service;

import java.util.List;
import java.util.Set;

public interface SensitiveWordService {
    
    void loadSensitiveWords();
    
    boolean containsSensitiveWord(String text);
    
    String filterSensitiveWord(String text, String replaceChar);
    
    Set<String> findSensitiveWords(String text);
    
    void addSensitiveWord(String word, Integer category);
    
    void removeSensitiveWord(String word);
    
    List<String> getAllSensitiveWords();
    
    AuditResult auditContent(String content, Long userId, Integer contentType, Long contentId);
    
    record AuditResult(
        boolean passed,
        String filteredContent,
        Set<String> foundWords,
        String reason
    ) {}
}
