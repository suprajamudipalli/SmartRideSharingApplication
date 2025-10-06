# Testing Guide - Dynamic Fare Calculation

## Prerequisites

Before testing, ensure:
1. ✅ MySQL database is running
2. ✅ Backend Spring Boot application is running on port 8080
3. ✅ Frontend React application is running on port 3000
4. ✅ Internet connection (for OSRM and Nominatim APIs)

## Step 1: Start the Backend

```bash
cd smart-ride-sharing-system
mvn clean install
mvn spring-boot:run
```

**Expected Output:**
```
Started SmartRideSharingSystemApplication in X.XXX seconds
```

## Step 2: Start the Frontend

```bash
cd frontend
npm install
npm start
```

**Expected Output:**
```
Compiled successfully!
Local: http://localhost:3000
```

## Step 3: Test Fare Calculation API Endpoints

### Test 1: Get Fare Rates

```bash
curl http://localhost:8080/api/fare/rates
```

**Expected Response:**
```json
{
  "SEDAN": {
    "baseFare": 50.0,
    "perKmRate": 12.0
  },
  "SUV": {
    "baseFare": 75.0,
    "perKmRate": 15.0
  },
  "HATCHBACK": {
    "baseFare": 40.0,
    "perKmRate": 10.0
  }
}
```

### Test 2: Calculate Distance

```bash
curl "http://localhost:8080/api/fare/distance?source=Mumbai&destination=Pune"
```

**Expected Response:**
```json
{
  "distanceInKm": 148.5,
  "durationInMinutes": 180.2,
  "success": true
}
```

### Test 3: Calculate Fare

```bash
curl -X POST http://localhost:8080/api/fare/calculate \
  -H "Content-Type: application/json" \
  -d '{
    "source": "Mumbai Central Station",
    "destination": "Gateway of India, Mumbai",
    "vehicleType": "SEDAN",
    "numberOfPassengers": 2
  }'
```

**Expected Response:**
```json
{
  "distanceInKm": 8.5,
  "baseFare": 50.0,
  "perKmRate": 12.0,
  "totalFare": 152.0,
  "farePerPassenger": 76.0,
  "vehicleType": "SEDAN",
  "success": true
}
```

### Test 4: Quick Estimate

```bash
curl "http://localhost:8080/api/fare/estimate?source=Delhi&destination=Agra&vehicleType=SUV&passengers=3"
```

**Expected Response:**
```json
{
  "distanceInKm": 230.5,
  "baseFare": 75.0,
  "perKmRate": 15.0,
  "totalFare": 3532.5,
  "farePerPassenger": 1177.5,
  "vehicleType": "SUV",
  "success": true
}
```

## Step 4: Test Frontend Components

### Test Fare Calculator Page

1. Navigate to `http://localhost:3000/fare-calculator`
2. Enter:
   - **Pickup Location**: Mumbai Central Station
   - **Drop Location**: Gateway of India, Mumbai
   - **Vehicle Type**: Sedan
   - **Passengers**: 2
3. Click **Calculate Fare**

**Expected Result:**
- Distance displayed: ~8.5 km
- Total Fare: ~₹152
- Per Passenger: ~₹76

### Test Create Ride with Auto-Calculate

1. Login as a **Driver**
2. Navigate to **Create Ride**
3. Enter:
   - **Origin**: Mumbai
   - **Destination**: Pune
   - **Departure Time**: (any future date/time)
   - **Available Seats**: 4
4. Click **🧮 Auto Calculate** button

**Expected Result:**
- Fare automatically populated
- Distance shown: ~148 km
- Suggested Fare: ~₹1830

5. Click **Create Ride**

**Expected Result:**
- Ride created successfully
- Fare, distance, and duration stored in database

## Step 5: Verify Database Updates

Connect to MySQL and run:

```sql
USE ride_sharing_db;

-- Check if new columns exist
DESCRIBE rides;

-- View rides with fare details
SELECT id, source, destination, distance_km, duration_minutes, 
       base_fare, per_km_rate, price 
FROM rides 
ORDER BY id DESC 
LIMIT 5;
```

**Expected Output:**
```
+----+--------+-------------+-------------+------------------+-----------+-------------+--------+
| id | source | destination | distance_km | duration_minutes | base_fare | per_km_rate | price  |
+----+--------+-------------+-------------+------------------+-----------+-------------+--------+
|  1 | Mumbai | Pune        |      148.50 |           180.20 |     50.00 |       12.00 | 1832.00|
+----+--------+-------------+-------------+------------------+-----------+-------------+--------+
```

## Step 6: Test Different Scenarios

### Scenario 1: Short Distance Ride
```bash
curl "http://localhost:8080/api/fare/estimate?source=Connaught%20Place,%20Delhi&destination=India%20Gate,%20Delhi&vehicleType=HATCHBACK&passengers=1"
```

**Expected:** Low fare (~₹60-80 for ~5 km)

### Scenario 2: Long Distance Ride
```bash
curl "http://localhost:8080/api/fare/estimate?source=Mumbai&destination=Bangalore&vehicleType=SUV&passengers=4"
```

**Expected:** High fare (~₹14,000+ for ~980 km)

