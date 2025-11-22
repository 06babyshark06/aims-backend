# 📡 AIMS Backend API Documentation for Frontend

## 🔗 Base URL
```
http://localhost:8080/api
```

---

## 🔐 Authentication APIs

### 1. Register User
```
POST /auth/register
```
**Request Body:**
```json
{
  "username": "string (3-50 chars, required)",
  "email": "string (valid email, required)",
  "password": "string (min 6 chars, required)",
  "fullName": "string (optional)",
  "phoneNumber": "string (optional)"
}
```
**Response:**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "id": 1,
    "username": "testuser",
    "email": "test@example.com",
    "fullName": "Test User",
    "phoneNumber": "0123456789",
    "roles": ["ROLE_CUSTOMER"],
    "status": "ACTIVE"
  },
  "timestamp": "2024-11-22T10:30:00"
}
```

### 2. Login
```
POST /auth/login
```
**Request Body:**
```json
{
  "username": "string (required)",
  "password": "string (required)"
}
```
**Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "type": "Bearer",
    "user": {
      "id": 1,
      "username": "testuser",
      "email": "test@example.com",
      "fullName": "Test User",
      "roles": ["ROLE_CUSTOMER"]
    }
  },
  "timestamp": "2024-11-22T10:30:00"
}
```

**Usage in Frontend:**
```javascript
// Save token
localStorage.setItem('token', response.data.token);

// Use in subsequent requests
headers: {
  'Authorization': `Bearer ${token}`
}
```

---

## 📦 Product APIs

### 3. Get Random Products
```
GET /products/random?count=20
```
**Auth:** Not required  
**Query Params:**
- `count` (optional, default: 20) - Number of products

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "barcode": "BOOK001",
      "title": "Clean Code",
      "category": "Programming",
      "description": "A Handbook of Agile Software Craftsmanship",
      "isNew": true,
      "currentPrice": 350000,
      "originalValue": 400000,
      "quantity": 50,
      "status": "ACTIVE",
      "productType": "book",
      "createdAt": "2024-11-22T10:00:00",
      "createdBy": "admin"
    }
  ],
  "timestamp": "2024-11-22T10:30:00"
}
```

### 4. Search Products
```
GET /products/search
```
**Auth:** Not required  
**Query Params:**
- `keyword` (optional) - Search in title/category
- `category` (optional) - Filter by category
- `minPrice` (optional) - Minimum price
- `maxPrice` (optional) - Maximum price
- `page` (optional, default: 0) - Page number
- `size` (optional, default: 20) - Items per page
- `sortBy` (optional, default: "title") - Sort field
- `sortDirection` (optional, default: "ASC") - ASC or DESC

**Example:**
```
/products/search?keyword=book&minPrice=100000&maxPrice=500000&page=0&size=10
```

**Response:**
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 1,
        "title": "Clean Code",
        "currentPrice": 350000,
        "quantity": 50
      }
    ],
    "totalElements": 100,
    "totalPages": 10,
    "size": 10,
    "number": 0
  }
}
```

### 5. Get Product by ID
```
GET /products/{id}
```
**Auth:** Not required

