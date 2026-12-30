# Campus Placement Companion - API Documentation

## 📡 API Overview

**Base URL:** `http://localhost:8080`
**API Prefix:** `/api/auth`
**Content-Type:** `application/json`

## 🔐 Authentication Flow

```
1. User fills signup form (name, email, password)
   ↓
2. POST /api/auth/signup
   ↓
3. Backend validates input and creates user account
   ↓
4. Backend generates 6-digit OTP
   ↓
5. Backend sends OTP to user's email
   ↓
6. User receives email and enters OTP
   ↓
7. POST /api/auth/verify-otp
   ↓
8. Backend marks user as verified
   ↓
9. User can now login with email + password
   ↓
10. POST /api/auth/login
    ↓
11. Backend validates credentials and returns user data
```

## 📚 Endpoint Reference

### 1. Sign Up (Create Account)

**Endpoint:** `POST /api/auth/signup`

**Description:** Register a new user account and initiate email verification via OTP.

**Request Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "SecurePassword123"
}
```

**Request Validation:**
- `name`: Required, non-empty string
- `email`: Required, valid email format
- `password`: Required, minimum 6 characters

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "Signup successful. Check your email for OTP.",
  "data": {
    "userId": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "isVerified": false
  }
}
```

**Error Response (400 Bad Request):**
```json
{
  "success": false,
  "message": "Email already registered",
  "error": "User with this email already exists"
}
```

**Error Messages:**
| Error | Cause |
|-------|-------|
| "Name is required" | Name field is empty |
| "Email is required" | Email field is empty |
| "Password must be at least 6 characters" | Password too short |
| "Email already registered" | Email exists in database |
| "Invalid email format" | Email doesn't match pattern |

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "SecurePassword123"
  }'
```

**JavaScript Example:**
```javascript
import { authService } from "./services/authService";

try {
  const response = await authService.signup(
    "John Doe",
    "john@example.com",
    "SecurePassword123"
  );
  
  console.log("User created:", response);
  // response = {
  //   userId: 1,
  //   name: "John Doe",
  //   email: "john@example.com",
  //   isVerified: false
  // }
  
  // Show OTP verification modal
  setShowOtpModal(true);
  
} catch (error) {
  console.error("Signup failed:", error.message);
  setError(error.message);
}
```

---

### 2. Verify OTP

**Endpoint:** `POST /api/auth/verify-otp`

**Description:** Verify the OTP sent to user's email and mark the user as verified.

**Request Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "email": "john@example.com",
  "otp": "123456"
}
```

**Request Validation:**
- `email`: Required, must exist in database
- `otp`: Required, must be 6 digits and match OTP in database

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "Email verified successfully",
  "data": {
    "userId": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "isVerified": true
  }
}
```

**Error Response (400 Bad Request):**
```json
{
  "success": false,
  "message": "Invalid or expired OTP"
}
```

**Error Messages:**
| Error | Cause |
|-------|-------|
| "Email is required" | Email field is empty |
| "OTP is required" | OTP field is empty |
| "Invalid or expired OTP" | OTP doesn't match or has expired (10 min) |
| "User not found" | Email doesn't exist in database |

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "otp": "123456"
  }'
```

**JavaScript Example:**
```javascript
import { authService } from "./services/authService";

try {
  const response = await authService.verifyOtp(
    "john@example.com",
    "123456"
  );
  
  console.log("Email verified:", response);
  // response = {
  //   userId: 1,
  //   name: "John Doe",
  //   email: "john@example.com",
  //   isVerified: true
  // }
  
  // User can now login
  setShowOtpModal(false);
  setShowLoginForm(true);
  
} catch (error) {
  console.error("OTP verification failed:", error.message);
  setError(error.message);
}
```

---

### 3. Resend OTP

**Endpoint:** `POST /api/auth/resend-otp`

**Description:** Generate and send a new OTP to the user's email (if the previous one expired).

**Request Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "email": "john@example.com"
}
```

**Request Validation:**
- `email`: Required, must exist in database

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "OTP sent successfully to your email",
  "data": null
}
```

**Error Response (400 Bad Request):**
```json
{
  "success": false,
  "message": "User not found"
}
```

