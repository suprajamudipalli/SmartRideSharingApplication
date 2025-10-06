# 📮 Email OTP Verification - Postman API Examples

## Base URL
```
http://localhost:8080
```

---

## 🔐 Authentication Endpoints with OTP

### 1️⃣ Initiate Registration (Send OTP)

**Endpoint:** `POST /auth/otp/register/initiate`

**Postman Setup:**
- Method: POST
- URL: `http://localhost:8080/auth/otp/register/initiate`
- Headers: `Content-Type: application/json`
- Body: Raw JSON

**Example 1: Passenger Registration**
```json
{
  "email": "passenger@example.com",
  "fullName": "Rahul Kumar",
  "phone": "+919876543210",
  "password": "SecurePass123",
  "userType": "PASSENGER"
}
```

**Example 2: Driver Registration**
```json
{
  "email": "driver@example.com",
  "fullName": "Amit Sharma",
  "phone": "+919876543211",
  "password": "SecurePass123",
  "userType": "DRIVER",
  "vehicleType": "SEDAN",
  "vehicleModel": "Honda City 2023"
}
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "message": "OTP sent successfully to passenger@example.com",
  "email": "passenger@example.com",
  "expiresIn": "10 minutes"
}
```

**What Happens:**
- ✅ Backend validates all fields
- ✅ Checks if email already exists
- ✅ Generates 6-digit OTP
- ✅ Stores in pending_registrations table
- ✅ Sends email with OTP
- ✅ OTP valid for 10 minutes

---

### 2️⃣ Verify OTP (Complete Registration)

**Endpoint:** `POST /auth/otp/register/verify`

**Postman Setup:**
- Method: POST
- URL: `http://localhost:8080/auth/otp/register/verify`
- Headers: `Content-Type: application/json`
- Body: Raw JSON

**Request Body:**
```json
{
  "email": "passenger@example.com",
  "otp": "485721"
}
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "message": "Account created successfully! Welcome aboard!",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJwYXNzZW5nZXJAZXhhbXBsZS5jb20iLCJpYXQiOjE2OTY1MjAxMDAsImV4cCI6MTY5NjYwNjUwMH0.abc123xyz",
  "user": {
    "id": 1,
    "name": "Rahul Kumar",
    "email": "passenger@example.com",
    "role": "PASSENGER",
    "phone": "+919876543210",
    "emailVerified": true,
    "emailVerifiedAt": "2024-10-05T14:35:00"
  }
}
```

**What Happens:**
- ✅ Verifies OTP (max 5 attempts)
- ✅ Creates user account in users table
- ✅ Deletes pending registration
- ✅ Sends welcome email
- ✅ Returns JWT token (auto-login)
- ✅ User can now access protected routes

---

### 3️⃣ Resend OTP

**Endpoint:** `POST /auth/otp/register/resend`

**Postman Setup:**
- Method: POST
- URL: `http://localhost:8080/auth/otp/register/resend`
- Headers: `Content-Type: application/json`
- Body: Raw JSON

**Request Body:**
```json
{
  "email": "passenger@example.com"
}
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "message": "OTP resent successfully to passenger@example.com",
  "email": "passenger@example.com",
  "expiresIn": "10 minutes"
}
```

**What Happens:**
- ✅ Generates new OTP
- ✅ Resets attempt counter
- ✅ Extends expiry by 10 minutes
- ✅ Sends new email

---

### 4️⃣ Login (Email + Password - NO OTP)

**Endpoint:** `POST /auth/otp/login`

**Postman Setup:**
- Method: POST
- URL: `http://localhost:8080/auth/otp/login`
- Headers: `Content-Type: application/json`
- Body: Raw JSON

**Request Body:**
```json
{
  "email": "passenger@example.com",
  "password": "SecurePass123"
}
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "message": "Login successful!",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJwYXNzZW5nZXJAZXhhbXBsZS5jb20iLCJpYXQiOjE2OTY1MjAxMDAsImV4cCI6MTY5NjYwNjUwMH0.xyz789abc",
  "user": {
    "id": 1,
    "name": "Rahul Kumar",
    "email": "passenger@example.com",
    "role": "PASSENGER",
    "phone": "+919876543210",
    "emailVerified": true,
    "lastLogin": "2024-10-05T15:20:00"
  }
}
```

**What Happens:**
- ✅ Verifies email exists
- ✅ Checks email is verified
- ✅ Validates password
- ✅ Updates last login timestamp
- ✅ Returns JWT token
- ✅ NO OTP REQUIRED! 🎉

---

### 5️⃣ Get Current User

**Endpoint:** `GET /auth/otp/me`

**Postman Setup:**
- Method: GET
- URL: `http://localhost:8080/auth/otp/me`
- Headers:
  ```
  Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
  ```

**Expected Response (200 OK):**
```json
{
  "id": 1,
  "name": "Rahul Kumar",
  "email": "passenger@example.com",
  "role": "PASSENGER",
  "phone": "+919876543210",
  "emailVerified": true,
  "isActive": true,
  "createdAt": "2024-10-05T14:35:00",
  "lastLogin": "2024-10-05T15:20:00"
}
```

