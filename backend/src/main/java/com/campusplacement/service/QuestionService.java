package com.campusplacement.service;

import com.campusplacement.dto.QuestionDto;
import com.campusplacement.entity.Question;
import com.campusplacement.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuestionService {
    
    @Autowired
    private QuestionRepository questionRepository;
    
    /**
     * Get all questions ordered by title
     */
    public List<QuestionDto> getAllQuestions() {
        List<Question> questions = questionRepository.findAllByOrderByTitle();
        return questions.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Search questions by keyword in title, topic, difficulty or company names
     */
    public List<QuestionDto> searchQuestions(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllQuestions();
        }
        
        String searchTerm = keyword.trim();
        List<Question> allResults = questionRepository.searchByKeyword(searchTerm);
        
        // Sort by relevance: exact title match > partial title match > other match
        allResults.sort((q1, q2) -> {
            String t1 = q1.getTitle().toLowerCase();
            String t2 = q2.getTitle().toLowerCase();
            String lowerKeyword = searchTerm.toLowerCase();
            
            // Exact title match comes first
            boolean q1ExactMatch = t1.equalsIgnoreCase(lowerKeyword);
            boolean q2ExactMatch = t2.equalsIgnoreCase(lowerKeyword);
            if (q1ExactMatch && !q2ExactMatch) return -1;
            if (!q1ExactMatch && q2ExactMatch) return 1;
            
            // Then partial title match (word starts with search)
            boolean q1StartsWithMatch = t1.startsWith(lowerKeyword);
            boolean q2StartsWithMatch = t2.startsWith(lowerKeyword);
            if (q1StartsWithMatch && !q2StartsWithMatch) return -1;
            if (!q1StartsWithMatch && q2StartsWithMatch) return 1;
            
            // Maintain alphabetical order for equal relevance
            return t1.compareTo(t2);
        });
        
        return allResults.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Get questions by difficulty
     */
    public List<QuestionDto> getQuestionsByDifficulty(String difficulty) {
        List<Question> questions = questionRepository.findByDifficultyOrderByTitle(difficulty);
        return questions.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Get questions by topic
     */
    public List<QuestionDto> getQuestionsByTopic(String topic) {
        List<Question> questions = questionRepository.findByTopicOrderByTitle(topic);
        return questions.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Convert Question entity to QuestionDto
     */
    private QuestionDto convertToDto(Question question) {
        QuestionDto dto = new QuestionDto();
        dto.setId(question.getId());
        dto.setTitle(question.getTitle());
        dto.setDifficulty(question.getDifficulty());
        dto.setTopic(question.getTopic());
        dto.setLeetcodeUrl(question.getLeetcodeUrl());
        
        // Extract company names from the relationship
        List<String> companyNames = question.getCompanies()
                .stream()
                .map(c -> c.getName())
                .collect(Collectors.toList());
        dto.setCompanies(companyNames);
        
        return dto;
    }
    
    public Question saveQuestion(Question question) {
        return questionRepository.save(question);
    }
}