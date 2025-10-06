# 📧 Email OTP Verification - Complete Implementation Guide

## 🎯 Overview

This guide covers the **complete Email OTP Verification system** for registration in the Smart Ride Sharing application. Users verify their email with a 6-digit OTP during registration, then use email + password for all future logins.

---

## 🚀 Quick Start

### Prerequisites

1. **Gmail Account** for sending emails
2. **App Password** generated from Google Account
3. **MySQL Database** running

### Setup Steps

#### 1. Configure Email Settings

Edit `src/main/resources/application.properties`:

```properties
# Replace with your Gmail credentials
spring.mail.username=your-email@gmail.com
spring.mail.password=your-16-digit-app-password
```

**How to get Gmail App Password:**
1. Go to https://myaccount.google.com/apppasswords
2. Enable 2-Step Verification first
3. Generate an App Password for "Mail"
4. Copy the 16-digit password (no spaces)

#### 2. Build and Run

```bash
mvn clean install
mvn spring-boot:run
```

The application will automatically create the `pending_registrations` table.

---

## 📋 Complete User Flow

### Registration Flow (ONE TIME ONLY)

```
┌─────────────────────────────────────────────────────┐
│  STEP 1: User fills registration form               │
│  → Name, Email, Phone, Password, User Type          │
└─────────────────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────────┐
│  STEP 2: Frontend sends registration request        │
│  POST /auth/otp/register/initiate                   │
└─────────────────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────────┐
│  STEP 3: Backend validates & generates OTP          │
│  → Checks if email already exists                   │
│  → Creates pending_registration record              │
│  → Sends OTP email (6-digit code)                   │
└─────────────────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────────┐
│  STEP 4: User receives email with OTP               │
│  → OTP valid for 10 minutes                         │
│  → User enters OTP in verification screen           │
└─────────────────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────────┐
│  STEP 5: Frontend sends OTP for verification        │
│  POST /auth/otp/register/verify                     │
└─────────────────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────────┐
│  STEP 6: Backend verifies OTP                       │
│  → Checks OTP validity (max 5 attempts)             │
│  → Creates actual user account                      │
│  → Deletes pending registration                     │
│  → Sends welcome email                              │
│  → Returns JWT token (auto-login)                   │
└─────────────────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────────┐
│  STEP 7: User redirected to dashboard               │
│  ✅ Registration Complete!                          │
└─────────────────────────────────────────────────────┘
```

### Future Login Flow (NO OTP)

```
┌─────────────────────────────────────────────────────┐
│  User enters Email + Password                       │
│  POST /auth/otp/login                               │
└─────────────────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────────┐
│  Backend verifies credentials                       │
│  → Checks email exists                              │
│  → Verifies password                                │
│  → Returns JWT token                                │
└─────────────────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────────┐
│  User logged in - Dashboard                         │
│  ✅ No OTP needed!                                  │
└─────────────────────────────────────────────────────┘
```

---

## 🔌 API Endpoints

### Base URL
```
http://localhost:8080
```

---

### 1️⃣ Initiate Registration (Send OTP)

**Endpoint:** `POST /auth/otp/register/initiate`

**Description:** Start registration process and send OTP to email

**Request Body:**
```json
{
  "email": "rahul@example.com",
  "fullName": "Rahul Kumar",
  "phone": "+919876543210",
  "password": "SecurePass123",
  "userType": "PASSENGER"
}
```

**For Driver Registration:**
```json
{
  "email": "driver@example.com",
  "fullName": "Amit Sharma",
  "phone": "+919876543210",
  "password": "SecurePass123",
  "userType": "DRIVER",
  "vehicleType": "SEDAN",
  "vehicleModel": "Honda City 2023"
}
```

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "OTP sent successfully to rahul@example.com",
  "email": "rahul@example.com",
  "expiresIn": "10 minutes"
}
```

**Error Responses:**
```json
// Email already exists
{
  "error": "User with this email already exists. Please login instead."
}

// Weak password
{
  "error": "Password must contain at least one uppercase letter"
}

// Invalid email
{
  "error": "Invalid email format"
}
```

**Validation Rules:**
- ✅ Email must be valid format
- ✅ Password minimum 8 characters
- ✅ Password must have: uppercase, lowercase, number
- ✅ Full name required
- ✅ For drivers: vehicleType and vehicleModel required

---

### 2️⃣ Verify OTP & Complete Registration

**Endpoint:** `POST /auth/otp/register/verify`

**Description:** Verify OTP and create user account

**Request Body:**
```json
{
  "email": "rahul@example.com",
  "otp": "485721"
}
```

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "Account created successfully! Welcome aboard!",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "name": "Rahul Kumar",
    "email": "rahul@example.com",
    "role": "PASSENGER",
    "phone": "+919876543210",
    "emailVerified": true,
    "emailVerifiedAt": "2024-10-05T14:35:00"
  }
}
```

**Error Responses:**
```json
// Wrong OTP
{
  "error": "Invalid OTP. 4 attempts remaining."
}

// OTP Expired
{
  "error": "OTP has expired. Please register again."
}

// Too many attempts
{
  "error": "Too many wrong attempts. Please register again."
}

// No pending registration
{
  "error": "No pending registration found for this email"
}
```

