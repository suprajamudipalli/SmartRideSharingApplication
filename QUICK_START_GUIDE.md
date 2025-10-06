# Quick Start Guide - Dynamic Fare Calculation

## ✅ Backend is Running and Tested!

Your Spring Boot backend is currently running on **http://localhost:8080** and all fare calculation APIs are working perfectly!

---

## 🚀 Test the Frontend (Next Step)

### Option 1: Start React Frontend

Open a **new terminal** and run:

```bash
cd frontend
npm install
npm start
```

The frontend will start on **http://localhost:3000**

### Option 2: Test with Browser

You can test the API directly in your browser:

1. **View Fare Rates:**
   ```
   http://localhost:8080/api/fare/rates
   ```

2. **Calculate Distance:**
   ```
   http://localhost:8080/api/fare/distance?source=Mumbai&destination=Pune
   ```

3. **Quick Fare Estimate:**
   ```
   http://localhost:8080/api/fare/estimate?source=Mumbai&destination=Pune&vehicleType=SEDAN&passengers=1
   ```

---

## 🎯 Frontend Features to Test

### 1. Fare Calculator Page
**URL:** http://localhost:3000/fare-calculator

**What to test:**
- Enter pickup location (e.g., "Mumbai Central Station")
- Enter drop location (e.g., "Gateway of India, Mumbai")
- Select vehicle type (Hatchback/Sedan/SUV)
- Enter number of passengers
- Click "Calculate Fare"
- Verify distance and fare are displayed correctly

**Expected Result:**
- Beautiful UI with gradient background
- Distance shown in km
- Total fare and per-passenger fare displayed
- Pricing rates shown at bottom

---

### 2. Create Ride with Auto-Calculate
**URL:** http://localhost:3000/create-ride (requires driver login)

**Steps:**
1. Login as a driver
2. Navigate to Create Ride
3. Enter origin: "Mumbai"
4. Enter destination: "Pune"
5. Click "🧮 Auto Calculate" button
6. Verify fare is automatically filled
7. See distance and suggested fare displayed

**Expected Result:**
- Fare automatically calculated: ~₹1,839
- Distance shown: ~149 km
- Green success message appears

---

## 📊 Test Results Summary

### ✅ Backend Tests (Completed)

| Test | Status | Details |
|------|--------|---------|
| Fare Rates API | ✅ PASS | All vehicle types returned |
| Distance Calculation | ✅ PASS | Mumbai-Pune: 149.06 km |
| Fare Calculation | ✅ PASS | ₹1,838.72 for 2 passengers |
| Cost Splitting | ✅ PASS | ₹919.36 per passenger |

### ⏳ Frontend Tests (Pending)

| Test | Status | Action Required |
|------|--------|-----------------|
| Fare Calculator UI | ⏳ | Start React server |
| Auto-Calculate Button | ⏳ | Test in Create Ride |
| Error Handling | ⏳ | Test invalid locations |
| Responsive Design | ⏳ | Test on mobile |

---

## 🔧 Troubleshooting

### Backend Not Responding?
```bash
# Check if backend is running
curl http://localhost:8080/api/fare/rates

# If not running, restart:
.\mvnw.cmd spring-boot:run
```

### Frontend Won't Start?
```bash
cd frontend
npm install --legacy-peer-deps
npm start
```

### Port Already in Use?
```bash
# Backend (8080)
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Frontend (3000)
netstat -ano | findstr :3000
taskkill /PID <PID> /F
```

---

## 📝 Sample Test Data

### Test Case 1: Short Distance
```
Source: Mumbai Central Station
Destination: Gateway of India, Mumbai
Vehicle: Hatchback
Passengers: 1
Expected Fare: ~₹120-140
```

### Test Case 2: Medium Distance (Verified ✓)
```
Source: Mumbai
Destination: Pune
Vehicle: Sedan
Passengers: 2
Actual Distance: 149.06 km
Actual Fare: ₹1,838.72
Per Passenger: ₹919.36
```

### Test Case 3: Long Distance
```
Source: Delhi
Destination: Agra
Vehicle: SUV
Passengers: 3
Expected Distance: ~230 km
Expected Fare: ~₹3,500
```

---

## 🎨 UI Features Implemented

### Fare Calculator Component
- ✅ Modern gradient design
- ✅ Real-time fare calculation
- ✅ Pricing table for all vehicle types
- ✅ Responsive layout
- ✅ Error handling with user-friendly messages
- ✅ Loading states

### Create Ride Enhancement
- ✅ Auto-calculate button
- ✅ Distance and fare preview
- ✅ Green success notification
- ✅ Clears estimate when locations change
- ✅ Pre-fills price field

---

## 📚 API Documentation

### Endpoint: Calculate Fare
```http
POST /api/fare/calculate
Content-Type: application/json

{
  "source": "Mumbai",
  "destination": "Pune",
  "vehicleType": "SEDAN",
  "numberOfPassengers": 2
}

Response:
{
  "distanceInKm": 149.06,
  "baseFare": 50.0,
  "perKmRate": 12.0,
  "totalFare": 1838.72,
  "farePerPassenger": 919.36,
  "vehicleType": "SEDAN",
  "success": true
}
```

### Endpoint: Get Distance
```http
GET /api/fare/distance?source=Mumbai&destination=Pune

Response:
{
  "distanceInKm": 149.06,
  "durationInMinutes": 119.36,
  "success": true
}
```

### Endpoint: Get Fare Rates
```http
GET /api/fare/rates

Response:
{
  "SEDAN": { "baseFare": 50.0, "perKmRate": 12.0 },
  "SUV": { "baseFare": 75.0, "perKmRate": 15.0 },
  "HATCHBACK": { "baseFare": 40.0, "perKmRate": 10.0 }
}
```

---

## ✨ What's Working

1. ✅ **OSRM Integration** - Real driving distances
2. ✅ **Geocoding** - Address to coordinates conversion
3. ✅ **Dynamic Pricing** - Vehicle-based fare calculation
4. ✅ **Cost Splitting** - Automatic per-passenger calculation
5. ✅ **Auto-Calculate** - Fare computed when creating rides
6. ✅ **Database Storage** - Distance and fare details saved
7. ✅ **REST APIs** - All endpoints functional
8. ✅ **Error Handling** - Graceful fallbacks

---

## 🎯 Next Actions

### Immediate (Do Now)
1. **Start Frontend Server**
   ```bash
   cd frontend
   npm start
   ```

2. **Test Fare Calculator**
   - Visit http://localhost:3000/fare-calculator
   - Calculate a few fares
   - Verify results

3. **Test Create Ride**
   - Login as driver
   - Use auto-calculate feature
   - Create a ride

### Short Term (This Week)
1. **Payment Integration**
   - Razorpay/Stripe setup
   - Payment flow implementation

2. **Real-Time Updates**
   - WebSocket configuration
   - Notification system

3. **Route Matching**
   - Smart matching algorithm
   - Partial route matching

---

## 📞 Support

### Documentation Files
- `DYNAMIC_FARE_CALCULATION.md` - Feature documentation
- `TESTING_GUIDE.md` - Detailed testing instructions
- `TEST_RESULTS.md` - Test results and verification
- `IMPLEMENTATION_SUMMARY.md` - Complete implementation details

### Test Scripts
- `test-api-simple.ps1` - Simple API tests (already run ✓)
- `test-fare-api.ps1` - Comprehensive API tests

---

**Status:** ✅ Backend Fully Functional and Tested  
**Next Step:** Start Frontend and Test UI  
**Estimated Time:** 5-10 minutes

---

**Happy Testing! 🚀**