---

## 🧪 Complete Test Flow

### Test Scenario: Full Registration & Login

**Step 1: Register Passenger**
```
POST http://localhost:8080/auth/otp/register/initiate

Body:
{
  "email": "test@example.com",
  "fullName": "Test User",
  "phone": "+919999999999",
  "password": "Test@1234",
  "userType": "PASSENGER"
}

✅ Check your email for OTP
```

**Step 2: Verify OTP**
```
POST http://localhost:8080/auth/otp/register/verify

Body:
{
  "email": "test@example.com",
  "otp": "485721"
}

✅ Save the token from response
```

**Step 3: Access Protected Route**
```
GET http://localhost:8080/auth/otp/me

Headers:
Authorization: Bearer <your-token-here>

✅ Should return user details
```

**Step 4: Logout and Login Again**
```
POST http://localhost:8080/auth/otp/login

Body:
{
  "email": "test@example.com",
  "password": "Test@1234"
}

✅ No OTP needed! Direct login
```

---

## ❌ Error Response Examples

### Wrong OTP
```json
{
  "error": "Invalid OTP. 4 attempts remaining."
}
```

### OTP Expired
```json
{
  "error": "OTP has expired. Please register again."
}
```

### Email Already Exists
```json
{
  "error": "User with this email already exists. Please login instead."
}
```

### Weak Password
```json
{
  "error": "Password must contain at least one uppercase letter"
}
```

### Email Not Verified
```json
{
  "error": "Please verify your email first",
  "emailVerified": false
}
```

### Invalid Credentials
```json
{
  "error": "Invalid email or password"
}
```

---

## 📋 Testing Checklist

- [ ] Test passenger registration with OTP
- [ ] Test driver registration with OTP
- [ ] Test OTP verification (correct OTP)
- [ ] Test OTP verification (wrong OTP)
- [ ] Test OTP expiry (wait 10+ minutes)
- [ ] Test resend OTP
- [ ] Test login with password (no OTP)
- [ ] Test login with wrong password
- [ ] Test duplicate email registration
- [ ] Test weak password validation
- [ ] Test missing required fields
- [ ] Test protected route access with token
- [ ] Test protected route without token

---

## 🎯 Quick Copy-Paste Examples

### Passenger Registration
```json
{"email":"passenger1@test.com","fullName":"Passenger One","phone":"+919111111111","password":"Pass@123","userType":"PASSENGER"}
```

### Driver Registration
```json
{"email":"driver1@test.com","fullName":"Driver One","phone":"+919222222222","password":"Pass@123","userType":"DRIVER","vehicleType":"SEDAN","vehicleModel":"Honda City"}
```

### Verify OTP
```json
{"email":"passenger1@test.com","otp":"123456"}
```

### Login
```json
{"email":"passenger1@test.com","password":"Pass@123"}
```

### Resend OTP
```json
{"email":"passenger1@test.com"}
```

---

## 🔧 Postman Collection JSON

Import this into Postman:

```json
{
  "info": {
    "name": "Smart Ride Share - OTP Auth",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "1. Initiate Registration",
      "request": {
        "method": "POST",
        "header": [{"key": "Content-Type", "value": "application/json"}],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"email\": \"test@example.com\",\n  \"fullName\": \"Test User\",\n  \"phone\": \"+919999999999\",\n  \"password\": \"Test@1234\",\n  \"userType\": \"PASSENGER\"\n}"
        },
        "url": {"raw": "http://localhost:8080/auth/otp/register/initiate"}
      }
    },
    {
      "name": "2. Verify OTP",
      "request": {
        "method": "POST",
        "header": [{"key": "Content-Type", "value": "application/json"}],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"email\": \"test@example.com\",\n  \"otp\": \"123456\"\n}"
        },
        "url": {"raw": "http://localhost:8080/auth/otp/register/verify"}
      }
    },
    {
      "name": "3. Resend OTP",
      "request": {
        "method": "POST",
        "header": [{"key": "Content-Type", "value": "application/json"}],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"email\": \"test@example.com\"\n}"
        },
        "url": {"raw": "http://localhost:8080/auth/otp/register/resend"}
      }
    },
    {
      "name": "4. Login",
      "request": {
        "method": "POST",
        "header": [{"key": "Content-Type", "value": "application/json"}],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"email\": \"test@example.com\",\n  \"password\": \"Test@1234\"\n}"
        },
        "url": {"raw": "http://localhost:8080/auth/otp/login"}
      }
    },
    {
      "name": "5. Get Current User",
      "request": {
        "method": "GET",
        "header": [{"key": "Authorization", "value": "Bearer YOUR_TOKEN_HERE"}],
        "url": {"raw": "http://localhost:8080/auth/otp/me"}
      }
    }
  ]
}
```

---

**Happy Testing! 🚀**
