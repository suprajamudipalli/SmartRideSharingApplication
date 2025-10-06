# 📮 Postman API Examples - Dynamic Fare Calculation

## Base URL
```
http://localhost:8080
```

---

## 1️⃣ GET Fare Rates

### Endpoint
```
GET /api/fare/rates
```

### Description
Get all fare rates for different vehicle types

### Postman Setup
- **Method:** GET
- **URL:** `http://localhost:8080/api/fare/rates`
- **Headers:** None required
- **Body:** None

### Expected Response
```json
{
  "HATCHBACK": {
    "baseFare": 40.0,
    "perKmRate": 10.0
  },
  "SEDAN": {
    "baseFare": 50.0,
    "perKmRate": 12.0
  },
  "SUV": {
    "baseFare": 75.0,
    "perKmRate": 15.0
  }
}
```

### Status Code
- **200 OK** - Success

---

## 2️⃣ GET Distance Between Locations

### Endpoint
```
GET /api/fare/distance
```

### Description
Calculate distance and duration between two locations

### Postman Setup
- **Method:** GET
- **URL:** `http://localhost:8080/api/fare/distance`
- **Headers:** None required
- **Body:** None
- **Query Parameters:**

| Parameter | Type | Required | Example |
|-----------|------|----------|---------|
| source | String | Yes | Mumbai |
| destination | String | Yes | Pune |

### Full URL Examples

**Example 1: Mumbai to Pune**
```
http://localhost:8080/api/fare/distance?source=Mumbai&destination=Pune
```

**Example 2: Delhi to Agra**
```
http://localhost:8080/api/fare/distance?source=Delhi&destination=Agra
```

**Example 3: Bangalore to Mysore**
```
http://localhost:8080/api/fare/distance?source=Bangalore&destination=Mysore
```

**Example 4: Short distance (with spaces)**
```
http://localhost:8080/api/fare/distance?source=Mumbai%20Central%20Station&destination=Gateway%20of%20India,%20Mumbai
```

### Expected Response
```json
{
  "source": "Mumbai",
  "destination": "Pune",
  "distanceInKm": 149.06,
  "durationInMinutes": 157.0
}
```

### Status Code
- **200 OK** - Success
- **400 Bad Request** - Invalid locations

---

## 3️⃣ POST Calculate Complete Fare

### Endpoint
```
POST /api/fare/calculate
```

### Description
Calculate complete fare including distance, base fare, and per-passenger breakdown

### Postman Setup
- **Method:** POST
- **URL:** `http://localhost:8080/api/fare/calculate`
- **Headers:**
  ```
  Content-Type: application/json
  ```
- **Body:** Raw JSON

### Request Body Examples

**Example 1: Mumbai to Pune (SEDAN, 2 passengers)**
```json
{
  "source": "Mumbai",
  "destination": "Pune",
  "vehicleType": "SEDAN",
  "numberOfPassengers": 2
}
```

**Example 2: Delhi to Agra (SUV, 4 passengers)**
```json
{
  "source": "Delhi",
  "destination": "Agra",
  "vehicleType": "SUV",
  "numberOfPassengers": 4
}
```

**Example 3: Bangalore to Mysore (HATCHBACK, 3 passengers)**
```json
{
  "source": "Bangalore",
  "destination": "Mysore",
  "vehicleType": "HATCHBACK",
  "numberOfPassengers": 3
}
```

**Example 4: Short distance**
```json
{
  "source": "Mumbai Central Station",
  "destination": "Gateway of India, Mumbai",
  "vehicleType": "SEDAN",
  "numberOfPassengers": 1
}
```

### Expected Response
```json
{
  "source": "Mumbai",
  "destination": "Pune",
  "distanceInKm": 149.06,
  "durationInMinutes": 157.0,
  "vehicleType": "SEDAN",
  "baseFare": 50.0,
  "perKmRate": 12.0,
  "totalFare": 1838.72,
  "numberOfPassengers": 2,
  "farePerPassenger": 919.36
}
```

### Fare Calculation Formula
```
Total Fare = Base Fare + (Distance in KM × Per KM Rate)
Fare Per Passenger = Total Fare ÷ Number of Passengers
```

### Status Code
- **200 OK** - Success
- **400 Bad Request** - Invalid input

---

## 4️⃣ GET Quick Fare Estimate

### Endpoint
```
GET /api/fare/estimate
```

### Description
Quick fare estimate with all parameters in URL (convenient for quick checks)

### Postman Setup
- **Method:** GET
- **URL:** `http://localhost:8080/api/fare/estimate`
- **Headers:** None required
- **Body:** None
- **Query Parameters:**

| Parameter | Type | Required | Example |
|-----------|------|----------|---------|
| source | String | Yes | Mumbai |
| destination | String | Yes | Pune |
| vehicleType | String | Yes | SEDAN |
| passengers | Integer | Yes | 2 |

### Full URL Examples

**Example 1: Mumbai to Pune (SEDAN, 2 passengers)**
```
http://localhost:8080/api/fare/estimate?source=Mumbai&destination=Pune&vehicleType=SEDAN&passengers=2
```

**Example 2: Delhi to Agra (SUV, 3 passengers)**
```
http://localhost:8080/api/fare/estimate?source=Delhi&destination=Agra&vehicleType=SUV&passengers=3
```

