# Backend Setup & Installation Guide

## 📦 Project Structure

```
backend/
├── pom.xml                          # Maven configuration
├── .env.example                     # Environment variables template
├── database-setup.sql               # MySQL schema
├── src/main/
│   ├── java/com/campusplacement/
│   │   ├── CampusPlacementBackendApplication.java  # Main entry point
│   │   ├── config/                  # Configuration classes
│   │   ├── controller/              # REST API controllers
│   │   │   └── AuthController.java  # Authentication endpoints
│   │   ├── service/                 # Business logic
│   │   │   ├── AuthService.java     # User authentication
│   │   │   └── OtpService.java      # OTP generation/verification
│   │   ├── repository/              # Database access
│   │   │   ├── UserRepository.java
│   │   │   └── OtpRepository.java
│   │   ├── entity/                  # JPA entities
│   │   │   ├── User.java
│   │   │   └── OtpVerification.java
│   │   └── dto/                     # Data Transfer Objects
│   │       ├── SignupRequest.java
│   │       ├── LoginRequest.java
│   │       ├── VerifyOtpRequest.java
│   │       ├── ResendOtpRequest.java
│   │       ├── AuthResponse.java
│   │       └── ApiResponse.java
│   └── resources/
│       └── application.properties    # Spring configuration
└── target/                          # Compiled JAR (after build)
```

## 🔧 Step-by-Step Installation

### 1. Prerequisites Installation

#### Windows
```bash
# Install Java 11 (OpenJDK recommended)
# Download from: https://jdk.java.net/11/
# Add to PATH

# Install Maven
# Download from: https://maven.apache.org/download.cgi
# Add to PATH

# Install MySQL 8.0
# Download from: https://dev.mysql.com/downloads/mysql/
# During installation, note your root password

# Verify installations
java -version
mvn -version
mysql --version
```

#### macOS
```bash
# Using Homebrew
brew install openjdk@11
brew install maven
brew install mysql

# Start MySQL
brew services start mysql

# Verify installations
java -version
mvn -version
mysql --version
```

#### Linux (Ubuntu/Debian)
```bash
sudo apt-get update
sudo apt-get install openjdk-11-jdk
sudo apt-get install maven
sudo apt-get install mysql-server

# Start MySQL
sudo systemctl start mysql

# Verify installations
java -version
mvn -version
mysql --version
```

### 2. Clone and Build Backend

```bash
# Navigate to backend directory
cd /path/to/backend

# Build the project
mvn clean install

# Expected output: BUILD SUCCESS
```

### 3. Setup MySQL Database

```bash
# Connect to MySQL
mysql -u root -p
# Enter your root password

# Once in MySQL:
SOURCE /path/to/backend/database-setup.sql;

# Verify setup
USE campus_placement;
SHOW TABLES;
SELECT COUNT(*) FROM users;
SELECT COUNT(*) FROM otp_verifications;

# Exit MySQL
EXIT;
```

### 4. Configure Environment Variables

Create `/backend/.env` file:

```bash
cd /path/to/backend
cp .env.example .env
```

Edit `.env` with your configuration:

```properties
# ========== DATABASE ==========
JDBC_URL=jdbc:mysql://localhost:3306/campus_placement
DB_USER=root
DB_PASSWORD=your_mysql_root_password
DB_DRIVER=com.mysql.cj.jdbc.Driver

# ========== SMTP (Gmail) ==========
SMTP_HOST=smtp.gmail.com
SMTP_PORT=587
SMTP_FROM_EMAIL=your.email@gmail.com
SMTP_APP_PASSWORD=xxxx xxxx xxxx xxxx

# ========== OTP SETTINGS ==========
OTP_EXPIRY_MINUTES=10
OTP_LENGTH=6

# ========== SERVER ==========
SERVER_PORT=8080
FRONTEND_URL=http://localhost:5173

# ========== JPA/HIBERNATE ==========
JPA_HIBERNATE_DIALECT=org.hibernate.dialect.MySQL8Dialect
JPA_SHOW_SQL=false
JPA_HIBERNATE_DDL_AUTO=update
```

### 5. Gmail SMTP Setup (Required for OTP emails)

**Step 1: Enable 2-Factor Authentication**
1. Go to https://myaccount.google.com/security
2. Navigate to "2-Step Verification"
3. Follow the prompts to enable

**Step 2: Generate App Password**
1. Go to https://myaccount.google.com/apppasswords
2. Select "Mail" and "Windows Computer" (or your device)
3. Google will generate a 16-character password
4. Copy this password (with spaces) to `SMTP_APP_PASSWORD` in `.env`

**Example:**
```
SMTP_APP_PASSWORD=xxxx xxxx xxxx xxxx
```

### 6. Run the Backend

```bash
# From backend directory
mvn spring-boot:run

# Or run JAR directly (after building)
java -jar target/CampusPlacementBackend-1.0.0.jar

# Expected output:
# Tomcat started on port(s): 8080
# Started CampusPlacementBackendApplication in X.XXX seconds
```

Backend will be available at: `http://localhost:8080`

## ✅ Verification

### Test API Connectivity

```bash
# Test if backend is running
curl http://localhost:8080/api/auth/validate-token?email=test@example.com

# Expected: 400 (because user doesn't exist, but shows backend is running)
# If backend is down: Connection refused error
```

### Test Signup Endpoint