**Response:**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "barcode": "BOOK001",
    "title": "Clean Code",
    "category": "Programming",
    "description": "...",
    "currentPrice": 350000,
    "originalValue": 400000,
    "quantity": 50,
    "height": 23.5,
    "width": 15.5,
    "length": 2.0,
    "weight": 0.8,
    "productType": "book"
  }
}
```

### 6. Create Product (Admin/Manager only)
```
POST /products
```
**Auth:** Required (Admin/Product Manager)  
**Headers:** `Authorization: Bearer {token}`

**Request Body:**
```json
{
  "barcode": "BOOK002",
  "title": "Design Patterns",
  "category": "Programming",
  "description": "Elements of Reusable Object-Oriented Software",
  "isNew": true,
  "height": 24.0,
  "width": 16.0,
  "length": 2.5,
  "weight": 0.9,
  "originalValue": 450000,
  "currentPrice": 400000,
  "quantity": 30,
  "productType": "book"
}
```

### 7. Update Product (Admin/Manager only)
```
PUT /products/{id}
```
**Auth:** Required (Admin/Product Manager)

### 8. Delete Product (Admin/Manager only)
```
DELETE /products/{id}
```
**Auth:** Required (Admin/Product Manager)

### 9. Bulk Delete Products (Admin/Manager only)
```
DELETE /products/bulk
```
**Auth:** Required (Admin/Product Manager)  
**Request Body:**
```json
[1, 2, 3, 4, 5]
```

### 10. Adjust Stock (Admin/Manager only)
```
POST /products/adjust-stock
```
**Auth:** Required  
**Request Body:**
```json
{
  "productId": 1,
  "adjustmentQuantity": 10,
  "reason": "Restocking"
}
```

---

## 🛒 Cart APIs

### 11. Get Cart
```
GET /cart
```
**Auth:** Optional (works for both guest and logged-in users)

**Response:**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "items": [
      {
        "id": 1,
        "productId": 1,
        "productTitle": "Clean Code",
        "productType": "book",
        "quantity": 2,
        "price": 350000,
        "subtotal": 700000,
        "availableStock": 50,
        "shortage": 0,
        "available": true
      }
    ],
    "subtotal": 700000,
    "totalWithVAT": 770000,
    "totalWeight": 1.6,
    "totalItems": 1
  }
}
```

### 12. Add to Cart
```
POST /cart/items
```
**Auth:** Optional

**Request Body:**
```json
{
  "productId": 1,
  "quantity": 2
}
```

**Response:** Returns updated cart (same structure as Get Cart)

### 13. Update Cart Item
```
PUT /cart/items/{productId}
```
**Auth:** Optional

**Request Body:**
```json
{
  "quantity": 3
}
```

### 14. Remove from Cart
```
DELETE /cart/items/{productId}
```
**Auth:** Optional

### 15. Clear Cart
```
DELETE /cart
```
**Auth:** Optional

### 16. Validate Cart Stock
```
GET /cart/validate
```
**Auth:** Optional  
**Use:** Before checkout to verify stock availability

---

## 📦 Order APIs

### 17. Calculate Shipping & Invoice
```
POST /orders/calculate-shipping
```
**Auth:** Optional

**Request Body:**
```json
{
  "customerName": "Nguyen Van A",
  "customerEmail": "nguyenvana@example.com",
  "customerPhone": "0123456789",
  "shippingAddress": "123 Le Loi Street, District 1",
  "shippingCity": "Ho Chi Minh"
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "items": [
      {
        "productTitle": "Clean Code",
        "quantity": 2,
        "price": 350000,
        "subtotal": 700000
      }
    ],
    "subtotal": 700000,
    "vatAmount": 70000,
    "totalWithVAT": 770000,
    "shippingFee": 22000,
    "totalAmount": 792000,
    "deliveryInfo": {
      "customerName": "Nguyen Van A",
      "shippingCity": "Ho Chi Minh"
    }
  }
}
```

### 18. Place Order
```
POST /orders
```
**Auth:** Optional

**Request Body:**
```json
{
  "deliveryInfo": {
    "customerName": "Nguyen Van A",
    "customerEmail": "nguyenvana@example.com",
    "customerPhone": "0123456789",
    "shippingAddress": "123 Le Loi Street, District 1",
    "shippingCity": "Ho Chi Minh"
  },
  "paymentMethod": "QR_CODE"
}
```

**Payment Methods:**
- `QR_CODE` - VietQR
- `PAYPAL` - PayPal
- `COD` - Cash on Delivery

**Response:**
```json
{
  "success": true,
  "message": "Order placed successfully",
  "data": {
    "id": 1,
    "orderNumber": "ORD-20241122-001",
    "customerName": "Nguyen Van A",
    "customerEmail": "nguyenvana@example.com",
    "items": [...],
    "subtotal": 700000,
    "vatAmount": 70000,
    "shippingFee": 22000,
    "totalAmount": 792000,
    "status": "PENDING",
    "paymentMethod": "QR_CODE",
    "createdAt": "2024-11-22T10:30:00"
  }
}
```

