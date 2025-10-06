# 🔥 Real-Time Updates with WebSockets - Complete Guide

## ✅ What Was Built

Your ShareWay app now has **complete real-time functionality** using WebSockets!

### **Backend Components Created:**

1. ✅ **WebSocketConfig.java** - WebSocket configuration
2. ✅ **Notification.java** - Notification entity
3. ✅ **DriverLocation.java** - Location tracking model
4. ✅ **ChatMessage.java** - Chat message entity
5. ✅ **RealtimeNotificationService.java** - Notification service
6. ✅ **LocationTrackingService.java** - GPS tracking service
7. ✅ **ChatService.java** - Real-time chat service
8. ✅ **RealtimeController.java** - WebSocket & REST endpoints
9. ✅ **SecurityConfig.java** - Updated for WebSocket access

---

## 🎯 Features Implemented

### **1. Real-Time Notifications 📧**
- Driver accepts booking → Passenger notified instantly
- Ride started → Both notified
- Payment success → User notified
- Ride completed → Both notified

### **2. Live Driver Location Tracking 📍**
- Driver's GPS updates every 3-5 seconds
- Passenger sees driver moving on map in real-time
- Distance calculation (driver nearby alerts)
- Online/offline status tracking

### **3. Real-Time Chat 💬**
- Passenger ↔ Driver messaging
- Instant message delivery
- Read receipts
- Message history

### **4. Booking Status Updates 🚗**
- Status changes broadcast instantly
- No page refresh needed
- All parties updated simultaneously

---

## 🔌 WebSocket Architecture

### **Connection Flow:**

```
CLIENT                          SERVER
  |                               |
  |-- Connect to /ws ------------>|
  |<-- Connection Established ----|
  |                               |
  |-- Subscribe to topics ------->|
  |   /user/queue/notifications   |
  |   /topic/driver-location/123  |
  |   /topic/chat/456             |
  |                               |
  |<-- Real-time updates ---------|
  |    (automatic push)           |
```

### **Topics & Queues:**

| Destination | Type | Purpose |
|-------------|------|---------|
| `/user/queue/notifications` | Private | User-specific notifications |
| `/topic/driver-location/{driverId}` | Public | Driver GPS updates |
| `/topic/booking-location/{bookingId}` | Public | Booking-specific location |
| `/topic/chat/{bookingId}` | Public | Chat messages for booking |
| `/topic/driver-status/{driverId}` | Public | Driver online/offline |

---

## 📡 API Endpoints

### **REST Endpoints:**

#### **Notifications:**
```
GET    /api/realtime/notifications/{userId}
GET    /api/realtime/notifications/{userId}/unread-count
PUT    /api/realtime/notifications/{notificationId}/read
PUT    /api/realtime/notifications/{userId}/read-all
```

#### **Location Tracking:**
```
POST   /api/realtime/location/update
GET    /api/realtime/location/{driverId}
POST   /api/realtime/driver/status
```

#### **Chat:**
```
POST   /api/realtime/chat/send
GET    /api/realtime/chat/{bookingId}
PUT    /api/realtime/chat/{bookingId}/read
GET    /api/realtime/chat/{bookingId}/unread-count
```

### **WebSocket Endpoints:**

```
CONNECT: /ws (with SockJS fallback)

SEND TO:
  /app/location/update    - Update driver location
  /app/chat/send          - Send chat message
  /app/connect            - User connection
  /app/disconnect         - User disconnection

SUBSCRIBE TO:
  /user/queue/notifications           - Personal notifications
  /topic/driver-location/{driverId}   - Driver GPS
  /topic/booking-location/{bookingId} - Booking location
  /topic/chat/{bookingId}             - Chat messages
  /topic/driver-status/{driverId}     - Driver status
```

---

## 🧪 Testing with Postman

