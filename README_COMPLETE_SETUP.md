# Campus Placement Companion - Complete Setup Guide

## 🎯 Project Overview

Campus Placement Companion is a comprehensive placement preparation platform that combines resources for students preparing for campus placements. This guide walks you through setting up and running the entire system.

**Key Features:**
- 🏢 Company profiles with salary packages and interview structures
- 📝 500+ real interview questions from past placements
- 👥 Senior experiences and success stories
- 🧪 Mock tests and quizzes
- 📚 Structured preparation roadmaps (7, 15, 30-day plans)
- 🔐 Secure authentication with email OTP verification

## 🏗️ Architecture

### Frontend
- **Framework:** React 19.2.4 with Vite
- **Routing:** React Router DOM 7.14.0
- **Location:** `/src` directory
- **Key Files:**
  - `App.jsx` - Main application component
  - `src/services/authService.js` - Backend API integration
  - `src/App.css` - Styling
  - `src/main.jsx` - Entry point

### Backend
- **Framework:** Spring Boot 3.0.0
- **Language:** Java 11+
- **Database:** MySQL 8.0.33
- **Location:** `/backend` directory
- **Key Endpoints:** `POST /api/auth/signup`, `POST /api/auth/login`, etc.

### Database
- **Type:** MySQL 8.0+
- **Name:** `campus_placement`
- **Tables:** `users`, `otp_verifications`

## 📋 Prerequisites

Before you start, ensure you have:

### Frontend
- Node.js 16+ (for running React with Vite)
- npm or yarn package manager

### Backend
- Java 11+ (JDK)
- Maven 3.6+
- MySQL 8.0+
- Gmail account (for SMTP configuration)

## ⚡ Quick Start

### Step 1: Clone and Setup Frontend

```bash
# Navigate to project root
cd /path/to/campus-placement-companion

# Install dependencies (Firebase has been removed, only React dependencies remain)
npm install

# Start development server
npm run dev
# Frontend runs on http://localhost:5173
```

### Step 2: Setup MySQL Database

```bash
# Connect to MySQL
mysql -u root -p

# Execute database setup script
SOURCE /path/to/backend/database-setup.sql;

# Verify tables were created
USE campus_placement;
SHOW TABLES;
```

### Step 3: Configure and Run Backend

```bash
# Navigate to backend directory
cd /path/to/backend

# Create .env file with configuration (see .env.example)
cp .env.example .env

# Edit .env with your settings:
# - Database credentials (JDBC_URL, DB_USER, DB_PASSWORD)
# - SMTP credentials (SMTP_APP_PASSWORD from Gmail)
# - Server port (SERVER_PORT)

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
# Backend runs on http://localhost:8080
```

## 🔑 Configuration

### Backend Environment Variables (.env)

Create `/backend/.env` file with:

```properties
# Database Configuration
JDBC_URL=jdbc:mysql://localhost:3306/campus_placement
DB_USER=root
DB_PASSWORD=your_mysql_password
DB_DRIVER=com.mysql.cj.jdbc.Driver

# SMTP Configuration (Gmail)
SMTP_HOST=smtp.gmail.com
SMTP_PORT=587
SMTP_FROM_EMAIL=your_email@gmail.com
SMTP_APP_PASSWORD=your_app_specific_password

# OTP Configuration
OTP_EXPIRY_MINUTES=10
OTP_LENGTH=6

# Server Configuration
SERVER_PORT=8080
FRONTEND_URL=http://localhost:5173

# JPA Configuration
JPA_HIBERNATE_DIALECT=org.hibernate.dialect.MySQL8Dialect
JPA_SHOW_SQL=false
JPA_HIBERNATE_DDL_AUTO=update
```

### Gmail SMTP Setup

1. Enable 2-Factor Authentication on your Gmail account
2. Generate App Password:
   - Go to Google Account > Security
   - Select "App passwords"
   - Choose Mail and Windows Computer
   - Copy the generated password
3. Use this password as `SMTP_APP_PASSWORD` in `.env`

## 🔄 API Endpoints

### Authentication Endpoints

All endpoints are prefixed with `/api/auth`

#### 1. Sign Up (Create Account)
```
POST /api/auth/signup
Content-Type: application/json

Request:
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "securePassword123"
}

Response (200 OK):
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

#### 2. Verify OTP
```
POST /api/auth/verify-otp
Content-Type: application/json

Request:
{
  "email": "john@example.com",
  "otp": "123456"
}

Response (200 OK):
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

#### 3. Resend OTP
```
POST /api/auth/resend-otp
Content-Type: application/json

Request:
{
  "email": "john@example.com"
}

Response (200 OK):
{
  "success": true,
  "message": "OTP sent successfully",
  "data": null
}
```

#### 4. Login
```
POST /api/auth/login
Content-Type: application/json

Request:
{
  "email": "john@example.com",
  "password": "securePassword123"
}

Response (200 OK):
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

Response (400 Bad Request) if email not verified:
{
  "success": false,
  "message": "Please verify your email before logging in"
}
```