### Scenario 3: Multiple Passengers (Cost Splitting)
```bash
curl -X POST http://localhost:8080/api/fare/calculate \
  -H "Content-Type: application/json" \
  -d '{
    "source": "Chennai",
    "destination": "Pondicherry",
    "vehicleType": "SEDAN",
    "numberOfPassengers": 4
  }'
```

**Expected:** 
- Total Fare: ~₹2000
- Per Passenger: ~₹500 (split 4 ways)

### Scenario 4: Using Coordinates Instead of Addresses
```bash
curl "http://localhost:8080/api/fare/distance?source=19.0760,72.8777&destination=18.5204,73.8567"
```

**Expected:** Distance calculated using coordinates directly

## Step 7: Error Handling Tests

### Test Invalid Location
```bash
curl "http://localhost:8080/api/fare/distance?source=InvalidCity123&destination=AnotherInvalidCity456"
```

**Expected Response:**
```json
{
  "success": false,
  "errorMessage": "Unable to find coordinates for the given locations"
}
```

### Test Missing Parameters
```bash
curl "http://localhost:8080/api/fare/estimate?source=Mumbai"
```

**Expected:** 400 Bad Request

## Step 8: Performance Testing

### Test Response Time
```bash
time curl "http://localhost:8080/api/fare/estimate?source=Mumbai&destination=Pune&vehicleType=SEDAN&passengers=1"
```

**Expected:** Response time < 3 seconds (depends on OSRM API)

## Step 9: Integration Testing

### Complete Flow Test

1. **Register as Driver**
   - Email: driver@test.com
   - Password: Test@123
   - Role: DRIVER
   - Vehicle Type: SEDAN

2. **Login as Driver**

3. **Create Ride with Auto-Fare**
   - Origin: Mumbai
   - Destination: Pune
   - Use Auto Calculate
   - Verify fare is calculated

4. **Register as Passenger**
   - Email: passenger@test.com
   - Password: Test@123
   - Role: PASSENGER

5. **Login as Passenger**

6. **Search for Rides**
   - Search Mumbai to Pune
   - Verify ride shows calculated fare

7. **Book the Ride**
   - Verify fare is displayed correctly

## Common Issues & Solutions

### Issue 1: "Unable to find coordinates"
**Solution:** 
- Use more specific location names (e.g., "Mumbai Central Station" instead of "Mumbai")
- Try using coordinates directly: "19.0760,72.8777"

### Issue 2: Slow response times
**Solution:**
- Check internet connection
- OSRM public API might be slow; consider self-hosting
- Add caching for frequently used routes

### Issue 3: Fare not auto-calculating in Create Ride
**Solution:**
- Check browser console for errors
- Verify backend is running
- Check CORS settings

### Issue 4: Database columns not created
**Solution:**
```sql
-- Manually add columns if needed
ALTER TABLE rides ADD COLUMN distance_km DOUBLE;
ALTER TABLE rides ADD COLUMN duration_minutes DOUBLE;
ALTER TABLE rides ADD COLUMN base_fare DOUBLE;
ALTER TABLE rides ADD COLUMN per_km_rate DOUBLE;
```

## API Testing with Postman

### Import Collection

Create a Postman collection with these requests:

1. **GET Fare Rates**
   - URL: `http://localhost:8080/api/fare/rates`
   - Method: GET

2. **GET Distance**
   - URL: `http://localhost:8080/api/fare/distance?source=Mumbai&destination=Pune`
   - Method: GET

3. **POST Calculate Fare**
   - URL: `http://localhost:8080/api/fare/calculate`
   - Method: POST
   - Body (JSON):
   ```json
   {
     "source": "Mumbai",
     "destination": "Pune",
     "vehicleType": "SEDAN",
     "numberOfPassengers": 2
   }
   ```

4. **GET Quick Estimate**
   - URL: `http://localhost:8080/api/fare/estimate?source=Mumbai&destination=Pune&vehicleType=SEDAN&passengers=1`
   - Method: GET

## Monitoring & Logs

### Backend Logs to Watch

```
Calculating distance from Mumbai to Pune
Geocoded Mumbai to lat: 19.0760, lon: 72.8777
OSRM API URL: http://router.project-osrm.org/route/v1/driving/...
Distance: 148.5 km, Duration: 180.2 minutes
Calculated fare - Distance: 148.5 km, Total: ₹1832.0, Per Passenger: ₹916.0
Auto-calculated fare: ₹1832.0 for 148.5 km
```

### Frontend Console Logs

```
Calculating fare...
Estimated fare: ₹1832.00 for 148.50 km
Ride created successfully
```

## Success Criteria

✅ All API endpoints return 200 OK
✅ Fare calculations are accurate (Base + Distance × Rate)
✅ Distance matches expected values (±10%)
✅ Frontend displays fare correctly
✅ Database stores all fare-related fields
✅ Auto-calculate works in Create Ride form
✅ Error messages are user-friendly
✅ Response times are acceptable (<5 seconds)

## Next Steps After Testing

Once dynamic fare calculation is working:

1. ✅ **Implement Payment Integration** (Razorpay/Stripe)
2. ✅ **Add Real-Time Updates** (WebSockets)
3. ✅ **Create Route Matching Algorithm**
4. ✅ **Build Transaction History**

---

**Last Updated:** 2025-10-04
**Status:** Ready for Testing