### **1. Update Driver Location:**
```
POST http://localhost:8080/api/realtime/location/update
Content-Type: application/json

{
  "driverId": 1,
  "latitude": 17.4445,
  "longitude": 78.3785,
  "speed": 45.5,
  "heading": 90.0
}

Response:
{
  "success": true,
  "message": "Location updated"
}
```

### **2. Send Chat Message:**
```
POST http://localhost:8080/api/realtime/chat/send
Content-Type: application/json

{
  "bookingId": 1,
  "senderId": 2,
  "senderType": "PASSENGER",
  "message": "I'm at Gate 5"
}

Response:
{
  "id": 1,
  "bookingId": 1,
  "senderId": 2,
  "senderType": "PASSENGER",
  "message": "I'm at Gate 5",
  "isRead": false,
  "createdAt": "2024-10-05T21:30:00"
}
```

### **3. Get Notifications:**
```
GET http://localhost:8080/api/realtime/notifications/1

Response:
[
  {
    "id": 1,
    "userId": 1,
    "type": "BOOKING_ACCEPTED",
    "title": "Driver Found! 🎉",
    "message": "Suresh accepted your ride request",
    "bookingId": 1,
    "isRead": false,
    "createdAt": "2024-10-05T21:25:00"
  }
]
```

---

## 💻 Frontend Integration

### **Step 1: Install Dependencies**

```bash
cd frontend
npm install sockjs-client @stomp/stompjs
```

### **Step 2: Create WebSocket Service**

Create `src/services/WebSocketService.js`:

```javascript
import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';

class WebSocketService {
  constructor() {
    this.client = null;
    this.connected = false;
    this.subscriptions = {};
  }

  connect(userId, userType, onConnect) {
    const socket = new SockJS('http://localhost:8080/ws');
    
    this.client = new Client({
      webSocketFactory: () => socket,
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
      
      onConnect: () => {
        console.log('✅ WebSocket Connected');
        this.connected = true;
        
        // Send connection message
        this.client.publish({
          destination: '/app/connect',
          body: JSON.stringify({ userId, userType })
        });
        
        if (onConnect) onConnect();
      },
      
      onDisconnect: () => {
        console.log('❌ WebSocket Disconnected');
        this.connected = false;
      },
      
      onStompError: (frame) => {
        console.error('WebSocket Error:', frame);
      }
    });

    this.client.activate();
  }

  disconnect(userId, userType) {
    if (this.client && this.connected) {
      // Send disconnection message
      this.client.publish({
        destination: '/app/disconnect',
        body: JSON.stringify({ userId, userType })
      });
      
      this.client.deactivate();
    }
  }

  // Subscribe to personal notifications
  subscribeToNotifications(userId, callback) {
    if (!this.client || !this.connected) return;
    
    const subscription = this.client.subscribe(
      `/user/${userId}/queue/notifications`,
      (message) => {
        const notification = JSON.parse(message.body);
        callback(notification);
      }
    );
    
    this.subscriptions['notifications'] = subscription;
  }

  // Subscribe to driver location
  subscribeToDriverLocation(driverId, callback) {
    if (!this.client || !this.connected) return;
    
    const subscription = this.client.subscribe(
      `/topic/driver-location/${driverId}`,
      (message) => {
        const location = JSON.parse(message.body);
        callback(location);
      }
    );
    
    this.subscriptions[`driver-${driverId}`] = subscription;
  }

  // Subscribe to booking location
  subscribeToBookingLocation(bookingId, callback) {
    if (!this.client || !this.connected) return;
    
    const subscription = this.client.subscribe(
      `/topic/booking-location/${bookingId}`,
      (message) => {
        const location = JSON.parse(message.body);
        callback(location);
      }
    );
    
    this.subscriptions[`booking-${bookingId}`] = subscription;
  }

  // Subscribe to chat
  subscribeToChat(bookingId, callback) {
    if (!this.client || !this.connected) return;
    
    const subscription = this.client.subscribe(
      `/topic/chat/${bookingId}`,
      (message) => {
        const chatMessage = JSON.parse(message.body);
        callback(chatMessage);
      }
    );
    
    this.subscriptions[`chat-${bookingId}`] = subscription;
  }

  // Send location update
  sendLocationUpdate(driverId, latitude, longitude, bookingId = null) {
    if (!this.client || !this.connected) return;
    
    const data = {
      driverId,
      latitude,
      longitude,
      timestamp: new Date().toISOString()
    };
    
    if (bookingId) {
      data.bookingId = bookingId;
    }
    
    this.client.publish({
      destination: '/app/location/update',
      body: JSON.stringify(data)
    });
  }

  // Send chat message
  sendChatMessage(bookingId, senderId, senderType, message) {
    if (!this.client || !this.connected) return;
    
    this.client.publish({
      destination: '/app/chat/send',
      body: JSON.stringify({
        bookingId,
        senderId,
        senderType,
        message
      })
    });
  }

  // Unsubscribe from topic
  unsubscribe(key) {
    if (this.subscriptions[key]) {
      this.subscriptions[key].unsubscribe();
      delete this.subscriptions[key];
    }
  }

  // Unsubscribe from all
  unsubscribeAll() {
    Object.keys(this.subscriptions).forEach(key => {
      this.unsubscribe(key);
    });
  }
}

export default new WebSocketService();
```

