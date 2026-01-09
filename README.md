🟢 COLLECTION 1 — AUTHENTICATION (PUBLIC)
1️⃣ Register USER

POST

{{BASE_URL}}/api/auth/register


Body (JSON)

{
  "username": "user1",
  "password": "password123"
}


✅ Expected

{
  "message": "User registered successfully"
}

2️⃣ Login USER

POST

{{BASE_URL}}/api/auth/login

{
  "username": "user1",
  "password": "password123"
}


✅ Response

{
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}


➡️ Save token:

USER_TOKEN = <token>

3️⃣ Login ADMIN

POST

{{BASE_URL}}/api/auth/login

{
  "username": "admin",
  "password": "admin123"
}


➡️ Save:

ADMIN_TOKEN = <token>

🟢 COLLECTION 2 — CATEGORY (ADMIN)
4️⃣ Create Category

POST

{{BASE_URL}}/api/admin/categories


Headers

Authorization: Bearer {{ADMIN_TOKEN}}

{
  "name": "Electronics"
}

5️⃣ Enable / Disable Category

PUT

{{BASE_URL}}/api/admin/categories/1?active=true

🟢 COLLECTION 3 — PRODUCT (ADMIN)
6️⃣ Create Product

POST

{{BASE_URL}}/api/admin/products


Headers

Authorization: Bearer {{ADMIN_TOKEN}}

{
  "name": "iPhone 15",
  "description": "Apple smartphone",
  "price": 79999,
  "stock": 10,
  "categoryId": 1
}

7️⃣ Update Product Status

PUT

{{BASE_URL}}/api/admin/products/1?status=ACTIVE

🟢 COLLECTION 4 — PRODUCT BROWSING (PUBLIC)
8️⃣ Get Products (Pagination)

GET

{{BASE_URL}}/api/products?page=0&size=5&sortBy=price&direction=asc

9️⃣ Filter Products by Category

GET

{{BASE_URL}}/api/products?categoryId=1&page=0&size=5

🟢 COLLECTION 5 — CART (USER)
🔟 Add Product to Cart

POST

{{BASE_URL}}/api/cart/add


Headers

Authorization: Bearer {{USER_TOKEN}}

{
  "productId": 1,
  "quantity": 2
}

1️⃣1️⃣ View Cart

GET

{{BASE_URL}}/api/cart


Headers

Authorization: Bearer {{USER_TOKEN}}

1️⃣2️⃣ Remove Item from Cart

DELETE

{{BASE_URL}}/api/cart/remove/1

🟢 COLLECTION 6 — ORDER (USER)
1️⃣3️⃣ Place Order

POST

{{BASE_URL}}/api/orders


Headers

Authorization: Bearer {{USER_TOKEN}}


✅ Response

{
  "orderId": 1,
  "status": "CREATED",
  "totalAmount": 159998,
  "items": [...]
}

1️⃣4️⃣ Get My Orders (NON-PAGED)

GET

{{BASE_URL}}/api/orders

1️⃣5️⃣ Get My Orders (PAGED)

GET

{{BASE_URL}}/api/orders/paged?page=0&size=5

🟢 COLLECTION 7 — PAYMENT (USER)
1️⃣6️⃣ Make Payment (SIMULATION)

POST

{{BASE_URL}}/api/payments


Headers

Authorization: Bearer {{USER_TOKEN}}

{
  "orderId": 1
}


✅ Success

{
  "status": "SUCCESS",
  "paymentRef": "uuid-value",
  "message": "Payment success"
}


Order status → PAID

🟢 COLLECTION 8 — ORDER LIFECYCLE (USER)
1️⃣7️⃣ Cancel Order (Before Shipping)

PUT

{{BASE_URL}}/api/orders/1/cancel


Allowed only if status = CREATED / PAID

1️⃣8️⃣ Return Order (After Delivery)

PUT

{{BASE_URL}}/api/orders/1/return


Allowed only if status = DELIVERED

🟢 COLLECTION 9 — ORDER STATUS (ADMIN)
1️⃣9️⃣ Update Order Status

PUT

{{BASE_URL}}/api/admin/orders/1/status


Headers

Authorization: Bearer {{ADMIN_TOKEN}}

{
  "status": "SHIPPED"
}

🟢 COLLECTION 🔟 — SECURITY TESTS (VERY IMPORTANT)
2️⃣0️⃣ USER tries ADMIN API (FAIL)

POST

{{BASE_URL}}/api/admin/products


Headers

Authorization: Bearer {{USER_TOKEN}}


❌ Expected: 403 Forbidden

2️⃣1️⃣ No Token Access (FAIL)

GET

{{BASE_URL}}/api/orders


❌ Expected: 401 Unauthorized

✅ FINAL VALIDATION CHECKLIST

If ALL pass:

✔ JWT works
✔ Role-based security enforced
✔ Admin APIs protected
✔ Cart → Order flow correct
✔ Stock handled properly
✔ Payment simulation works
✔ Order cancellation / return rules enforced
✔ Pagination works
✔ No data leaks