**OTP Rules:**
- ✅ 6-digit numeric code
- ✅ Valid for 10 minutes
- ✅ Maximum 5 attempts
- ✅ Hashed in database (secure)

---

### 3️⃣ Resend OTP

**Endpoint:** `POST /auth/otp/register/resend`

**Description:** Resend OTP if user didn't receive it

**Request Body:**
```json
{
  "email": "rahul@example.com"
}
```

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "OTP resent successfully to rahul@example.com",
  "email": "rahul@example.com",
  "expiresIn": "10 minutes"
}
```

**Features:**
- ✅ Generates new OTP
- ✅ Resets attempt counter
- ✅ Extends expiry by 10 minutes
- ✅ Can be called multiple times

---

### 4️⃣ Login (Email + Password)

**Endpoint:** `POST /auth/otp/login`

**Description:** Login with email and password (NO OTP required)

**Request Body:**
```json
{
  "email": "rahul@example.com",
  "password": "SecurePass123"
}
```

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "Login successful!",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "name": "Rahul Kumar",
    "email": "rahul@example.com",
    "role": "PASSENGER",
    "phone": "+919876543210",
    "emailVerified": true,
    "lastLogin": "2024-10-05T15:20:00"
  }
}
```

**Error Responses:**
```json
// Wrong credentials
{
  "error": "Invalid email or password"
}

// Email not verified
{
  "error": "Please verify your email first",
  "emailVerified": false
}

// Account suspended
{
  "error": "Account is suspended. Please contact support."
}
```

---

### 5️⃣ Get Current User

**Endpoint:** `GET /auth/otp/me`

**Description:** Get current logged-in user details

**Headers:**
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Success Response (200 OK):**
```json
{
  "id": 1,
  "name": "Rahul Kumar",
  "email": "rahul@example.com",
  "role": "PASSENGER",
  "phone": "+919876543210",
  "emailVerified": true,
  "isActive": true,
  "createdAt": "2024-10-05T14:35:00",
  "lastLogin": "2024-10-05T15:20:00"
}
```

**For Drivers:**
```json
{
  "id": 2,
  "name": "Amit Sharma",
  "email": "driver@example.com",
  "role": "DRIVER",
  "phone": "+919876543210",
  "emailVerified": true,
  "isActive": true,
  "vehicleType": "SEDAN",
  "vehicleModel": "Honda City 2023",
  "rating": 4.5,
  "createdAt": "2024-10-05T14:35:00",
  "lastLogin": "2024-10-05T15:20:00"
}
```

---

## 📊 Database Schema

### Table: `pending_registrations`

Stores temporary registration data until OTP is verified.

```sql
CREATE TABLE pending_registrations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) UNIQUE NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    password_hash VARCHAR(255) NOT NULL,
    user_type VARCHAR(20) NOT NULL,
    vehicle_type VARCHAR(50),
    vehicle_model VARCHAR(100),
    otp_hash VARCHAR(255) NOT NULL,
    otp_attempts INT DEFAULT 0,
    created_at DATETIME NOT NULL,
    expires_at DATETIME NOT NULL,
    is_verified BOOLEAN DEFAULT FALSE
);
```

### Table: `users` (Updated)

Stores verified user accounts.

```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(20),
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    verified BOOLEAN DEFAULT FALSE,
    email_verified_at DATETIME,
    is_active BOOLEAN DEFAULT TRUE,
    last_login DATETIME,
    created_at DATETIME,
    vehicle_type VARCHAR(50),
    vehicle_model VARCHAR(100),
    rating DOUBLE DEFAULT 0.0
);
```

---

## 🧪 Testing with Postman

### Test Scenario 1: Successful Registration

**Step 1: Initiate Registration**
```
POST http://localhost:8080/auth/otp/register/initiate
Content-Type: application/json

{
  "email": "test@example.com",
  "fullName": "Test User",
  "phone": "+919876543210",
  "password": "Test@123",
  "userType": "PASSENGER"
}
```

**Step 2: Check Email**
- Open your email inbox
- Find email from Smart Ride Share
- Copy the 6-digit OTP

**Step 3: Verify OTP**
```
POST http://localhost:8080/auth/otp/register/verify
Content-Type: application/json

{
  "email": "test@example.com",
  "otp": "485721"
}
```

**Step 4: Login (Future)**
```
POST http://localhost:8080/auth/otp/login
Content-Type: application/json

{
  "email": "test@example.com",
  "password": "Test@123"
}
```

---

### Test Scenario 2: Wrong OTP

```
POST http://localhost:8080/auth/otp/register/verify
Content-Type: application/json

{
  "email": "test@example.com",
  "otp": "000000"
}

Response:
{
  "error": "Invalid OTP. 4 attempts remaining."
}
```

---

### Test Scenario 3: Resend OTP

```
POST http://localhost:8080/auth/otp/register/resend
Content-Type: application/json

{
  "email": "test@example.com"
}

Response:
{
  "success": true,
  "message": "OTP resent successfully to test@example.com"
}
```

---

## 🎨 Email Templates