### **Step 3: Use in Components**

**Example: Passenger Dashboard with Real-Time Notifications**

```javascript
import React, { useEffect, useState } from 'react';
import WebSocketService from '../services/WebSocketService';
import { toast } from 'react-toastify';

const PassengerDashboard = () => {
  const [notifications, setNotifications] = useState([]);
  const userId = localStorage.getItem('userId');

  useEffect(() => {
    // Connect to WebSocket
    WebSocketService.connect(userId, 'PASSENGER', () => {
      console.log('Connected to real-time updates!');
      
      // Subscribe to notifications
      WebSocketService.subscribeToNotifications(userId, (notification) => {
        console.log('New notification:', notification);
        
        // Show toast
        toast.info(notification.title + ': ' + notification.message);
        
        // Add to list
        setNotifications(prev => [notification, ...prev]);
        
        // Play sound
        new Audio('/notification.mp3').play();
      });
    });

    // Cleanup on unmount
    return () => {
      WebSocketService.disconnect(userId, 'PASSENGER');
    };
  }, [userId]);

  return (
    <div>
      <h2>Your Notifications</h2>
      {notifications.map(notif => (
        <div key={notif.id} className="notification">
          <h4>{notif.title}</h4>
          <p>{notif.message}</p>
        </div>
      ))}
    </div>
  );
};
```

**Example: Live Driver Tracking on Map**

```javascript
import React, { useEffect, useState } from 'react';
import WebSocketService from '../services/WebSocketService';
import { MapContainer, TileLayer, Marker, Popup } from 'react-leaflet';

const LiveTracking = ({ bookingId, driverId }) => {
  const [driverLocation, setDriverLocation] = useState(null);

  useEffect(() => {
    // Subscribe to driver location updates
    WebSocketService.subscribeToBookingLocation(bookingId, (location) => {
      console.log('Driver moved:', location);
      setDriverLocation({
        lat: location.latitude,
        lng: location.longitude
      });
    });

    return () => {
      WebSocketService.unsubscribe(`booking-${bookingId}`);
    };
  }, [bookingId]);

  return (
    <MapContainer center={[17.4445, 78.3785]} zoom={13}>
      <TileLayer url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png" />
      
      {driverLocation && (
        <Marker position={[driverLocation.lat, driverLocation.lng]}>
          <Popup>Driver is here!</Popup>
        </Marker>
      )}
    </MapContainer>
  );
};
```

**Example: Real-Time Chat**

