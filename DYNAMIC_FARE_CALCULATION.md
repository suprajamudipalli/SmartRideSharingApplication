# Dynamic Fare Calculation System

## Overview
This document describes the implementation of the dynamic fare calculation system using OSRM (Open Source Routing Machine) for distance calculation.

## Features Implemented

### 1. Distance Calculation using OSRM
- **Free & Open Source**: Uses OSRM public API (no API key required)
- **Accurate Routes**: Calculates actual driving distance, not just straight-line distance
- **Geocoding Support**: Converts addresses to coordinates using Nominatim (OpenStreetMap)
- **Fallback Support**: Can accept coordinates directly in format "lat,lon"

### 2. Dynamic Fare Calculation
**Formula**: `Fare = Base Fare + (Rate per Km × Distance)`

**Vehicle-Based Pricing**:
- **Hatchback**: Base ₹40 + ₹10/km
- **Sedan**: Base ₹50 + ₹12/km
- **SUV**: Base ₹75 + ₹15/km

**Cost Splitting**: When multiple passengers book the same ride, the fare is split proportionally.

### 3. Automatic Fare Calculation
When a driver creates a ride, the system automatically:
1. Calculates distance between source and destination
2. Determines fare based on vehicle type
3. Stores distance, duration, and fare details
4. Updates the ride with calculated information

## API Endpoints

### Calculate Fare
```http
POST /api/fare/calculate
Content-Type: application/json

{
  "source": "Mumbai Central Station",
  "destination": "Gateway of India, Mumbai",
  "vehicleType": "SEDAN",
  "numberOfPassengers": 2
}

Response:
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

### Get Distance
```http
GET /api/fare/distance?source=Mumbai&destination=Pune

Response:
{
  "distanceInKm": 148.5,
  "durationInMinutes": 180.2,
  "success": true
}
```

### Get Fare Rates
```http
GET /api/fare/rates

Response:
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

### Quick Estimate
```http
GET /api/fare/estimate?source=Mumbai&destination=Pune&vehicleType=SEDAN&passengers=2

Response: Same as /calculate endpoint
```

## Database Schema Updates

### Ride Table - New Columns
```sql
ALTER TABLE rides ADD COLUMN distance_km DOUBLE;
ALTER TABLE rides ADD COLUMN duration_minutes DOUBLE;
ALTER TABLE rides ADD COLUMN base_fare DOUBLE;
ALTER TABLE rides ADD COLUMN per_km_rate DOUBLE;
```

These columns are automatically created when you run the application with `spring.jpa.hibernate.ddl-auto=update`.

## Configuration

### application.properties
```properties
# OSRM API Configuration
osrm.api.url=http://router.project-osrm.org

# Fare Configuration (in INR)
fare.base.sedan=50.0
fare.rate.sedan=12.0
fare.base.suv=75.0
fare.rate.suv=15.0
fare.base.hatchback=40.0
fare.rate.hatchback=10.0
```

You can customize these rates based on your business requirements.

## How It Works

### 1. Address to Coordinates (Geocoding)
```
User Input: "Mumbai Central Station"
↓
Nominatim API (OpenStreetMap)
↓
Coordinates: 18.9681, 72.8205
```

### 2. Distance Calculation
```
Source Coords + Destination Coords
↓
OSRM Routing API
↓
Distance: 8.5 km, Duration: 25 minutes
```

### 3. Fare Calculation
```
Vehicle Type: SEDAN
Base Fare: ₹50
Per Km Rate: ₹12
Distance: 8.5 km
↓
Total Fare = 50 + (12 × 8.5) = ₹152
↓
Per Passenger (2 passengers) = ₹152 / 2 = ₹76
```

## Services Architecture

### OSRMService
- Communicates with OSRM API
- Calculates distance and duration
- Supports both address and coordinate inputs

### GeocodingService
- Converts addresses to coordinates
- Uses Nominatim (free, no API key)
- Supports reverse geocoding

### FareCalculationService
- Calculates fares based on distance
- Manages vehicle-specific rates
- Handles cost splitting for multiple passengers

## Frontend Integration

### Example: Calculate Fare Before Booking
```javascript
// Get fare estimate
const response = await fetch(
  `/api/fare/estimate?source=${source}&destination=${destination}&vehicleType=${vehicleType}&passengers=1`
);
const fareData = await response.json();

// Display to user
console.log(`Distance: ${fareData.distanceInKm} km`);
console.log(`Estimated Fare: ₹${fareData.totalFare}`);
```

### Example: Show Fare Rates
```javascript
const response = await fetch('/api/fare/rates');
const rates = await response.json();

// Display pricing table
Object.entries(rates).forEach(([vehicle, pricing]) => {
  console.log(`${vehicle}: Base ₹${pricing.baseFare} + ₹${pricing.perKmRate}/km`);
});
```

## Error Handling

The system gracefully handles errors:
- **Invalid addresses**: Returns error message
- **OSRM API unavailable**: Falls back to manual pricing
- **Network issues**: Logs error and continues with manual price

## Testing

### Test Endpoints with cURL

```bash
# Calculate fare
curl -X POST http://localhost:8080/api/fare/calculate \
  -H "Content-Type: application/json" \
  -d '{
    "source": "Mumbai",
    "destination": "Pune",
    "vehicleType": "SEDAN",
    "numberOfPassengers": 2
  }'

# Get distance
curl "http://localhost:8080/api/fare/distance?source=Mumbai&destination=Pune"

# Get rates
curl http://localhost:8080/api/fare/rates

# Quick estimate
curl "http://localhost:8080/api/fare/estimate?source=Mumbai&destination=Pune&vehicleType=SUV&passengers=3"
```

## Advantages of OSRM over Google Maps

1. **Free**: No API key required, no usage limits
2. **Open Source**: Can self-host for better performance
3. **Privacy**: No data sent to Google
4. **Accurate**: Uses real road networks
5. **Fast**: Optimized for routing calculations

## Future Enhancements

1. **Dynamic Pricing**: Surge pricing during peak hours
2. **Discount Codes**: Apply promotional discounts
3. **Toll Charges**: Add toll costs to fare
4. **Traffic-Based Pricing**: Adjust fare based on traffic conditions
5. **Self-Hosted OSRM**: Deploy your own OSRM server for better performance

## Troubleshooting

### Issue: "Unable to find coordinates"
**Solution**: Ensure location names are specific (e.g., "Mumbai Central Station" instead of just "Mumbai")

### Issue: Fare not auto-calculating
**Solution**: Check that:
- Driver has a vehicle type set
- Source and destination are valid
- OSRM API is accessible

### Issue: Slow response times
**Solution**: 
- Consider self-hosting OSRM server
- Cache frequently used routes
- Use coordinates directly instead of addresses

## Dependencies Added

```xml
<!-- HTTP Client for OSRM API -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webflux</artifactId>
</dependency>
```

## Next Steps

After implementing dynamic fare calculation, the next features to implement are:

1. **Payment Integration** (Razorpay/Stripe)
2. **Real-Time Updates** (WebSockets)
3. **Route Matching Algorithm**
4. **Transaction History**

---

**Status**: ✅ Dynamic Fare Calculation - COMPLETED
**Date**: 2025-10-04
**Version**: 1.0
