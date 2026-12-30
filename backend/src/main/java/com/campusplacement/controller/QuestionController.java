package com.campusplacement.controller;

import com.campusplacement.dto.QuestionDto;
import com.campusplacement.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/questions")
@CrossOrigin(origins = "*")
public class QuestionController {
    
    @Autowired
    private QuestionService questionService;
    
    /**
     * Get all questions
     */
    @GetMapping
    public ResponseEntity<List<QuestionDto>> getQuestions() {
        List<QuestionDto> questions = questionService.getAllQuestions();
        return ResponseEntity.ok(questions);
    }
    
    /**
     * Search questions by keyword
     */
    @GetMapping("/search")
    public ResponseEntity<List<QuestionDto>> searchQuestions(
            @RequestParam(name = "keyword", required = false) String keyword) {
        List<QuestionDto> questions = questionService.searchQuestions(keyword);
        return ResponseEntity.ok(questions);
    }
    
    /**
     * Get questions by difficulty
     */
    @GetMapping("/difficulty/{difficulty}")
    public ResponseEntity<List<QuestionDto>> getByDifficulty(
            @PathVariable String difficulty) {
        List<QuestionDto> questions = questionService.getQuestionsByDifficulty(difficulty);
        return ResponseEntity.ok(questions);
    }
    
    /**
     * Get questions by topic
     */
    @GetMapping("/topic/{topic}")
    public ResponseEntity<List<QuestionDto>> getByTopic(
            @PathVariable String topic) {
        List<QuestionDto> questions = questionService.getQuestionsByTopic(topic);
        return ResponseEntity.ok(questions);
    }
    
    /**
     * Get questions by company
     */
    @GetMapping("/company/{company}")
    public ResponseEntity<List<QuestionDto>> getByCompany(
            @PathVariable String company) {
        List<QuestionDto> allQuestions = questionService.getAllQuestions();
        List<QuestionDto> filtered = allQuestions.stream()
                .filter(q -> q.getCompanies() != null && 
                        q.getCompanies().stream()
                            .anyMatch(c -> c.equalsIgnoreCase(company)))
                .collect(Collectors.toList());
        return ResponseEntity.ok(filtered);
    }
}