```javascript
import React, { useEffect, useState } from 'react';
import WebSocketService from '../services/WebSocketService';

const ChatWindow = ({ bookingId, userId, userType }) => {
  const [messages, setMessages] = useState([]);
  const [newMessage, setNewMessage] = useState('');

  useEffect(() => {
    // Subscribe to chat messages
    WebSocketService.subscribeToChat(bookingId, (message) => {
      console.log('New message:', message);
      setMessages(prev => [...prev, message]);
    });

    return () => {
      WebSocketService.unsubscribe(`chat-${bookingId}`);
    };
  }, [bookingId]);

  const sendMessage = () => {
    if (!newMessage.trim()) return;
    
    WebSocketService.sendChatMessage(
      bookingId,
      userId,
      userType,
      newMessage
    );
    
    setNewMessage('');
  };

  return (
    <div className="chat-window">
      <div className="messages">
        {messages.map(msg => (
          <div key={msg.id} className={`message ${msg.senderType}`}>
            <p>{msg.message}</p>
            <small>{new Date(msg.timestamp).toLocaleTimeString()}</small>
          </div>
        ))}
      </div>
      
      <div className="input-area">
        <input
          value={newMessage}
          onChange={(e) => setNewMessage(e.target.value)}
          onKeyPress={(e) => e.key === 'Enter' && sendMessage()}
          placeholder="Type a message..."
        />
        <button onClick={sendMessage}>Send</button>
      </div>
    </div>
  );
};
```

---

## 🔄 Complete User Flow Examples

### **Flow 1: Passenger Books Ride**

```
1. Passenger creates booking
   ↓
2. Backend sends notification to driver
   WebSocket: /user/{driverId}/queue/notifications
   ↓
3. Driver's phone shows: "New Ride Request! 🚗"
   ↓
4. Driver accepts
   ↓
5. Backend sends notification to passenger
   WebSocket: /user/{passengerId}/queue/notifications
   ↓
6. Passenger's phone shows: "Driver Found! 🎉"
```

### **Flow 2: Live Tracking During Ride**

```
1. Driver starts ride
   ↓
2. Driver's app sends GPS every 3 seconds
   POST /api/realtime/location/update
   ↓
3. Backend broadcasts to WebSocket
   Topic: /topic/booking-location/{bookingId}
   ↓
4. Passenger's map updates automatically
   Driver marker moves in real-time
```

### **Flow 3: Real-Time Chat**

```
1. Passenger types: "I'm at Gate 5"
   ↓
2. Frontend sends via WebSocket
   /app/chat/send
   ↓
3. Backend broadcasts to chat topic
   /topic/chat/{bookingId}
   ↓
4. Driver receives message instantly
   Shows in chat window
```

---

## 🎨 UI Components to Build

### **1. Notification Bell Icon**
- Shows unread count badge
- Dropdown with recent notifications
- Click to mark as read
- Real-time updates

### **2. Live Map Component**
- Driver marker with car icon
- Passenger marker with person icon
- Animated movement
- ETA calculation

### **3. Chat Interface**
- Message bubbles (left/right)
- Timestamp on each message
- Typing indicator
- Unread count badge

### **4. Driver Status Indicator**
- Green dot = Online
- Gray dot = Offline
- Updates in real-time

---

## 🚀 Next Steps

1. **Build Frontend Components** (I can help with this!)
2. **Test Real-Time Features**
3. **Add Sound Notifications**
4. **Implement Push Notifications** (for background)
5. **Add Typing Indicators**
6. **Build Admin Dashboard** (monitor all real-time activity)

---

## ✅ Summary

**Backend Complete! ✨**

You now have:
- ✅ WebSocket server configured
- ✅ Real-time notifications
- ✅ Live GPS tracking
- ✅ Real-time chat
- ✅ REST APIs for all features
- ✅ Database models
- ✅ Security configured

**Ready for frontend integration!** 🎉

---

**Need help building the frontend components? Just ask!** 😊
