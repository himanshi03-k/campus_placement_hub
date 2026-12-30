# Frontend Integration Guide - Firebase Removal

## 🔄 What Changed

This document details all changes made to migrate from Firebase to Java backend authentication.

## 📝 Summary of Changes

| Aspect | Before (Firebase) | After (Backend API) |
|--------|-------------------|-------------------|
| **Auth Library** | Firebase Auth | HTTP API calls |
| **Server** | Firebase Hosting | Java Spring Boot |
| **Database** | Firestore | MySQL |
| **Password Storage** | Firebase managed | BCrypt hashing |
| **Email Verification** | Firebase Email | OTP via SMTP |
| **Session Management** | Firebase tokens | Email-based |

---

## 🗂️ Files Changed

### Removed/Cleared
- `src/firebase.js` - Cleared (kept as placeholder)

### Added
- `src/services/authService.js` - New API integration service

### Modified
- `src/App.jsx` - Updated auth logic to use HTTP API
- `package.json` - Removed firebase dependency

---

## 📦 Dependencies Changed

### Removed Dependencies
```json
"firebase": "^12.11.0"
```

### New Dependencies
None! All API calls use native browser `fetch()` API.

### Installation
```bash
# Install dependencies (firebase is now removed)
npm install
```

---

## 🔌 API Integration Service

### File: `src/services/authService.js`

This new service handles all HTTP requests to the backend.

**Key Methods:**

```javascript
// Signup with email, name, password
authService.signup(name, email, password)

// Verify OTP sent to email
authService.verifyOtp(email, otp)

// Resend OTP to email
authService.resendOtp(email)

// Login with email and password
authService.login(email, password)

// Validate user session
authService.validateToken(email)
```

---

## 🔐 Authentication Flow Changes

### Before (Firebase)

```javascript
// Old Firebase way
import { signInWithEmailAndPassword, createUserWithEmailAndPassword } from "firebase/auth";
import { auth } from "./firebase";

// Sign up
const userCredential = await createUserWithEmailAndPassword(auth, email, password);

// Login
const userCredential = await signInWithEmailAndPassword(auth, email, password);

// Listen to auth state
onAuthStateChanged(auth, (user) => {
  if (user) {
    // User logged in
  } else {
    // User logged out
  }
});
```

### After (Backend API)

```javascript
// New backend way
import { authService } from "./services/authService";

// Sign up
const response = await authService.signup(name, email, password);
// Returns: { userId, name, email, isVerified: false }

// Verify OTP
const verifyResponse = await authService.verifyOtp(email, otp);
// Returns: { userId, name, email, isVerified: true }

// Login
const response = await authService.login(email, password);
// Returns: { userId, name, email, isVerified: true }

// Session validation
const response = await authService.validateToken(email);
// Returns: { userId, name, email, isVerified: true }
```

---

## 🔄 Step-by-Step Migration

### Step 1: Import Changes

**Before:**
```javascript
import { auth } from "./firebase";
import { 
  onAuthStateChanged, 
  signInWithEmailAndPassword, 
  createUserWithEmailAndPassword 
} from "firebase/auth";
```

**After:**
```javascript
import { authService } from "./services/authService";
```

### Step 2: Signup Logic Changes

**Before:**
```javascript
const handleSignup = async (email, password) => {
  try {
    const userCredential = await createUserWithEmailAndPassword(
      auth,
      email,
      password
    );
    
    // User automatically logged in
    setUser({
      email: userCredential.user.email,
      uid: userCredential.user.uid
    });
    
  } catch (error) {
    setError(error.message);
  }
};
```

**After:**
```javascript
const handleSignup = async (name, email, password) => {
  try {
    // Call backend signup
    const response = await authService.signup(name, email, password);
    
    // Store email for OTP verification
    setTempEmail(email);
    
    // Show OTP verification modal
    setShowOtpModal(true);
    
    // User is NOT logged in yet - needs to verify OTP
    
  } catch (error) {
    setError(error.message);
  }
};
```

### Step 3: Email Verification Changes

**Before:**
```javascript
// Firebase had email verification but it was optional
const verifyEmail = async () => {
  await user.sendEmailVerification();
};
```

**After:**
```javascript
// OTP verification is required for email verification
const handleOtpSubmit = async (otp) => {
  try {
    const response = await authService.verifyOtp(tempEmail, otp);
    
    // Now user is verified
    setUser(response);
    setShowOtpModal(false);
    
  } catch (error) {
    setError(error.message);
  }
};

// Resend OTP if needed
const handleResendOtp = async () => {
  try {
    await authService.resendOtp(tempEmail);
    setMessage("New OTP sent to your email");
  } catch (error) {
    setError(error.message);
  }
};
```

### Step 4: Login Logic Changes

**Before:**
```javascript
const handleLogin = async (email, password) => {
  try {
    const userCredential = await signInWithEmailAndPassword(
      auth,
      email,
      password
    );
    
    // User logged in
    setUser({
      email: userCredential.user.email,
      uid: userCredential.user.uid
    });
    
  } catch (error) {
    setError(error.message);
  }
};
```

**After:**
```javascript
const handleLogin = async (email, password) => {
  try {
    // Call backend login
    const response = await authService.login(email, password);
    
    // Response includes all user data
    setUser({
      userId: response.userId,
      email: response.email,
      name: response.name,
      isVerified: response.isVerified
    });
    
    // Store in localStorage for persistence
    localStorage.setItem("user", JSON.stringify(response));
    
  } catch (error) {
    // Could be: Invalid credentials or email not verified
    setError(error.message);
  }
};
```

