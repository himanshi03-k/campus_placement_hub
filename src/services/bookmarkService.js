// Bookmark Service for managing bookmarks with O(1) lookup
// Using hashing (object-based storage) instead of array for constant-time operations
export const bookmarkService = {
  // Using hashing for O(1) bookmark lookup - key is questionId, value is true
  getBookmarks: async () => {
    try {
      // Try to fetch from API first
      const response = await fetch("http://localhost:8080/api/bookmarks");
      if (response.ok) {
        return await response.json();
      }
    } catch (error) {
      console.error("Error fetching bookmarks from API:", error);
    }
    
    // Fallback to localStorage - returns hash-based object { questionId: true, ... }
    const data = localStorage.getItem("bookmarks");
    return data ? JSON.parse(data) : {};
  },

  // O(1) toggle operation using direct object access
  toggleBookmark: async (questionId) => {
    try {
      // Try API call first
      const response = await fetch(`http://localhost:8080/api/bookmarks/${questionId}`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json"
        }
      });
      
      if (response.ok) {
        return await response.json();
      }
    } catch (error) {
      console.error("Error toggling bookmark via API:", error);
    }
    
    // Fallback to localStorage with hashing for instant lookup
    const bookmarks = await bookmarkService.getBookmarks();
    
    // O(1) operation: check if exists, then add or remove
    if (bookmarks[questionId]) {
      delete bookmarks[questionId];
    } else {
      bookmarks[questionId] = true;
    }
    
    localStorage.setItem("bookmarks", JSON.stringify(bookmarks));
    return bookmarks;
  },

  // O(1) add operation using direct hash assignment
  addBookmark: async (questionId) => {
    try {
      const response = await fetch("http://localhost:8080/api/bookmarks", {
        method: "POST",
        headers: {
          "Content-Type": "application/json"
        },
        body: JSON.stringify({ questionId })
      });
      
      if (response.ok) {
        return await response.json();
      }
    } catch (error) {
      console.error("Error adding bookmark via API:", error);
    }
    
    // Fallback to localStorage - O(1) hash assignment
    const bookmarks = await bookmarkService.getBookmarks();
    bookmarks[questionId] = true;
    localStorage.setItem("bookmarks", JSON.stringify(bookmarks));
    return bookmarks;
  },

  // O(1) remove operation using direct hash deletion
  removeBookmark: async (questionId) => {
    try {
      const response = await fetch(`http://localhost:8080/api/bookmarks/${questionId}`, {
        method: "DELETE",
        headers: {
          "Content-Type": "application/json"
        }
      });
      
      if (response.ok) {
        return await response.json();
      }
    } catch (error) {
      console.error("Error removing bookmark via API:", error);
    }
    
    // Fallback to localStorage - O(1) hash deletion
    const bookmarks = await bookmarkService.getBookmarks();
    delete bookmarks[questionId];
    localStorage.setItem("bookmarks", JSON.stringify(bookmarks));
    return bookmarks;
  },

  // O(1) check operation using direct hash lookup
  isBookmarked: async (questionId) => {
    const bookmarks = await bookmarkService.getBookmarks();
    return !!bookmarks[questionId]; // Returns true if bookmarked, false otherwise
  }
};
