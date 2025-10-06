# ⚡ Email OTP Verification - Quick Setup Guide

## 🎯 What You Need (5 Minutes Setup!)

### 1. Gmail App Password

**Step-by-Step:**

1. **Go to Google Account Settings**
   - Visit: https://myaccount.google.com/security

2. **Enable 2-Step Verification**
   - Click "2-Step Verification"
   - Follow the setup wizard
   - ✅ This is required for App Passwords

3. **Generate App Password**
   - Visit: https://myaccount.google.com/apppasswords
   - Select "Mail" as the app
   - Select "Other" as the device
   - Name it: "Smart Ride Share"
   - Click "Generate"
   - **Copy the 16-digit password** (e.g., `abcd efgh ijkl mnop`)

4. **Save It!**
   - You'll need this for the next step
   - Remove spaces: `abcdefghijklmnop`

---

## 🔧 Configuration (2 Minutes)

### Edit `application.properties`

Open: `src/main/resources/application.properties`

**Find these lines:**
```properties
spring.mail.username=YOUR_EMAIL@gmail.com
spring.mail.password=YOUR_APP_PASSWORD
```

**Replace with your details:**
```properties
spring.mail.username=supraja@gmail.com
spring.mail.password=abcdefghijklmnop
```

**Example:**
```properties
# Email Configuration (Gmail SMTP)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=mudipalli.supraja@gmail.com
spring.mail.password=xyzw abcd efgh ijkl
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
```

**Save the file!** ✅

---

## 🚀 Run the Application

### Option 1: Using Maven
```bash
cd smart-ride-sharing-system
mvn clean install
mvn spring-boot:run
```

### Option 2: Using IDE
- Right-click on `SmartRideSharingSystemApplication.java`
- Click "Run"

**Wait for:**
```
Started SmartRideSharingSystemApplication in X.XXX seconds
```

---

## 🧪 Test It (3 Minutes)

### Using Postman

**1. Initiate Registration**
```
POST http://localhost:8080/auth/otp/register/initiate
Content-Type: application/json

{
  "email": "YOUR_EMAIL@gmail.com",
  "fullName": "Your Name",
  "phone": "+919876543210",
  "password": "Test@1234",
  "userType": "PASSENGER"
}
```

**Expected Response:**
```json
{
  "success": true,
  "message": "OTP sent successfully to YOUR_EMAIL@gmail.com"
}
```

**2. Check Your Email**
- Open Gmail inbox
- Look for email from your configured email
- Subject: "Verify your email - Smart Ride Share"
- Copy the 6-digit OTP (e.g., `485721`)

**3. Verify OTP**
```
POST http://localhost:8080/auth/otp/register/verify
Content-Type: application/json

{
  "email": "YOUR_EMAIL@gmail.com",
  "otp": "485721"
}
```

**Expected Response:**
```json
{
  "success": true,
  "message": "Account created successfully! Welcome aboard!",
  "token": "eyJhbGciOiJIUzI1NiIs...",
  "user": {
    "id": 1,
    "name": "Your Name",
    "email": "YOUR_EMAIL@gmail.com",
    "emailVerified": true
  }
}
```

**4. Login (No OTP!)**
```
POST http://localhost:8080/auth/otp/login
Content-Type: application/json

{
  "email": "YOUR_EMAIL@gmail.com",
  "password": "Test@1234"
}
```

**✅ Success! You're logged in without OTP!**

---

## 📊 What Was Created

### New Files Created:
1. ✅ `PendingRegistration.java` - Temporary storage for OTP
2. ✅ `PendingRegistrationRepository.java` - Database access
3. ✅ `OtpService.java` - OTP generation & verification
4. ✅ `EmailService.java` - Email sending with templates
5. ✅ `RegistrationService.java` - Registration logic
6. ✅ `OtpAuthController.java` - API endpoints
7. ✅ `EMAIL_OTP_VERIFICATION_GUIDE.md` - Complete guide
8. ✅ `OTP_POSTMAN_EXAMPLES.md` - API examples
9. ✅ `OTP_QUICK_SETUP.md` - This file!

### Updated Files:
1. ✅ `pom.xml` - Added Spring Mail dependency
2. ✅ `User.java` - Added email verification fields
3. ✅ `UserRepository.java` - Added findByPhone method
4. ✅ `application.properties` - Added email configuration

### Database Tables:
1. ✅ `pending_registrations` - Auto-created by Hibernate
2. ✅ `users` - Updated with new columns

---

## 🎯 API Endpoints Summary