### Step 5: Session Management Changes

**Before (Firebase):**
```javascript
useEffect(() => {
  // Firebase listener
  const unsubscribe = onAuthStateChanged(auth, (user) => {
    if (user) {
      setUser({
        email: user.email,
        uid: user.uid
      });
      setIsLoggedIn(true);
    } else {
      setUser(null);
      setIsLoggedIn(false);
    }
  });
  
  return unsubscribe; // Cleanup
}, []);
```

**After (Backend API):**
```javascript
useEffect(() => {
  // Check localStorage for stored user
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
        // Session invalid - user logged out elsewhere
        localStorage.removeItem("user");
        setIsLoggedIn(false);
      });
  }
}, []);
```

### Step 6: Logout Changes

**Before (Firebase):**
```javascript
const handleLogout = async () => {
  try {
    await signOut(auth);
    setUser(null);
    setIsLoggedIn(false);
  } catch (error) {
    setError(error.message);
  }
};
```

**After (Backend API):**
```javascript
const handleLogout = () => {
  // No backend call needed
  localStorage.removeItem("user");
  setUser(null);
  setIsLoggedIn(false);
};
```

---

## 🎨 UI/UX Changes Required

### New OTP Verification Modal

After signup, user sees:
```
Please verify your email

We've sent a 6-digit OTP to john@example.com
Enter the OTP below:

[Input field for OTP]
[Verify Button] [Resend OTP]
```

This modal **does not exist in original Firebase version** - it's required for the new flow.

### Error Handling Differences

**Firebase Errors:**
- "Firebase: Error (auth/user-not-found)"
- "Firebase: Error (auth/wrong-password)"

**Backend API Errors:**
- "User not found"
- "Invalid password"
- "Please verify your email before logging in"
- "Email already registered"

### User Object Structure Changes

**Firebase:**
```javascript
{
  uid: "abc123",
  email: "user@example.com",
  emailVerified: true
}
```

**Backend:**
```javascript
{
  userId: 1,
  name: "John Doe",
  email: "user@example.com",
  isVerified: true
}
```

---

## ✅ Migration Checklist

- [x] Removed firebase imports from App.jsx
- [x] Removed firebase.js file (cleared)
- [x] Removed firebase from package.json
- [x] Created src/services/authService.js
- [x] Updated signup logic to call backend API
- [x] Added OTP verification flow
- [x] Updated login logic to use backend API
- [x] Changed session management to use localStorage
- [x] Updated logout functionality
- [x] All error messages updated
- [x] CORS configuration added to backend
- [x] No Firebase dependencies remain

---

## 🧪 Testing Checklist

### Signup Flow
- [ ] User can navigate to signup
- [ ] User enters name, email, password
- [ ] Signup button submits to backend
- [ ] User receives OTP in email (check spam folder)
- [ ] OTP modal appears
- [ ] User enters OTP from email
- [ ] OTP verification succeeds
- [ ] User can now login

### Login Flow
- [ ] User enters email and password
- [ ] Login button submits to backend
- [ ] User is logged in successfully
- [ ] User data is stored in localStorage
- [ ] User is redirected to dashboard

### Session Persistence
- [ ] Close and reopen browser
- [ ] User is still logged in
- [ ] Backend validates session
- [ ] Page loads user data

### Error Scenarios
- [ ] Signup with existing email shows error
- [ ] Login with wrong password shows error
- [ ] Login with unverified email shows error
- [ ] Expired OTP shows error
- [ ] Invalid OTP shows error

---

## 🔗 Comparison Table

| Feature | Firebase | Backend API |
|---------|----------|------------|
| **Instant Login** | Yes | No (OTP required) |
| **Password Reset** | Built-in | Not implemented |
| **Phone Auth** | Yes | No |
| **OAuth (Google/GitHub)** | Yes | No |
| **User Management** | Firebase Console | MySQL |
| **Email Verification** | Optional | Required (OTP) |
| **Cost** | Free tier | Free (self-hosted) |
| **Scalability** | Auto-scaling | Manual scaling |

---

## 📊 State Management Changes

### Old Firebase State
```javascript
const [user, setUser] = useState(null);
const [isLoggedIn, setIsLoggedIn] = useState(false);
const [loading, setLoading] = useState(true);
```

### New Backend State
```javascript
const [user, setUser] = useState(null);
const [isLoggedIn, setIsLoggedIn] = useState(false);
const [loading, setLoading] = useState(true);
const [showOtpModal, setShowOtpModal] = useState(false);
const [tempEmail, setTempEmail] = useState("");
const [otp, setOtp] = useState("");
```

---

## 🚀 Performance Notes

- **Firebase:** Instant user object from server
- **Backend API:** Additional OTP verification step (better security)
- **Session Check:** Backend validates on app load (network request)
- **localStorage:** Reduces server load for session checks

---

## 📚 References

- [API Documentation](API_DOCUMENTATION.md)
- [Backend Setup](BACKEND_SETUP.md)
- [Complete Setup Guide](README_COMPLETE_SETUP.md)

---

**Frontend Migration Complete!** ✅

All Firebase references have been removed and replaced with secure backend API integration.
