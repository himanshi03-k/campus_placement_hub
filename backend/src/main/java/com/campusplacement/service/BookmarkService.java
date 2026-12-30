package com.campusplacement.service;

import com.campusplacement.entity.Bookmark;
import com.campusplacement.repository.BookmarkRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookmarkService {
    
    @Autowired
    private BookmarkRepository bookmarkRepository;
    
    public List<Bookmark> getBookmarksByUser(Long userId) {
        return bookmarkRepository.findByUserId(userId);
    }
    
    public boolean isBookmarked(Long userId, Long questionId) {
        return bookmarkRepository.findByUserIdAndQuestionId(userId, questionId).isPresent();
    }
    
    public void addBookmark(Long userId, Long questionId) {
        if (!isBookmarked(userId, questionId)) {
            Bookmark bookmark = new Bookmark();
            bookmark.setUserId(userId);
            bookmark.setQuestionId(questionId);
            bookmarkRepository.save(bookmark);
        }
    }
    
    public void removeBookmark(Long userId, Long questionId) {
        bookmarkRepository.deleteByUserIdAndQuestionId(userId, questionId);
    }
}