### OTP Verification Email

**Subject:** Verify your email - Smart Ride Share

**Content:**
- Beautiful gradient header
- Large, bold 6-digit OTP
- 10-minute expiry notice
- Security warning
- Professional footer

### Welcome Email

**Subject:** Welcome to Smart Ride Share! 🚗

**Content:**
- Welcome message
- Feature highlights
- Call-to-action
- Support contact

---

## 🔒 Security Features

### Password Security
- ✅ Minimum 8 characters
- ✅ Requires uppercase letter
- ✅ Requires lowercase letter
- ✅ Requires number
- ✅ Hashed with BCrypt

### OTP Security
- ✅ 6-digit cryptographically secure random
- ✅ Hashed in database (BCrypt)
- ✅ 10-minute expiry
- ✅ Maximum 5 attempts
- ✅ Auto-cleanup of expired OTPs

### Account Security
- ✅ Email verification required
- ✅ JWT token authentication
- ✅ Account active/inactive status
- ✅ Last login tracking
- ✅ Duplicate email prevention
- ✅ Duplicate phone prevention

---

## 🐛 Troubleshooting

### Issue 1: Email Not Sending

**Symptoms:**
- Registration succeeds but no email received
- Console shows email error

**Solutions:**
1. Check Gmail App Password is correct
2. Verify 2-Step Verification is enabled
3. Check spam/junk folder
4. Ensure internet connection
5. Check Gmail SMTP settings

**Console Check:**
```
✅ OTP email sent successfully to: user@example.com
```

---

### Issue 2: OTP Always Invalid

**Symptoms:**
- Correct OTP shows as invalid

**Solutions:**
1. Check OTP hasn't expired (10 minutes)
2. Ensure no extra spaces in OTP
3. Verify email matches exactly
4. Check database for pending_registration record

**Console Check:**
```
✅ OTP sent to: user@example.com (OTP: 485721)
```

---

### Issue 3: Database Table Not Created

**Symptoms:**
- Error: Table 'pending_registrations' doesn't exist

**Solutions:**
1. Check `spring.jpa.hibernate.ddl-auto=update` in properties
2. Restart application
3. Check MySQL connection
4. Manually create table if needed

---

### Issue 4: User Already Exists

**Symptoms:**
- Cannot register with same email

**Solution:**
This is expected behavior! Use login instead:
```
POST /auth/otp/login
```

---

## 📱 Frontend Integration Example

### React Registration Component

```javascript
// Step 1: Initiate Registration
const handleRegister = async (formData) => {
  const response = await fetch('http://localhost:8080/auth/otp/register/initiate', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(formData)
  });
  
  if (response.ok) {
    // Show OTP input screen
    setShowOtpScreen(true);
  }
};

// Step 2: Verify OTP
const handleVerifyOtp = async (email, otp) => {
  const response = await fetch('http://localhost:8080/auth/otp/register/verify', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, otp })
  });
  
  const data = await response.json();
  
  if (data.success) {
    // Store JWT token
    localStorage.setItem('token', data.token);
    // Redirect to dashboard
    navigate('/dashboard');
  }
};

// Step 3: Resend OTP
const handleResendOtp = async (email) => {
  await fetch('http://localhost:8080/auth/otp/register/resend', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email })
  });
};
```

---

## 🎯 Best Practices

### For Backend
1. ✅ Always hash OTPs before storing
2. ✅ Set reasonable expiry times (10 minutes)
3. ✅ Limit OTP attempts (5 max)
4. ✅ Clean up expired pending registrations
5. ✅ Use secure random for OTP generation
6. ✅ Validate all inputs thoroughly
7. ✅ Log important events for debugging

### For Frontend
1. ✅ Show countdown timer for OTP expiry
2. ✅ Auto-submit when 6 digits entered
3. ✅ Disable resend button for 60 seconds
4. ✅ Clear error messages appropriately
5. ✅ Show remaining attempts
6. ✅ Handle all error cases gracefully
7. ✅ Store JWT token securely

---

## 📈 Performance Considerations

### Database Optimization
- Index on `email` column in both tables
- Regular cleanup of expired pending registrations
- Use connection pooling

### Email Optimization
- Async email sending (non-blocking)
- Retry mechanism for failed emails
- Email queue for high volume

### Scheduled Cleanup Task
```java
@Scheduled(cron = "0 0 * * * *") // Every hour
public void cleanupExpiredRegistrations() {
    registrationService.cleanupExpiredRegistrations();
}
```

---

## 🎉 Success Checklist

- [ ] Email configuration set up
- [ ] Database tables created
- [ ] Registration initiation works
- [ ] OTP email received
- [ ] OTP verification works
- [ ] Welcome email received
- [ ] Login with password works
- [ ] JWT token generated
- [ ] User can access protected routes
- [ ] Resend OTP works
- [ ] Error handling works

---

## 📞 Support

If you encounter any issues:

1. Check console logs for detailed error messages
2. Verify email configuration
3. Test with Postman first
4. Check database records
5. Review this guide thoroughly

---

**Happy Coding! 🚀**

*Smart Ride Sharing System - Email OTP Verification v1.0*