```bash
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test User",
    "email": "test@example.com",
    "password": "TestPassword123"
  }'

# Expected response:
# {
#   "success": true,
#   "message": "Signup successful. Check your email for OTP.",
#   "data": {
#     "userId": 1,
#     "name": "Test User",
#     "email": "test@example.com",
#     "isVerified": false
#   }
# }
```

### Check Database

```bash
# Connect to MySQL
mysql -u root -p

# In MySQL:
USE campus_placement;
SELECT * FROM users;
SELECT * FROM otp_verifications;
```

## 🐛 Troubleshooting

### Maven Build Failures

**Problem:** `[ERROR] Build Failure`

**Solutions:**
```bash
# Clear Maven cache
mvn clean

# Update dependencies
mvn dependency:resolve

# Run with debug
mvn clean install -X

# Check Java version
java -version  # Should be 11+
```

### Database Connection Errors

**Problem:** `Cannot get a connection, pool error Timeout waiting for idle object`

**Solutions:**
```bash
# Check MySQL is running
mysql -u root -p -e "SELECT 1"

# Check JDBC URL in .env
JDBC_URL=jdbc:mysql://localhost:3306/campus_placement

# Verify database exists
mysql -u root -p -e "SHOW DATABASES;"

# If not, create it manually
mysql -u root -p
CREATE DATABASE campus_placement CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
EXIT;

# Then run database-setup.sql again
mysql -u root -p campus_placement < /path/to/database-setup.sql
```

### SMTP Email Errors

**Problem:** `javax.mail.AuthenticationFailedException: 535 5.7.8 Username and password not accepted`

**Solutions:**
1. Verify Gmail account has 2FA enabled
2. Regenerate app password (old one may have expired)
3. Use correct format (spaces included): `xxxx xxxx xxxx xxxx`
4. Ensure `SMTP_FROM_EMAIL` is the same Gmail account generating the password

**Problem:** Email not sending but no error

**Solutions:**
1. Check Gmail's "Allow less secure apps" (if 2FA not enabled)
2. Check spam folder
3. Check backend logs for email sending errors
4. Verify SMTP_HOST and SMTP_PORT are correct

### Port 8080 Already in Use

```bash
# Find process using port 8080
lsof -i :8080

# Kill the process
kill -9 <PID>

# Or use different port in application.properties
server.port=8081
```

### OutOfMemory Errors

```bash
# Run with more memory
mvn -Xmx1024m -XX:MaxPermSize=256m spring-boot:run

# Or in JAVA_OPTS
export JAVA_OPTS="-Xmx1024m"
mvn spring-boot:run
```

## 📊 Monitoring

### Check Backend Health

```bash
# View logs in real-time
tail -f logs/application.log

# Check specific errors
grep ERROR logs/application.log
```

### Database Monitoring

```bash
# Connect to MySQL
mysql -u root -p

# Monitor tables
USE campus_placement;
SHOW TABLE STATUS;

# Check user count
SELECT COUNT(*) as user_count FROM users;

# Check pending OTPs
SELECT * FROM otp_verifications WHERE verified = FALSE;

# Check expired OTPs
SELECT * FROM otp_verifications WHERE expires_at < NOW();
```

## 🔒 Security Considerations

1. **Never commit `.env` file** - Add to `.gitignore`
2. **Use strong passwords** - Database and Gmail account
3. **Enable HTTPS** - In production, use SSL/TLS
4. **Rotate credentials** - Change database and SMTP passwords periodically
5. **Use environment variables** - Never hardcode secrets
6. **Validate input** - All endpoints validate user input
7. **Password hashing** - All passwords are BCrypt hashed

## 📈 Performance Tuning

### Database Optimization

```sql
-- Add indexes for better query performance
CREATE INDEX idx_email ON users(email);
CREATE INDEX idx_is_verified ON users(is_verified);
CREATE INDEX idx_otp_email ON otp_verifications(email);
CREATE INDEX idx_otp_verified ON otp_verifications(verified);
```

### Spring Boot Tuning

Add to `application.properties`:

```properties
# Connection pooling
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5

# JPA optimization
spring.jpa.properties.hibernate.jdbc.batch_size=20
spring.jpa.properties.hibernate.jdbc.fetch_size=50
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
```

## 📝 Logging

Backend logs are output to console. To enable file logging, add to `application.properties`:

```properties
logging.level.com.campusplacement=DEBUG
logging.file.name=logs/application.log
logging.pattern.file=%d{yyyy-MM-dd HH:mm:ss} - %msg%n
```

## 🚀 Deployment

### Build Production JAR

```bash
mvn clean package -DskipTests

# JAR location: target/CampusPlacementBackend-1.0.0.jar
```

### Run on Server

```bash
# Copy JAR and .env to server
scp target/CampusPlacementBackend-1.0.0.jar user@server:/opt/app/
scp .env user@server:/opt/app/

# SSH into server and run
ssh user@server
cd /opt/app
java -jar CampusPlacementBackend-1.0.0.jar
```

### Docker Deployment

```dockerfile
FROM openjdk:11-jre-slim

WORKDIR /app

COPY target/CampusPlacementBackend-1.0.0.jar app.jar
COPY .env .env

EXPOSE 8080

CMD ["java", "-jar", "app.jar"]
```

```bash
# Build and run Docker image
docker build -t campus-placement-backend .
docker run -p 8080:8080 --env-file .env campus-placement-backend
```

---

**Backend Setup Complete!** ✅

Next step: [Setup Frontend](README_COMPLETE_SETUP.md#step-1-clone-and-setup-frontend)
