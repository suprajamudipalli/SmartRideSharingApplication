# 💳 Razorpay Payment Integration - Complete Setup Guide

## 🎯 Overview

This guide will help you set up Razorpay payment integration for your Smart Ride Sharing System. You can test everything **without creating an account** using test mode!

---

## 📋 Table of Contents

1. [Quick Start (Test Mode)](#quick-start-test-mode)
2. [Get Razorpay Test Keys](#get-razorpay-test-keys)
3. [Backend Configuration](#backend-configuration)
4. [Frontend Setup](#frontend-setup)
5. [Testing Payment Flow](#testing-payment-flow)
6. [API Endpoints](#api-endpoints)
7. [Go Live (Production)](#go-live-production)

---

## 🚀 Quick Start (Test Mode)

### Step 1: Get FREE Test Keys

1. Go to [Razorpay Dashboard](https://dashboard.razorpay.com/signup)
2. Sign up with your email (FREE account)
3. Skip business details for now
4. Go to **Settings** → **API Keys**
5. Click **Generate Test Key**
6. Copy both:
   - **Key ID** (starts with `rzp_test_`)
   - **Key Secret**

### Step 2: Add Keys to Backend

Edit `application.properties`:

```properties
# Razorpay Configuration (Test Mode)
razorpay.key.id=rzp_test_YOUR_ACTUAL_KEY_ID
razorpay.key.secret=YOUR_ACTUAL_KEY_SECRET
```

**Example:**
```properties
razorpay.key.id=rzp_test_1DP5mmOlF5G5ag
razorpay.key.secret=thisissecret123456789
```

### Step 3: Install Dependencies

```bash
cd smart-ride-sharing-system
mvn clean install
```

### Step 4: Start Backend

```bash
mvn spring-boot:run
```

---

## 🔑 Get Razorpay Test Keys

### Option 1: Create Free Account (Recommended)

1. **Visit:** https://dashboard.razorpay.com/signup
2. **Sign up with:**
   - Email address
   - Password
   - Phone number (optional for test mode)

3. **Navigate to API Keys:**
   - Dashboard → Settings → API Keys
   - Click "Generate Test Key"
   - Copy both Key ID and Secret

4. **Test Mode Features:**
   - ✅ No real money charged
   - ✅ Test all payment flows
   - ✅ Use test card numbers
   - ✅ Unlimited transactions
   - ✅ No KYC required

### Option 2: Use Sample Keys (Limited Testing)

For initial testing, you can use these sample keys:
```
Key ID: rzp_test_1DP5mmOlF5G5ag
Key Secret: thisissecret123456789
```

⚠️ **Note:** These are public test keys. Create your own account for full features.

---

## ⚙️ Backend Configuration

### 1. Dependencies Added (Already Done)

`pom.xml` includes:
```xml
<dependency>
    <groupId>com.razorpay</groupId>
    <artifactId>razorpay-java</artifactId>
    <version>1.4.6</version>
</dependency>
```

### 2. Database Schema

The `payments` table is automatically created with these fields:

| Field | Type | Description |
|-------|------|-------------|
| id | BIGINT | Primary key |
| booking_id | BIGINT | Foreign key to bookings |
| passenger_id | BIGINT | Foreign key to users |
| driver_id | BIGINT | Foreign key to users |
| amount | DOUBLE | Payment amount in INR |
| payment_method | VARCHAR | RAZORPAY, STRIPE, etc. |
| payment_status | VARCHAR | PENDING, SUCCESS, FAILED, REFUNDED |
| transaction_id | VARCHAR | Unique transaction ID |
| razorpay_order_id | VARCHAR | Razorpay order ID |
| razorpay_payment_id | VARCHAR | Razorpay payment ID |
| razorpay_signature | VARCHAR | Payment signature for verification |
| payment_date | DATETIME | When payment was made |
| currency | VARCHAR | INR, USD, etc. |
| description | TEXT | Payment description |
| failure_reason | TEXT | Reason if payment failed |
| refund_amount | DOUBLE | Amount refunded |
| refund_date | DATETIME | When refund was processed |

### 3. Service Layer

**PaymentService.java** provides:
- ✅ Create Razorpay orders
- ✅ Verify payment signatures
- ✅ Handle payment failures
- ✅ Process refunds
- ✅ Get payment history
- ✅ Calculate earnings/spending

---

## 🎨 Frontend Setup

### Step 1: Add Razorpay Script

Add to `public/index.html`:

```html
<!DOCTYPE html>
<html lang="en">
  <head>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1" />
    <title>Smart Ride Sharing</title>
    
    <!-- Add Razorpay Checkout Script -->
    <script src="https://checkout.razorpay.com/v1/checkout.js"></script>
  </head>
  <body>
    <div id="root"></div>
  </body>
</html>
```

### Step 2: Payment Flow Integration

The payment flow will be:
1. User books a ride
2. Frontend calls `/api/payments/create-order`
3. Backend creates Razorpay order
4. Frontend opens Razorpay checkout
5. User completes payment
6. Frontend calls `/api/payments/verify`
7. Backend verifies and confirms booking

---

## 🧪 Testing Payment Flow

### Test Card Numbers (Razorpay Test Mode)

**Successful Payment:**
```
Card Number: 4111 1111 1111 1111
CVV: Any 3 digits
Expiry: Any future date
```

**Failed Payment:**
```
Card Number: 4000 0000 0000 0002
CVV: Any 3 digits
Expiry: Any future date
```

**Other Test Cards:**
- **Visa:** 4111 1111 1111 1111
- **Mastercard:** 5555 5555 5555 4444
- **Rupay:** 6073 8499 9999 9993

### Test UPI IDs

```
success@razorpay
failure@razorpay
```

### Test Wallets

- Paytm
- PhonePe
- Google Pay
- All work in test mode!

---

## 📡 API Endpoints

### 1. Create Payment Order

**Endpoint:** `POST /api/payments/create-order`

**Request:**
```json
{
  "bookingId": 1
}
```

**Response:**
```json
{
  "orderId": "order_MNxyz123456",
  "amount": 183872,
  "currency": "INR",
  "keyId": "rzp_test_1DP5mmOlF5G5ag",
  "bookingId": 1,
  "paymentId": 5
}
```

### 2. Verify Payment

**Endpoint:** `POST /api/payments/verify`

**Request:**
```json
{
  "razorpay_order_id": "order_MNxyz123456",
  "razorpay_payment_id": "pay_MNxyz789012",
  "razorpay_signature": "signature_string"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Payment verified successfully",
  "payment": {
    "id": 5,
    "amount": 1838.72,
    "paymentStatus": "SUCCESS",
    "transactionId": "pay_MNxyz789012"
  }
}
```

### 3. Get Payment History (Passenger)

**Endpoint:** `GET /api/payments/passenger/{passengerId}`

**Response:**
```json
[
  {
    "id": 5,
    "amount": 1838.72,
    "paymentStatus": "SUCCESS",
    "paymentDate": "2025-01-04T10:30:00",
    "description": "Payment for ride from Mumbai to Pune"
  }
]
```

### 4. Get Driver Earnings

**Endpoint:** `GET /api/payments/driver/{driverId}/earnings`

**Response:**
```json
{
  "totalEarnings": 5516.16
}
```

### 5. Process Refund

**Endpoint:** `POST /api/payments/refund`

**Request:**
```json
{
  "paymentId": 5,
  "refundAmount": 1838.72
}
```

**Response:**
```json
{
  "success": true,
  "message": "Refund processed successfully",
  "payment": {
    "id": 5,
    "paymentStatus": "REFUNDED",
    "refundAmount": 1838.72,
    "refundDate": "2025-01-04T11:00:00"
  }
}
```

### 6. Get Razorpay Key

**Endpoint:** `GET /api/payments/razorpay-key`

**Response:**
```json
{
  "key": "rzp_test_1DP5mmOlF5G5ag"
}
```

---

## 🔄 Complete Payment Flow

### Scenario: Passenger Books a Ride

```
1. Passenger selects ride and clicks "Book Now"
   ↓
2. Frontend creates booking
   POST /api/bookings
   ↓
3. Frontend requests payment order
   POST /api/payments/create-order
   Body: { "bookingId": 1 }
   ↓
4. Backend creates Razorpay order
   Returns: { orderId, amount, keyId }
   ↓
5. Frontend opens Razorpay Checkout
   User enters card details
   ↓
6. User completes payment
   Razorpay returns: payment_id, order_id, signature
   ↓
7. Frontend verifies payment
   POST /api/payments/verify
   Body: { razorpay_order_id, razorpay_payment_id, razorpay_signature }
   ↓
8. Backend verifies signature
   Updates payment status to SUCCESS
   Updates booking status to CONFIRMED
   ↓
9. Frontend shows success message
   Redirects to booking confirmation
```

---

## 🎯 Testing Checklist

- [ ] Backend starts without errors
- [ ] Razorpay keys configured in application.properties
- [ ] Can create payment order via API
- [ ] Razorpay checkout opens in frontend
- [ ] Can complete test payment with test card
- [ ] Payment verification works
- [ ] Booking status updates to CONFIRMED
- [ ] Payment appears in passenger history
- [ ] Payment appears in driver earnings
- [ ] Can process refund
- [ ] Failed payment handled correctly

---

## 🌐 Go Live (Production)

### When Ready for Real Payments:

1. **Complete KYC:**
   - Submit business documents
   - Bank account details
   - PAN card
   - Address proof

2. **Get Live Keys:**
   - Dashboard → Settings → API Keys
   - Generate Live Key
   - Replace test keys with live keys

3. **Update Configuration:**
```properties
razorpay.key.id=rzp_live_YOUR_LIVE_KEY_ID
razorpay.key.secret=YOUR_LIVE_KEY_SECRET
```

4. **Enable Payment Methods:**
   - Cards (Visa, Mastercard, Rupay)
   - UPI
   - Wallets (Paytm, PhonePe, etc.)
   - Net Banking

5. **Set Up Webhooks:**
   - Dashboard → Settings → Webhooks
   - Add webhook URL: `https://yourdomain.com/api/payments/webhook`
   - Select events to listen

---

## 💡 Pro Tips

1. **Security:**
   - Never expose key secret in frontend
   - Always verify signatures on backend
   - Use HTTPS in production

2. **User Experience:**
   - Show loading states during payment
   - Handle payment failures gracefully
   - Send email confirmations

3. **Testing:**
   - Test all payment methods
   - Test refund flow
   - Test failure scenarios

4. **Monitoring:**
   - Check Razorpay dashboard regularly
   - Monitor failed payments
   - Track refund requests

---

## 🆘 Troubleshooting

### Issue: "Invalid API Key"
**Solution:** Check if keys are correctly copied in application.properties

### Issue: "Signature verification failed"
**Solution:** Ensure you're using matching key ID and secret

### Issue: "Payment not found"
**Solution:** Check if order was created successfully before payment

### Issue: "Refund failed"
**Solution:** Ensure payment status is SUCCESS before refunding

---

## 📞 Support

- **Razorpay Docs:** https://razorpay.com/docs/
- **API Reference:** https://razorpay.com/docs/api/
- **Test Mode Guide:** https://razorpay.com/docs/payments/payments/test-card-details/
- **Support:** support@razorpay.com

---

## 🎉 Next Steps

1. ✅ Set up Razorpay test account
2. ✅ Configure keys in application.properties
3. ✅ Test backend APIs with Postman
4. 🔄 Create frontend payment component (Next!)
5. 🔄 Integrate payment in booking flow
6. 🔄 Add payment history view
7. 🔄 Test complete flow

---

**Ready to implement the frontend payment component? Let me know!** 🚀