### 19. Get Order by ID
```
GET /orders/{id}
```
**Auth:** Optional

### 20. Confirm Order (After Payment)
```
POST /orders/{id}/confirm
```
**Auth:** Optional

**Request Body:**
```json
{
  "confirmed": true,
  "transactionId": "TXN-1732265400-1234"
}
```

### 21. Get My Orders (Logged-in users)
```
GET /orders/my-orders?page=0&size=10
```
**Auth:** Required

### 22. Get Pending Orders (Admin/Manager)
```
GET /orders/pending?page=0&size=30
```
**Auth:** Required (Admin/Product Manager)

### 23. Approve Order (Admin/Manager)
```
PUT /orders/{id}/approve
```
**Auth:** Required (Admin/Product Manager)

### 24. Reject Order (Admin/Manager)
```
PUT /orders/{id}/reject
```
**Auth:** Required (Admin/Product Manager)

**Request Body:**
```json
{
  "rejectionReason": "Out of stock"
}
```

---

## 💳 Payment APIs

### 25. Create Payment
```
POST /payment/create
```
**Auth:** Optional

**Request Body:**
```json
{
  "orderId": 1,
  "paymentMethod": "QR_CODE",
  "amount": 792000
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "orderId": 1,
    "transactionId": "TXN-1732265400-1234",
    "paymentMethod": "QR_CODE",
    "amount": 792000,
    "status": "PENDING"
  }
}
```

### 26. Generate VietQR Code
```
POST /payment/vietqr/generate
```
**Request Body:**
```json
{
  "orderId": 1,
  "amount": 792000,
  "paymentMethod": "QR_CODE"
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "transactionId": "TXN-1732265400-1234",
    "qrCodeUrl": "https://...",
    "amount": 792000,
    "status": "PENDING"
  }
}
```

### 27. VietQR Callback (Webhook)
```
POST /payment/vietqr/callback
```
**Note:** This is called by VietQR service, not frontend

### 28. Create PayPal Order
```
POST /payment/paypal/create
```
**Request Body:**
```json
{
  "orderId": 1,
  "amount": 792000,
  "paymentMethod": "PAYPAL"
}
```

### 29. Execute PayPal Payment
```
POST /payment/paypal/execute?paymentId=xxx&payerId=xxx
```

### 30. Get Payment by Transaction ID
```
GET /payment/transaction/{transactionId}
```

### 31. Get Payment by Order ID
```
GET /payment/order/{orderId}
```

### 32. Refund Payment
```
POST /payment/refund?transactionId=xxx&refundTransactionId=xxx
```
**Auth:** Required (Admin)

---

## 👤 User Management APIs (Admin Only)

### 33. Get All Users
```
GET /users?page=0&size=20
```
**Auth:** Required (Admin)

### 34. Get User by ID
```
GET /users/{id}
```
**Auth:** Required (Admin)

### 35. Create User
```
POST /users?roles=ROLE_ADMIN
```
**Auth:** Required (Admin)

**Request Body:** Same as register

### 36. Update User
```
PUT /users/{id}
```
**Auth:** Required (Admin)

**Request Body:**
```json
{
  "fullName": "Updated Name",
  "phoneNumber": "0987654321",
  "roles": ["ROLE_CUSTOMER", "ROLE_PRODUCT_MANAGER"]
}
```

### 37. Delete User
```
DELETE /users/{id}
```
**Auth:** Required (Admin)

### 38. Block User
```
PUT /users/{id}/block
```
**Auth:** Required (Admin)

### 39. Unblock User
```
PUT /users/{id}/unblock
```
**Auth:** Required (Admin)

### 40. Reset User Password (Admin)
```
PUT /users/{id}/reset-password
```
**Auth:** Required (Admin)

**Request Body:**
```json
{
  "newPassword": "newpassword123"
}
```

### 41. Change Own Password
```
PUT /users/change-password
```
**Auth:** Required