**Error Messages:**
| Error | Cause |
|-------|-------|
| "Email is required" | Email field is empty |
| "User not found" | Email doesn't exist in database |

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/auth/resend-otp \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com"
  }'
```

**JavaScript Example:**
```javascript
import { authService } from "./services/authService";

try {
  await authService.resendOtp("john@example.com");
  
  console.log("New OTP sent to email");
  setOtpMessage("New OTP sent! Check your email.");
  
} catch (error) {
  console.error("Resend OTP failed:", error.message);
  setError(error.message);
}
```

---

### 4. Login

**Endpoint:** `POST /api/auth/login`

**Description:** Authenticate user with email and password. Only verified users can login.

**Request Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "email": "john@example.com",
  "password": "SecurePassword123"
}
```

**Request Validation:**
- `email`: Required, must exist in database
- `password`: Required, must match hashed password

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "userId": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "isVerified": true
  }
}
```

**Error Response (400 Bad Request):**
```json
{
  "success": false,
  "message": "Invalid email or password"
}
```

**Error Messages:**
| Error | Cause |
|-------|-------|
| "Email is required" | Email field is empty |
| "Password is required" | Password field is empty |
| "User not found" | Email doesn't exist in database |
| "Invalid password" | Password doesn't match |
| "Please verify your email before logging in" | User email not verified |

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "SecurePassword123"
  }'
```

**JavaScript Example:**
```javascript
import { authService } from "./services/authService";

try {
  const response = await authService.login(
    "john@example.com",
    "SecurePassword123"
  );
  
  console.log("Login successful:", response);
  // response = {
  //   userId: 1,
  //   name: "John Doe",
  //   email: "john@example.com",
  //   isVerified: true
  // }
  
  // Store in state/localStorage and redirect to dashboard
  setUser(response);
  localStorage.setItem("user", JSON.stringify(response));
  navigate("/dashboard");
  
} catch (error) {
  console.error("Login failed:", error.message);
  setError(error.message);
}
```

---

### 5. Validate Token (Session Check)

**Endpoint:** `GET /api/auth/validate-token`

**Description:** Check if a user session is valid by verifying email and verification status.

**Request Headers:**
```
Content-Type: application/json
```

**Query Parameters:**
```
?email=john@example.com
```

**Request Validation:**
- `email`: Required query parameter, must exist in database

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "User is valid",
  "data": {
    "userId": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "isVerified": true
  }
}
```

**Error Response (400 Bad Request):**
```json
{
  "success": false,
  "message": "User not found"
}
```

**Error Messages:**
| Error | Cause |
|-------|-------|
| "Email parameter is required" | Email query param missing |
| "User not found" | Email doesn't exist in database |

**cURL Example:**
```bash
curl -X GET "http://localhost:8080/api/auth/validate-token?email=john@example.com" \
  -H "Content-Type: application/json"
```

**JavaScript Example:**
```javascript
import { authService } from "./services/authService";

// Check on app load to restore session
useEffect(() => {
  const storedUser = localStorage.getItem("user");
  
  if (storedUser) {
    const { email } = JSON.parse(storedUser);
    
    authService.validateToken(email)
      .then(response => {
        // User session is valid
        setUser(response);
        setIsLoggedIn(true);
      })
      .catch(error => {
        // User session is invalid
        localStorage.removeItem("user");
        setIsLoggedIn(false);
      });
  }
}, []);
```

---

## 🔄 Complete Authentication Workflow

### New User Signup Flow

```javascript
// Step 1: User submits signup form
const handleSignup = async (name, email, password) => {
  try {
    // Call signup endpoint
    const signupResponse = await authService.signup(name, email, password);
    
    // Store email for OTP verification
    setTempEmail(email);
    
    // Show OTP input modal
    setShowOtpModal(true);
    setMessage("OTP sent to your email");
    
  } catch (error) {
    setError(error.message);
  }
};

// Step 2: User enters OTP from email
const handleOtpSubmit = async (otp) => {
  try {
    // Call verify OTP endpoint
    const verifyResponse = await authService.verifyOtp(tempEmail, otp);
    
    // Show login form
    setShowOtpModal(false);
    setShowLoginForm(true);
    setMessage("Email verified! You can now login.");
    
  } catch (error) {
    setError(error.message);
    // Show resend OTP button
    setShowResendButton(true);
  }
};

