# 🔧 Database & Storage Issues - FIXED!

## ✅ What I Fixed

### **Issue 1: Rides Not Storing Properly**
**Problem:** Null values in database, rides not showing

**Root Causes:**
1. Missing `@Column` annotations on Ride model fields
2. `getDriverId()` not returning actual driver ID
3. Missing database column mapping

**Fixes Applied:**
1. ✅ Added `@Column` annotations to all Ride fields
2. ✅ Enhanced `getDriverId()` to return driver.getId()
3. ✅ Added comprehensive logging to track data flow

### **Issue 2: Bookings Not Storing**
**Problem:** Bookings not persisting to database

**Root Cause:** Same as above - missing column annotations

**Fix Applied:**
1. ✅ Already fixed in previous session (Booking.java has @Column annotations)
2. ✅ Enhanced logging in BookingController

---

## 🔍 How to Verify It's Working

### **Step 1: Check Backend Logs**

When you create a ride, you should see:
```
=== Creating Ride ===
Source: Mumbai
Destination: Pune
DateTime: 2025-10-02T10:00
Available Seats: 4
Price: 500.0
Driver ID: 2
Driver found: John Driver
Ride saved with ID: 5
```

When you book a ride, you should see:
```
Creating booking:
  Ride ID: 5
  Passenger ID: 1
  Seats: 2
  Passenger Name: John Passenger
  Passenger Email: passenger@test.com
  Passenger Phone: 1234567890
  Pickup Location: Near City Mall
Booking created with ID: 1
```

### **Step 2: Check H2 Console**

1. Go to: http://localhost:8080/h2-console
2. Login:
   - JDBC URL: `jdbc:h2:file:./data/rideshare-db`
   - Username: `sa`
   - Password: (leave empty)
3. Run queries:

```sql
-- Check rides
SELECT * FROM RIDES;

-- Check bookings
SELECT * FROM BOOKINGS;

-- Check users
SELECT * FROM USERS;

-- Check if data has nulls
SELECT id, source, destination, datetime, available_seats, price, driver_id 
FROM RIDES 
WHERE source IS NULL OR destination IS NULL;
```

---

## 🐛 Common Issues & Solutions

### **Issue: Rides Show NULL Values**

**Cause:** Old rides created before column mapping fix

**Solution:**
1. Delete old database files:
   ```powershell
   Remove-Item -Recurse -Force ./data
   ```
2. Restart backend (will recreate database)
3. Create NEW rides

### **Issue: Bookings Not Showing**

**Cause:** Old bookings without passenger details

**Solution:**
1. Create NEW bookings after backend restart
2. Old bookings won't have passenger details
3. Check backend logs to verify booking creation

### **Issue: Data Disappears After Restart**

**Cause:** Database URL might be wrong

**Check application.properties:**
```properties
# Should be file-based (NOT mem)
spring.datasource.url=jdbc:h2:file:./data/rideshare-db

# NOT this:
# spring.datasource.url=jdbc:h2:mem:testdb
```

---

## 🔄 Fresh Start (If Needed)

If data is completely messed up:

### **Step 1: Stop Backend**
```powershell
# Find process
netstat -ano | findstr :8080

# Kill it
taskkill /F /PID <PID>
```

### **Step 2: Delete Database**
```powershell
Remove-Item -Recurse -Force ./data
```

### **Step 3: Rebuild & Restart**
```powershell
.\mvnw.cmd clean package -DskipTests
.\mvnw.cmd spring-boot:run
```

### **Step 4: Test Fresh**
1. Register new driver
2. Post a ride
3. Register new passenger
4. Book the ride
5. Check both dashboards

---

## ✅ Testing Checklist

### **Test Ride Creation:**
- [ ] Login as driver
- [ ] Create ride with all fields
- [ ] Check backend logs (should show "Ride saved with ID: X")
- [ ] Check driver dashboard (ride should appear)
- [ ] Check passenger dashboard (ride in available rides)
- [ ] Verify in H2 console (no NULL values)

### **Test Booking Creation:**
- [ ] Login as passenger
- [ ] Book a ride
- [ ] Check backend logs (should show "Booking created with ID: X")
- [ ] Check passenger dashboard (booking appears)
- [ ] Check driver dashboard (passenger details visible)
- [ ] Verify in H2 console (all fields filled)

---

## 📊 Expected Database Schema

### **RIDES Table:**
```
id | source | destination | datetime | available_seats | price | driver_id
1  | Mumbai | Pune       | 2025... | 4              | 500.0 | 2
```

### **BOOKINGS Table:**
```
id | ride_id | passenger_id | seats_booked | passenger_name | passenger_email | passenger_phone | pickup_location | status | booking_time
1  | 1      | 1           | 2           | John Pass      | pass@test.com  | 1234567890     | City Mall      | BOOKED | 2025...
```

---

## 🎯 Quick Verification Commands

### **PowerShell:**
```powershell
# Check if database files exist
Get-ChildItem ./data

# Should show:
# rideshare-db.mv.db
# rideshare-db.trace.db (maybe)
```

### **SQL (in H2 Console):**
```sql
-- Count rides
SELECT COUNT(*) FROM RIDES;

-- Count bookings
SELECT COUNT(*) FROM BOOKINGS;

-- Check for NULL values in rides
SELECT COUNT(*) FROM RIDES WHERE source IS NULL;

-- Check for NULL values in bookings
SELECT COUNT(*) FROM BOOKINGS WHERE passenger_name IS NULL;
```

---

## 🚨 Red Flags

### **Backend Logs:**
❌ **Bad:** No logs when creating ride/booking
✅ **Good:** Detailed logs showing all fields

### **H2 Console:**
❌ **Bad:** NULL values in source, destination, passenger_name
✅ **Good:** All fields populated

### **Frontend:**
❌ **Bad:** "N/A" for passenger details
✅ **Good:** Actual passenger name, email, phone

---

## 🔧 Advanced Debugging

### **Enable SQL Logging:**
Already enabled in `application.properties`:
```properties
spring.jpa.show-sql=true
```

You'll see actual SQL queries in backend logs:
```sql
Hibernate: insert into rides (available_seats, datetime, destination, driver_id, price, source) values (?, ?, ?, ?, ?, ?)
```

### **Check Hibernate DDL:**
On startup, check logs for table creation:
```
Hibernate: create table rides (...)
Hibernate: create table bookings (...)
```

---

## ✅ Success Indicators

After fixes, you should see:

1. ✅ **Backend logs** show all field values
2. ✅ **H2 console** shows no NULL values
3. ✅ **Driver dashboard** shows passenger details
4. ✅ **Passenger dashboard** shows ride details
5. ✅ **Data persists** after backend restart

---

## 📞 Still Having Issues?

### **Check These:**
1. Backend is running on port 8080
2. Frontend is running on port 3000
3. Database files exist in `./data/` folder
4. application.properties has `file:` not `mem:`
5. You're creating NEW data (not using old data)

### **Debug Steps:**
1. Check backend console for errors
2. Check browser console (F12) for errors
3. Test endpoints directly with curl
4. Verify JWT token is valid
5. Check H2 console for actual data

---

**Backend has been rebuilt with fixes! Create NEW rides and bookings to test!** 🚀