**Example 3: Bangalore to Mysore (HATCHBACK, 4 passengers)**
```
http://localhost:8080/api/fare/estimate?source=Bangalore&destination=Mysore&vehicleType=HATCHBACK&passengers=4
```

**Example 4: Chennai to Pondicherry (SEDAN, 1 passenger)**
```
http://localhost:8080/api/fare/estimate?source=Chennai&destination=Pondicherry&vehicleType=SEDAN&passengers=1
```

### Expected Response
```json
{
  "source": "Mumbai",
  "destination": "Pune",
  "distanceInKm": 149.06,
  "durationInMinutes": 157.0,
  "vehicleType": "SEDAN",
  "baseFare": 50.0,
  "perKmRate": 12.0,
  "totalFare": 1838.72,
  "numberOfPassengers": 2,
  "farePerPassenger": 919.36
}
```

### Status Code
- **200 OK** - Success
- **400 Bad Request** - Invalid parameters

---

## 🎯 Quick Test Scenarios

### Scenario 1: Long Distance Trip
```
POST /api/fare/calculate

Body:
{
  "source": "Mumbai",
  "destination": "Pune",
  "vehicleType": "SUV",
  "numberOfPassengers": 5
}

Expected Total Fare: ~₹2,310.90
Expected Per Passenger: ~₹462.18
```

### Scenario 2: Short Distance Trip
```
GET /api/fare/estimate?source=Mumbai%20Central&destination=Bandra&vehicleType=HATCHBACK&passengers=1

Expected Total Fare: ~₹150-200
```

### Scenario 3: Compare Vehicle Types
```
Same route, different vehicles:

HATCHBACK: Base ₹40 + (Distance × ₹10/km)
SEDAN:     Base ₹50 + (Distance × ₹12/km)
SUV:       Base ₹75 + (Distance × ₹15/km)
```

---

## 🔧 Postman Collection Import

You can create a Postman Collection with these requests:

### Collection JSON
```json
{
  "info": {
    "name": "Smart Ride Sharing - Fare Calculation",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Get Fare Rates",
      "request": {
        "method": "GET",
        "header": [],
        "url": {
          "raw": "http://localhost:8080/api/fare/rates",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["api", "fare", "rates"]
        }
      }
    },
    {
      "name": "Calculate Distance",
      "request": {
        "method": "GET",
        "header": [],
        "url": {
          "raw": "http://localhost:8080/api/fare/distance?source=Mumbai&destination=Pune",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["api", "fare", "distance"],
          "query": [
            {"key": "source", "value": "Mumbai"},
            {"key": "destination", "value": "Pune"}
          ]
        }
      }
    },
    {
      "name": "Calculate Fare (POST)",
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"source\": \"Mumbai\",\n  \"destination\": \"Pune\",\n  \"vehicleType\": \"SEDAN\",\n  \"numberOfPassengers\": 2\n}"
        },
        "url": {
          "raw": "http://localhost:8080/api/fare/calculate",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["api", "fare", "calculate"]
        }
      }
    },
    {
      "name": "Quick Estimate",
      "request": {
        "method": "GET",
        "header": [],
        "url": {
          "raw": "http://localhost:8080/api/fare/estimate?source=Mumbai&destination=Pune&vehicleType=SEDAN&passengers=2",
          "protocol": "http",
          "host": ["localhost"],
          "port": "8080",
          "path": ["api", "fare", "estimate"],
          "query": [
            {"key": "source", "value": "Mumbai"},
            {"key": "destination", "value": "Pune"},
            {"key": "vehicleType", "value": "SEDAN"},
            {"key": "passengers", "value": "2"}
          ]
        }
      }
    }
  ]
}
```

---

## 📝 Testing Checklist

- [ ] Test GET /api/fare/rates
- [ ] Test GET /api/fare/distance with different cities
- [ ] Test POST /api/fare/calculate with HATCHBACK
- [ ] Test POST /api/fare/calculate with SEDAN
- [ ] Test POST /api/fare/calculate with SUV
- [ ] Test GET /api/fare/estimate with different passenger counts
- [ ] Test with spaces in location names
- [ ] Test with invalid vehicle types (should return error)
- [ ] Test with 0 passengers (should return error)
- [ ] Test with very long distances

---

## 🚨 Common Issues & Solutions

### Issue 1: Connection Refused
**Solution:** Make sure backend is running on port 8080
```bash
cd smart-ride-sharing-system
mvn spring-boot:run
```

### Issue 2: Location Not Found
**Solution:** Use full city names or landmarks
- ✅ Good: "Mumbai", "Delhi", "Bangalore"
- ❌ Bad: "Mum", "Del", "Blr"

### Issue 3: Invalid Vehicle Type
**Solution:** Use exact enum values
- ✅ Valid: "HATCHBACK", "SEDAN", "SUV"
- ❌ Invalid: "hatchback", "Car", "sedan"

---

## 💡 Pro Tips

1. **Save Responses:** Save successful responses as examples in Postman
2. **Environment Variables:** Create environment for base URL
3. **Tests:** Add Postman tests to verify response structure
4. **Collections:** Organize requests by feature
5. **Documentation:** Use Postman's documentation feature

---

**Happy Testing! 🚀**
