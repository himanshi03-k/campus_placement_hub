// API Service for question operations
const API_BASE_URL = 'http://localhost:8080/api';

export const questionService = {
  /**
   * Get all questions from backend
   */
  getAllQuestions: async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/questions`, {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
        },
      });
      
      if (!response.ok) {
        throw new Error('Failed to fetch questions');
      }
      
      return await response.json();
    } catch (error) {
      console.error('Error fetching questions:', error);
      throw error;
    }
  },

  /**
   * Search questions by keyword
   */
  searchQuestions: async (keyword) => {
    try {
      const params = new URLSearchParams();
      if (keyword && keyword.trim()) {
        params.append('keyword', keyword);
      }
      
      const response = await fetch(`${API_BASE_URL}/questions/search?${params}`, {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
        },
      });
      
      if (!response.ok) {
        throw new Error('Failed to search questions');
      }
      
      return await response.json();
    } catch (error) {
      console.error('Error searching questions:', error);
      throw error;
    }
  },

  /**
   * Get questions by difficulty
   */
  getByDifficulty: async (difficulty) => {
    try {
      const response = await fetch(`${API_BASE_URL}/questions/difficulty/${difficulty}`, {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
        },
      });
      
      if (!response.ok) {
        throw new Error('Failed to fetch questions by difficulty');
      }
      
      return await response.json();
    } catch (error) {
      console.error('Error fetching questions by difficulty:', error);
      throw error;
    }
  },

  /**
   * Get questions by topic
   */
  getByTopic: async (topic) => {
    try {
      const response = await fetch(`${API_BASE_URL}/questions/topic/${topic}`, {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
        },
      });
      
      if (!response.ok) {
        throw new Error('Failed to fetch questions by topic');
      }
      
      return await response.json();
    } catch (error) {
      console.error('Error fetching questions by topic:', error);
      throw error;
    }
  },

  /**
   * Get questions by company
   */
  getByCompany: async (company) => {
    try {
      const response = await fetch(`${API_BASE_URL}/questions/company/${company}`, {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
        },
      });
      
      if (!response.ok) {
        throw new Error('Failed to fetch questions by company');
      }
      
      return await response.json();
    } catch (error) {
      console.error('Error fetching questions by company:', error);
      throw error;
    }
  },

  /**
   * Get questions with optional search and filters
   * Supports multiple simultaneous filters with client-side filtering
   */
  getQuestions: async (filterParams = {}) => {
    try {
      if (typeof filterParams === 'string') {
        // Legacy: if first param is string, treat as search
        return await questionService.searchQuestions(filterParams);
      }
      
      // Start with all questions from search or all
      let results = [];
      if (filterParams.search) {
        results = await questionService.searchQuestions(filterParams.search);
      } else {
        results = await questionService.getAllQuestions();
      }
      
      // Apply client-side filtering for multiple filters
      // Company filter - check if question.companies includes the selected company
      if (filterParams.company) {
        results = results.filter(q => {
          if (!q.companies) return false;
          // q.companies is an array of strings
          const companies = Array.isArray(q.companies) 
            ? q.companies 
            : typeof q.companies === 'string' 
              ? q.companies.split(',').map(c => c.trim())
              : [];
          return companies.some(c => c.toLowerCase() === filterParams.company.toLowerCase());
        });
      }
      
      // Topic filter
      if (filterParams.topic) {
        results = results.filter(q => 
          q.topic && q.topic.toLowerCase() === filterParams.topic.toLowerCase()
        );
      }
      
      // Difficulty/Level filter
      if (filterParams.difficulty) {
        results = results.filter(q => 
          q.difficulty && q.difficulty.toLowerCase() === filterParams.difficulty.toLowerCase()
        );
      }
      
      // Round filter if present
      if (filterParams.round) {
        results = results.filter(q => 
          q.round && q.round.toLowerCase() === filterParams.round.toLowerCase()
        );
      }
      
      return results;
    } catch (error) {
      console.error('Error fetching questions:', error);
      throw error;
    }
  },

  /**
   * Create a new question
   */
  createQuestion: async (question) => {
    try {
      const response = await fetch(`${API_BASE_URL}/questions`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(question),
      });
      
      if (!response.ok) {
        throw new Error('Failed to create question');
      }
      
      return await response.json();
    } catch (error) {
      console.error('Error creating question:', error);
      throw error;
    }
  },
};

export const bookmarkService = {
  /**
   * Toggle bookmark for a question
   */
  toggleBookmark: async (questionId, userId) => {
    try {
      const response = await fetch(`${API_BASE_URL}/bookmarks/${questionId}?userId=${userId}`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
      });
      
      if (!response.ok) {
        throw new Error('Failed to toggle bookmark');
      }
      
      return await response.json();
    } catch (error) {
      console.error('Error toggling bookmark:', error);
      throw error;
    }
  },

  /**
   * Get user's bookmarks
   */
  getBookmarks: async (userId) => {
    try {
      const response = await fetch(`${API_BASE_URL}/bookmarks?userId=${userId}`, {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
        },
      });
      
      if (!response.ok) {
        throw new Error('Failed to fetch bookmarks');
      }
      
      const data = await response.json();
      return data.bookmarks || [];
    } catch (error) {
      console.error('Error fetching bookmarks:', error);
      throw error;
    }
  },
};