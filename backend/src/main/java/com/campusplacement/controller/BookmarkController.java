package com.campusplacement.controller;

import com.campusplacement.service.BookmarkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/bookmarks")
public class BookmarkController {
    
    @Autowired
    private BookmarkService bookmarkService;
    
    @PostMapping("/{questionId}")
    public ResponseEntity<Map<String, Object>> toggleBookmark(
            @PathVariable Long questionId,
            @RequestParam Long userId) {
        
        boolean isBookmarked = bookmarkService.isBookmarked(userId, questionId);
        Map<String, Object> response = new HashMap<>();
        
        if (isBookmarked) {
            bookmarkService.removeBookmark(userId, questionId);
            response.put("bookmarked", false);
            response.put("message", "Bookmark removed");
        } else {
            bookmarkService.addBookmark(userId, questionId);
            response.put("bookmarked", true);
            response.put("message", "Bookmark added");
        }
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getBookmarks(@RequestParam Long userId) {
        var bookmarks = bookmarkService.getBookmarksByUser(userId);
        Map<String, Object> response = new HashMap<>();
        response.put("bookmarks", bookmarks.stream().map(b -> b.getQuestionId()).toList());
        return ResponseEntity.ok(response);
    }
}