**Request Body:**
```json
{
  "currentPassword": "oldpassword",
  "newPassword": "newpassword123"
}
```

---

## 📊 API Summary

| Category | Endpoint Count | Auth Required |
|----------|----------------|---------------|
| Authentication | 2 | No |
| Products | 8 | Mixed |
| Cart | 6 | Optional |
| Orders | 8 | Mixed |
| Payment | 8 | Optional |
| Users | 9 | Admin only |
| **TOTAL** | **41 APIs** | - |

---

## 🔑 Authentication Flow

### For Guest Users (No Login):
```javascript
// 1. Browse products
GET /products/random
GET /products/search

// 2. Add to cart (session-based)
POST /cart/items

// 3. Checkout
POST /orders/calculate-shipping
POST /orders

// 4. Payment
POST /payment/create
```

### For Logged-in Users:
```javascript
// 1. Login
POST /auth/login
// Save token

// 2. All guest features + 
GET /orders/my-orders (view order history)
PUT /users/change-password
```

### For Admin/Product Manager:
```javascript
// All customer features +
POST /products (create)
PUT /products/{id} (update)
DELETE /products/{id} (delete)
GET /orders/pending
PUT /orders/{id}/approve
PUT /orders/{id}/reject
GET /users (admin only)
```

---

## 📱 Frontend Integration Examples

### React/Vue Example:

```javascript
// 1. Setup axios instance
import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json'
  }
});

// 2. Add token interceptor
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// 3. API calls
// Login
const login = async (username, password) => {
  const response = await api.post('/auth/login', { username, password });
  localStorage.setItem('token', response.data.data.token);
  return response.data;
};

// Get products
const getProducts = async (page = 0, size = 20) => {
  const response = await api.get(`/products/search?page=${page}&size=${size}`);
  return response.data.data;
};

// Add to cart
const addToCart = async (productId, quantity) => {
  const response = await api.post('/cart/items', { productId, quantity });
  return response.data.data;
};

// Place order
const placeOrder = async (deliveryInfo, paymentMethod) => {
  const response = await api.post('/orders', {
    deliveryInfo,
    paymentMethod
  });
  return response.data.data;
};
```

---

## 🚨 Error Handling

All APIs return errors in this format:

```json
{
  "success": false,
  "message": "Error message here",
  "data": null,
  "timestamp": "2024-11-22T10:30:00"
}
```

**Common HTTP Status Codes:**
- `200` - Success
- `201` - Created
- `400` - Bad Request (validation error)
- `401` - Unauthorized (no/invalid token)
- `403` - Forbidden (insufficient permissions)
- `404` - Not Found
- `409` - Conflict (duplicate resource)
- `500` - Internal Server Error

---

## 📝 Notes for Frontend Developers

### Cart Session Handling:
- Guest users: Cart stored by session ID (cookie)
- Logged-in users: Cart stored by user ID
- When user logs in, merge guest cart with user cart

### Payment Flow:
1. Calculate shipping → Get total amount
2. Place order → Get order ID
3. Create payment → Get transaction ID
4. Redirect to payment gateway (VietQR/PayPal)
5. Callback → Confirm order
6. Show success page

### File Upload (Future):
If you need to add product images:
```javascript
POST /products/{id}/upload-image
Content-Type: multipart/form-data

FormData: {
  image: File
}
```

---

## 🎯 Testing with Postman

Import this collection:
```json
{
  "info": {
    "name": "AIMS Backend API",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Auth",
      "item": [
        {
          "name": "Register",
          "request": {
            "method": "POST",
            "url": "{{baseUrl}}/auth/register",
            "body": {
              "mode": "raw",
              "raw": "{\n  \"username\": \"testuser\",\n  \"email\": \"test@test.com\",\n  \"password\": \"password123\"\n}"
            }
          }
        }
      ]
    }
  ],
  "variable": [
    {
      "key": "baseUrl",
      "value": "http://localhost:8080/api"
    }
  ]
}
```

---

**🎉 Total: 41 API Endpoints ready to use!**

Download full project and start coding your frontend! 🚀