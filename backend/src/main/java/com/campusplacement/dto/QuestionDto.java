package com.campusplacement.dto;
import java.util.List;
public class QuestionDto {
    private Long id;
    private String title;
    private String difficulty;
    private String topic;
    private String leetcodeUrl;
    private List<String> companies;
    // Constructors
    public QuestionDto() {
    }
    public QuestionDto(Long id, String title, String difficulty, String topic, String leetcodeUrl, List<String> companies) {
        this.id = id;
        this.title = title;
        this.difficulty = difficulty;
        this.topic = topic;
        this.leetcodeUrl = leetcodeUrl;
        this.companies = companies;
    }
    // Getters and Setters
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getLeetcodeUrl() {
        return leetcodeUrl;
    }

    public void setLeetcodeUrl(String leetcodeUrl) {
        this.leetcodeUrl = leetcodeUrl;
    }

    public List<String> getCompanies() {
        return companies;
    }

    public void setCompanies(List<String> companies) {
        this.companies = companies;
    }
}
