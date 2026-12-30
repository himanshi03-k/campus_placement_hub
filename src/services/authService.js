// API Service for authentication calls to Java backend
const API_BASE_URL = 'http://localhost:8080/api/auth';

export const authService = {
  /**
   * Sign up with email, name and password
   * Creates user account and generates OTP
   */
  signup: async (name, email, password) => {
    try {
      const response = await fetch(`${API_BASE_URL}/signup`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          name,
          email,
          password,
        }),
      });
      const data = await response.json();
      
      if (!response.ok) {
        throw new Error(data.message || 'Signup failed');
      }
      
      return data.data; // Returns AuthResponse with userId, name, email, isVerified
    } catch (error) {
      throw new Error(error.message || 'Signup failed');
    }
  },

  /**
   * Verify OTP after signup
   * Marks user email as verified
   */
  verifyOtp: async (email, otp) => {
    try {
      const response = await fetch(`${API_BASE_URL}/verify-otp`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          email,
          otp,
        }),
      });
      const data = await response.json();
      
      if (!response.ok) {
        throw new Error(data.message || 'OTP verification failed');
      }
      
      return data.data; // Returns AuthResponse with isVerified=true
    } catch (error) {
      throw new Error(error.message || 'OTP verification failed');
    }
  },

  /**
   * Resend OTP to email
   * Generates new OTP and sends via email
   */
  resendOtp: async (email) => {
    try {
      const response = await fetch(`${API_BASE_URL}/resend-otp`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          email,
        }),
      });
      const data = await response.json();
      
      if (!response.ok) {
        throw new Error(data.message || 'Resend OTP failed');
      }
      
      return data;
    } catch (error) {
      throw new Error(error.message || 'Resend OTP failed');
    }
  },

  /**
   * Login with email and password
   * Returns user data if credentials are correct and email is verified
   */
  login: async (email, password) => {
    try {
      const response = await fetch(`${API_BASE_URL}/login`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          email,
          password,
        }),
      });
      const data = await response.json();
      
      if (!response.ok) {
        throw new Error(data.message || 'Login failed');
      }
      
      return data.data; // Returns AuthResponse with userId, name, email, isVerified=true
    } catch (error) {
      throw new Error(error.message || 'Login failed');
    }
  },

  /**
   * Validate user session by email
   * Checks if user exists and is verified
   */
  validateToken: async (email) => {
    try {
      const response = await fetch(`${API_BASE_URL}/validate-token?email=${email}`, {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
        },
      });
      const data = await response.json();
      
      if (!response.ok) {
        throw new Error(data.message || 'Token validation failed');
      }
      
      return data.data; // Returns AuthResponse
    } catch (error) {
      throw new Error(error.message || 'Token validation failed');
    }
  },
};