// Step 3: User can now login
const handleLogin = async (email, password) => {
  try {
    const loginResponse = await authService.login(email, password);
    
    // Store user data
    setUser(loginResponse);
    localStorage.setItem("user", JSON.stringify(loginResponse));
    
    // Redirect to dashboard
    navigate("/dashboard");
    
  } catch (error) {
    setError(error.message);
  }
};
```

### Existing User Login Flow

```javascript
const handleLogin = async (email, password) => {
  try {
    const response = await authService.login(email, password);
    
    setUser(response);
    localStorage.setItem("user", JSON.stringify(response));
    navigate("/dashboard");
    
  } catch (error) {
    // Check error type
    if (error.message.includes("verify your email")) {
      // User exists but not verified - show resend OTP
      setShowResendOtpForm(true);
    } else {
      setError(error.message);
    }
  }
};
```

### Session Persistence

```javascript
// On app load
useEffect(() => {
  const storedUser = localStorage.getItem("user");
  
  if (storedUser) {
    const user = JSON.parse(storedUser);
    
    // Validate session with backend
    authService.validateToken(user.email)
      .then(() => {
        // Session valid
        setUser(user);
        setIsLoggedIn(true);
      })
      .catch(() => {
        // Session invalid
        localStorage.removeItem("user");
        setIsLoggedIn(false);
      });
  }
}, []);
```

---

## 📊 Response Format

All endpoints follow this standard response format:

```json
{
  "success": true|false,
  "message": "Descriptive message",
  "data": {
    "userId": 1,
    "name": "User Name",
    "email": "user@example.com",
    "isVerified": true
  },
  "error": null|"Error details"
}
```

---

## ⏱️ Timing

| Action | Duration |
|--------|----------|
| OTP expiry | 10 minutes (configurable) |
| OTP resend cooldown | None (can resend immediately) |
| Password reset | Not implemented yet |
| Session timeout | No built-in timeout (use frontend storage) |

---

## 🔒 Security Notes

1. **Passwords** are hashed with BCrypt (one-way encryption)
2. **OTP** is generated as 6-digit random number
3. **Email verification** required before login
4. **CORS** enabled only for frontend URL
5. **No tokens** - Uses stateless authentication (email-based)
6. **HTTPS recommended** in production

---

## 🧪 Testing

### Using Postman

1. Open Postman
2. Create new collection "Campus Placement"
3. Add requests for each endpoint
4. Set `base_url` variable: `http://localhost:8080`
5. Test each endpoint in order

### Using Thunder Client (VSCode)

Install "Thunder Client" extension and import:
- POST /api/auth/signup
- POST /api/auth/verify-otp
- POST /api/auth/resend-otp
- POST /api/auth/login
- GET /api/auth/validate-token

### Unit Testing Example

```javascript
describe("Auth API", () => {
  test("Signup should return user data", async () => {
    const response = await authService.signup(
      "Test User",
      "test@example.com",
      "password123"
    );
    
    expect(response).toHaveProperty("userId");
    expect(response.email).toBe("test@example.com");
    expect(response.isVerified).toBe(false);
  });
  
  test("Login should fail if email not verified", async () => {
    await expect(
      authService.login("unverified@example.com", "password123")
    ).rejects.toThrow("verify your email");
  });
});
```

---

## 📞 Troubleshooting API Calls

### CORS Error
```
Error: Access to XMLHttpRequest at 'http://localhost:8080/api/auth/...' 
from origin 'http://localhost:5173' has been blocked by CORS policy
```

**Solution:** Ensure backend CORS is configured for `http://localhost:5173`

### Connection Refused
```
Error: connect ECONNREFUSED 127.0.0.1:8080
```

**Solution:** Ensure backend is running on port 8080

### Timeout
```
Error: Request timeout
```

**Solution:** Increase request timeout, check backend logs

---

**API Documentation Complete!** ✅

For frontend integration, see [FRONTEND_INTEGRATION.md](FRONTEND_INTEGRATION.md)