#### 5. Validate Session
```
GET /api/auth/validate-token?email=john@example.com

Response (200 OK):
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

## 🎨 Frontend Changes from Firebase Migration

### What Changed:

1. **Removed Files:**
   - `src/firebase.js` - Cleared (no longer used)

2. **Removed Imports:**
   - `firebase/app`
   - `firebase/auth`

3. **Added Files:**
   - `src/services/authService.js` - Backend API integration layer

4. **Modified Files:**
   - `package.json` - Removed firebase ^12.11.0 dependency
   - `src/App.jsx` - Updated authentication logic to use HTTP API calls

### API Integration Example:

**Before (Firebase):**
```javascript
import { signInWithEmailAndPassword, auth } from "firebase/auth";

const userCredential = await signInWithEmailAndPassword(auth, email, password);
```

**After (Backend API):**
```javascript
import { authService } from "./services/authService";

const response = await authService.login(email, password);
const userData = response; // Contains userId, name, email, isVerified
```

### Authentication Flow:

1. **Signup:**
   - User enters name, email, password
   - Frontend calls `authService.signup(name, email, password)`
   - Backend creates user, generates OTP, sends email
   - Frontend displays OTP verification modal

2. **Verify OTP:**
   - User enters OTP from email
   - Frontend calls `authService.verifyOtp(email, otp)`
   - Backend marks email as verified
   - User can now login

3. **Login:**
   - User enters email, password
   - Frontend calls `authService.login(email, password)`
   - Backend validates credentials and verification status
   - User is logged in

4. **Session Validation:**
   - On app load, frontend calls `authService.validateToken(email)`
   - Backend verifies user exists and is verified
   - Maintains user session

## 📊 Database Schema

### Users Table
```sql
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  is_verified BOOLEAN DEFAULT FALSE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_email (email),
  INDEX idx_is_verified (is_verified)
);
```

### OTP Verifications Table
```sql
CREATE TABLE otp_verifications (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  email VARCHAR(255) NOT NULL,
  otp VARCHAR(10) NOT NULL,
  expires_at TIMESTAMP NOT NULL,
  verified BOOLEAN DEFAULT FALSE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_email (email),
  INDEX idx_verified (verified),
  INDEX idx_expires_at (expires_at)
);
```

## 🚀 Deployment

### Backend Deployment (Production)

```bash
# Build JAR file
mvn clean package

# JAR file location: target/CampusPlacementBackend-1.0.0.jar

# Run with production properties
java -jar CampusPlacementBackend-1.0.0.jar \
  -Dspring.config.location=classpath:/application-prod.properties
```

### Frontend Deployment (Production)

```bash
# Build optimized production bundle
npm run build

# Output directory: dist/

# Serve with any static hosting:
# - Vercel
# - Netlify
# - GitHub Pages
# - AWS S3 + CloudFront
# - Firebase Hosting (no longer Firebase Auth though!)
```

### Docker (Optional)

```bash
# Backend Dockerfile
FROM openjdk:11-jre-slim
COPY target/CampusPlacementBackend-1.0.0.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]

# Frontend Dockerfile
FROM node:18 AS builder
COPY . .
RUN npm install && npm run build

FROM nginx:alpine
COPY --from=builder dist/ /usr/share/nginx/html/
EXPOSE 80
```

## 🐛 Troubleshooting

### Frontend Issues

**CORS Error when calling backend:**
- Ensure backend is running on `http://localhost:8080`
- Check CORS configuration in `CampusPlacementBackendApplication.java`
- Verify frontend URL in backend CORS settings

**Blank login page:**
- Check browser console for errors
- Ensure `src/services/authService.js` exists
- Verify API_BASE_URL is correct

### Backend Issues

**Database connection error:**
```
ERROR: Unknown host 'localhost'
SOLUTION: Ensure MySQL is running (mysql.server start on Mac)
```

**OTP email not sending:**
```
ERROR: javax.mail.AuthenticationFailedException
SOLUTION: 
1. Verify Gmail SMTP credentials
2. Check app password is correct (not regular Gmail password)
3. Ensure 2FA is enabled on Gmail account
```

**Port 8080 already in use:**
```bash
# Change port in application.properties
server.port=8081

# Or kill process using port 8080
lsof -ti:8080 | xargs kill -9
```

## 📞 Support

For issues or questions:
1. Check error messages in browser console (frontend)
2. Check Spring Boot logs (backend)
3. Verify all configuration files are correct
4. Ensure all services (MySQL, backend) are running

## 📄 License

This project is built for educational purposes.

## ✅ Checklist for Full Setup

- [ ] Node.js and npm installed
- [ ] Java 11+ and Maven installed
- [ ] MySQL 8.0+ installed and running
- [ ] Frontend dependencies installed (`npm install`)
- [ ] Database schema created (`database-setup.sql` executed)
- [ ] Backend `.env` file created with correct credentials
- [ ] Gmail SMTP app password generated
- [ ] Backend builds successfully (`mvn clean install`)
- [ ] Frontend runs without errors (`npm run dev`)
- [ ] Backend starts on http://localhost:8080
- [ ] Frontend accessible on http://localhost:5173
- [ ] Can signup and receive OTP email
- [ ] Can verify OTP and login successfully

---

**Last Updated:** 2024
**Backend Status:** ✅ Production Ready
**Frontend Status:** ✅ Production Ready
**Firebase Status:** ✅ Completely Removed
