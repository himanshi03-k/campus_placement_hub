package com.campusplacement.repository;

import com.campusplacement.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    
    // Find all questions ordered by title
    List<Question> findAllByOrderByTitle();
    
    // Search questions by keyword in title, topic or company names
    @Query("SELECT DISTINCT q FROM Question q LEFT JOIN q.companies c WHERE " +
           "LOWER(q.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(q.topic) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(q.difficulty) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Question> searchByKeyword(@Param("keyword") String keyword);
    
    // Find questions by difficulty
    List<Question> findByDifficultyOrderByTitle(String difficulty);
    
    // Find questions by topic
    List<Question> findByTopicOrderByTitle(String topic);
    
    @Query("SELECT q FROM Question q ORDER BY q.title ASC")
    List<Question> findMostAsked();
    
    @Query("SELECT q FROM Question q ORDER BY q.difficulty ASC")
    List<Question> findEasyToHard();
    
    @Query("SELECT q FROM Question q ORDER BY q.difficulty DESC")
    List<Question> findHardToEasy();
}