| Endpoint | Method | Purpose |
|----------|--------|---------|
| `/auth/otp/register/initiate` | POST | Send OTP to email |
| `/auth/otp/register/verify` | POST | Verify OTP & create account |
| `/auth/otp/register/resend` | POST | Resend OTP |
| `/auth/otp/login` | POST | Login with password (no OTP) |
| `/auth/otp/me` | GET | Get current user |

---

## 🔍 How It Works

### Registration Flow:
```
User fills form → Send OTP → User receives email → 
Enter OTP → Verify → Account created → Auto-login
```

### Future Login Flow:
```
Enter email + password → Login → Dashboard
(NO OTP NEEDED!)
```

---

## 🐛 Common Issues

### Issue: Email not sending
**Check:**
- ✅ App Password is correct (16 digits, no spaces)
- ✅ 2-Step Verification is enabled
- ✅ Email/password in application.properties
- ✅ Check spam/junk folder

**Console should show:**
```
✅ OTP email sent successfully to: user@example.com
```

### Issue: OTP invalid
**Check:**
- ✅ OTP hasn't expired (10 minutes)
- ✅ No extra spaces in OTP
- ✅ Email matches exactly
- ✅ Check console for actual OTP sent

**Console shows:**
```
📧 OTP sent to: user@example.com (OTP: 485721)
```

### Issue: Table doesn't exist
**Solution:**
- Restart application
- Check `spring.jpa.hibernate.ddl-auto=update`
- Tables auto-create on startup

---

## 📱 Frontend Integration

### Registration Component
```javascript
// Step 1: Send OTP
const response = await fetch('/auth/otp/register/initiate', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify(formData)
});

// Step 2: Show OTP input screen
if (response.ok) {
  setShowOtpScreen(true);
}

// Step 3: Verify OTP
const verifyResponse = await fetch('/auth/otp/register/verify', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ email, otp })
});

const data = await verifyResponse.json();

// Step 4: Store token & redirect
if (data.success) {
  localStorage.setItem('token', data.token);
  navigate('/dashboard');
}
```

---

## 🎨 Email Preview

### OTP Email
```
┌─────────────────────────────────────┐
│   🚗 Smart Ride Share               │
│   Email Verification                │
├─────────────────────────────────────┤
│                                     │
│   Hello Rahul Kumar! 👋             │
│                                     │
│   Your verification code is:        │
│                                     │
│   ┌─────────────┐                  │
│   │   485721    │                  │
│   └─────────────┘                  │
│                                     │
│   Valid for 10 minutes              │
│                                     │
└─────────────────────────────────────┘
```

### Welcome Email
```
┌─────────────────────────────────────┐
│   🎉 Welcome to Smart Ride Share!   │
├─────────────────────────────────────┤
│                                     │
│   Hello Rahul Kumar! 🚗             │
│                                     │
│   Your account is now active!       │
│                                     │
│   What you can do now:              │
│   🔍 Find Rides                     │
│   🚗 Offer Rides                    │
│   💰 Dynamic Pricing                │
│   💳 Secure Payments                │
│                                     │
└─────────────────────────────────────┘
```

---

## 🔒 Security Features

✅ **Password Requirements:**
- Minimum 8 characters
- At least 1 uppercase letter
- At least 1 lowercase letter
- At least 1 number

✅ **OTP Security:**
- 6-digit cryptographically secure random
- Hashed in database (BCrypt)
- 10-minute expiry
- Maximum 5 attempts
- Auto-cleanup of expired OTPs

✅ **Account Security:**
- Email verification required
- JWT token authentication
- Duplicate email/phone prevention
- Account active/inactive status
- Last login tracking

---

## 📚 Documentation Files

1. **EMAIL_OTP_VERIFICATION_GUIDE.md** - Complete implementation guide
2. **OTP_POSTMAN_EXAMPLES.md** - API testing examples
3. **OTP_QUICK_SETUP.md** - This quick setup guide

---

## ✅ Setup Checklist

- [ ] Generated Gmail App Password
- [ ] Updated application.properties
- [ ] Started application successfully
- [ ] Tested registration with Postman
- [ ] Received OTP email
- [ ] Verified OTP successfully
- [ ] Received welcome email
- [ ] Tested login (no OTP)
- [ ] Reviewed documentation

---

## 🎉 You're All Set!

Your Email OTP Verification system is now ready!

**Next Steps:**
1. Integrate with your frontend
2. Test all scenarios
3. Customize email templates
4. Deploy to production

**Need Help?**
- Check `EMAIL_OTP_VERIFICATION_GUIDE.md` for detailed info
- Check `OTP_POSTMAN_EXAMPLES.md` for API examples
- Review console logs for debugging

---

**Happy Coding! 🚀**

*Smart Ride Sharing System - OTP Setup v1.0*
