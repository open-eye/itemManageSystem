# WebSocket Message Schemas

**Branch**: `001-item-management` | **Date**: 2026-03-10

This document defines the WebSocket message formats for real-time multi-device synchronization.

---

## Connection

### Endpoint
```
ws://localhost:8080/ws
```

### STOMP Protocol
The system uses STOMP over WebSocket for message brokering.

### Connection Flow
1. Client connects to `/ws` endpoint
2. Client sends CONNECT frame with JWT token in headers
3. Server validates token and establishes session
4. Client subscribes to user-specific queue

---

## Authentication

### Connect Frame
```
CONNECT
accept-version:1.2
heart-beat:10000,10000
Authorization:Bearer <access_token>

^@
```

### Subscribe to User Queue
```
SUBSCRIBE
id:sub-0
destination:/user/queue/sync

^@
```

---

## Message Types

### 1. Item Created Notification

**Destination**: `/user/queue/sync`

**Direction**: Server → Client

```json
{
  "type": "ITEM_CREATED",
  "timestamp": "2026-03-10T12:00:00Z",
  "payload": {
    "id": "uuid",
    "categoryId": "uuid",
    "name": "Milk",
    "description": "2% fat",
    "quantity": 1,
    "purchaseDate": "2026-03-10",
    "expireDate": "2026-03-17",
    "imageUrl": "https://...",
    "status": "NORMAL",
    "reminderEnabled": true,
    "version": 0,
    "createdAt": "2026-03-10T12:00:00Z",
    "updatedAt": "2026-03-10T12:00:00Z"
  }
}
```

### 2. Item Updated Notification

**Destination**: `/user/queue/sync`

**Direction**: Server → Client

```json
{
  "type": "ITEM_UPDATED",
  "timestamp": "2026-03-10T12:00:00Z",
  "payload": {
    "id": "uuid",
    "categoryId": "uuid",
    "name": "Milk",
    "description": "2% fat - updated",
    "quantity": 2,
    "purchaseDate": "2026-03-10",
    "expireDate": "2026-03-17",
    "imageUrl": "https://...",
    "status": "NORMAL",
    "reminderEnabled": true,
    "version": 1,
    "createdAt": "2026-03-10T12:00:00Z",
    "updatedAt": "2026-03-10T14:00:00Z"
  },
  "previousVersion": 0
}
```

### 3. Item Deleted Notification

**Destination**: `/user/queue/sync`

**Direction**: Server → Client

```json
{
  "type": "ITEM_DELETED",
  "timestamp": "2026-03-10T12:00:00Z",
  "payload": {
    "id": "uuid"
  }
}
```

### 4. Category Created Notification

**Destination**: `/user/queue/sync`

**Direction**: Server → Client

```json
{
  "type": "CATEGORY_CREATED",
  "timestamp": "2026-03-10T12:00:00Z",
  "payload": {
    "id": "uuid",
    "name": "Food",
    "icon": "food",
    "color": "#FF5733",
    "sortOrder": 0,
    "createdAt": "2026-03-10T12:00:00Z"
  }
}
```

### 5. Category Updated Notification

**Destination**: `/user/queue/sync`

**Direction**: Server → Client

```json
{
  "type": "CATEGORY_UPDATED",
  "timestamp": "2026-03-10T12:00:00Z",
  "payload": {
    "id": "uuid",
    "name": "Food & Beverages",
    "icon": "food",
    "color": "#FF5733",
    "sortOrder": 0,
    "updatedAt": "2026-03-10T14:00:00Z"
  }
}
```

### 6. Category Deleted Notification

**Destination**: `/user/queue/sync`

**Direction**: Server → Client

```json
{
  "type": "CATEGORY_DELETED",
  "timestamp": "2026-03-10T12:00:00Z",
  "payload": {
    "id": "uuid"
  }
}
```

### 7. Reminder Notification

**Destination**: `/user/queue/sync`

**Direction**: Server → Client

```json
{
  "type": "REMINDER",
  "timestamp": "2026-03-10T06:00:00Z",
  "payload": {
    "id": "uuid",
    "itemId": "uuid",
    "itemName": "Milk",
    "expireDate": "2026-03-11",
    "daysRemaining": 1,
    "message": "Your 'Milk' will expire in 1 day"
  }
}
```

### 8. Sync Request (Client → Server)

**Destination**: `/app/sync/request`

**Direction**: Client → Server

```json
{
  "type": "SYNC_REQUEST",
  "timestamp": "2026-03-10T12:00:00Z",
  "payload": {
    "lastSyncTimestamp": "2026-03-09T12:00:00Z",
    "clientDeviceId": "device-uuid"
  }
}
```

### 9. Sync Response (Server → Client)

**Destination**: `/user/queue/sync`

**Direction**: Server → Client

```json
{
  "type": "SYNC_RESPONSE",
  "timestamp": "2026-03-10T12:00:00Z",
  "payload": {
    "items": [
      { "...item object..." },
      { "...item object..." }
    ],
    "categories": [
      { "...category object..." }
    ],
    "deletedItemIds": ["uuid1", "uuid2"],
    "deletedCategoryIds": ["uuid3"],
    "serverTimestamp": "2026-03-10T12:00:00Z"
  }
}
```

### 10. Heartbeat

**Direction**: Bidirectional

```json
{
  "type": "HEARTBEAT",
  "timestamp": "2026-03-10T12:00:00Z"
}
```

---

## Message Type Enum

| Type | Direction | Description |
|------|-----------|-------------|
| `ITEM_CREATED` | Server → Client | New item added |
| `ITEM_UPDATED` | Server → Client | Item modified |
| `ITEM_DELETED` | Server → Client | Item removed |
| `CATEGORY_CREATED` | Server → Client | New category added |
| `CATEGORY_UPDATED` | Server → Client | Category modified |
| `CATEGORY_DELETED` | Server → Client | Category removed |
| `REMINDER` | Server → Client | Expiration reminder |
| `SYNC_REQUEST` | Client → Server | Request full sync |
| `SYNC_RESPONSE` | Server → Client | Sync data response |
| `HEARTBEAT` | Bidirectional | Connection keepalive |
| `ERROR` | Server → Client | Error notification |

---

## Error Handling

### Error Message

```json
{
  "type": "ERROR",
  "timestamp": "2026-03-10T12:00:00Z",
  "payload": {
    "code": "AUTHENTICATION_FAILED",
    "message": "Invalid or expired token",
    "details": {}
  }
}
```

### Error Codes

| Code | Description |
|------|-------------|
| `AUTHENTICATION_FAILED` | Invalid or expired JWT |
| `PERMISSION_DENIED` | User not authorized for resource |
| `INVALID_MESSAGE` | Malformed message format |
| `VERSION_CONFLICT` | Optimistic lock failure |
| `INTERNAL_ERROR` | Server-side error |

---

## Reconnection Strategy

1. On disconnect, client should attempt reconnection with exponential backoff
2. Initial delay: 1s, max delay: 30s
3. On reconnect, send `SYNC_REQUEST` with `lastSyncTimestamp` to fetch missed updates
4. Server returns all changes since `lastSyncTimestamp`

---

## Redis Pub/Sub for Multi-Instance

When backend runs multiple instances:

```
Instance A receives REST API request to update item
  ↓
Instance A updates database
  ↓
Instance A publishes to Redis channel: user:{userId}:sync
  ↓
All instances (A, B, C) receive message
  ↓
Each instance forwards to connected WebSocket clients subscribed to /user/queue/sync
```

### Redis Channel Pattern
```
user:{userId}:sync
```

### Redis Message Format
```json
{
  "userId": "uuid",
  "message": { "...websocket message object..." }
}
```

---

## Client Implementation Notes

### Web (React)
```typescript
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

const client = new Client({
  webSocketFactory: () => new SockJS('/ws'),
  connectHeaders: {
    Authorization: `Bearer ${accessToken}`
  },
  onConnect: () => {
    client.subscribe('/user/queue/sync', (message) => {
      const data = JSON.parse(message.body);
      handleSyncMessage(data);
    });
  }
});

client.activate();
```

### Mobile (Uni-app)
```typescript
// Use uni.connectSocket for WebSocket
// Implement STOMP protocol manually or use a compatible library
```

---

## Performance Considerations

1. **Message Batching**: For bulk operations, server sends batched updates
2. **Delta Sync**: Only send changed data, not full objects
3. **Connection Pooling**: Single WebSocket connection per client
4. **Heartbeat**: 10-second heartbeat interval for connection health
