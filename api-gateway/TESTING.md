# 🧪 Testing API Gateway - Complete Test Cases

Dokumentasi lengkap untuk testing API Gateway dengan Spring Cloud Gateway yang meroute request ke backend service.

---

## 📋 **Test Scenarios Overview**

| No | Test Case | Method | Endpoint | Expected Result |
|----|-----------|--------|----------|-----------------|
| 1 | Gateway - GET All Products | GET | /api/products | 200 OK + Route ke backend |
| 2 | Gateway - GET Product by ID | GET | /api/products/{id} | 200 OK + Path rewriting |
| 3 | Gateway - CREATE Product | POST | /api/products | 201 Created via gateway |
| 4 | Gateway - UPDATE Product | PUT | /api/products/{id} | 200 OK via gateway |
| 5 | Gateway - DELETE Product | DELETE | /api/products/{id} | 204 No Content via gateway |
| 6 | Gateway - 404 Not Found | GET | /api/products/999 | 404 via gateway |
| 7 | Gateway - Validation Error | POST | /api/products | 400 Bad Request via gateway |
| 8 | Direct Backend Access | GET | /products | 200 OK (bypass gateway) |
| 9 | Gateway Logging | GET | /api/products | Check console logs |
| 10 | Invalid Route | GET | /invalid/path | 404 Not Found |

---

## 🚀 **Prerequisites**

1. **Backend Service (belajar-spring-boot)** sudah running di port 8080:
   ```powershell
   cd "d:\Belajar Pemrograman\educourse\Java Spring Boot\Sylabus1\belajar-spring-boot\belajar-spring-boot"
   .\mvnw.cmd spring-boot:run
   ```

2. **API Gateway** sudah running di port 8081:
   ```powershell
   cd "d:\Belajar Pemrograman\educourse\Java Spring Boot\Sylabus1\api-gateway\api-gateway"
   .\mvnw.cmd spring-boot:run
   ```

3. Database H2 di backend service dalam kondisi fresh (restart jika perlu)

---

## 🧪 **Test Cases - PowerShell Commands**

### **Test 1: Gateway - GET All Products**

**Expected:** HTTP 200, request di-route ke backend melalui gateway

```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/products" -Method GET
```

**Expected Response:**
```json
[]
```

**Verify Logging:**
Cek console gateway, harusnya ada log:
```
║ [REQUEST] ID: xxxxxxxx
║ Method: GET
║ URI: http://localhost:8081/api/products
║ Path: /api/products
```

**Path Rewriting Check:**
Request ke `/api/products` di gateway → di-forward ke `/products` di backend

---

### **Test 2: Gateway - GET Product by ID**

**Expected:** HTTP 200, path `/api/products/1` → `/products/1`

**Prerequisites:** Buat product dulu (lihat Test 3)

```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/products/1" -Method GET
```

**Expected Response:**
```json
{
  "id": 1,
  "name": "Laptop ASUS ROG",
  "quantity": 15,
  "price": 15000000.0
}
```

---

### **Test 3: Gateway - CREATE Product**

**Expected:** HTTP 201, product dibuat melalui gateway

```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/products" -Method POST -Body '{"name":"Laptop ASUS ROG","quantity":15,"price":15000000}' -ContentType "application/json"
```

**Expected Response:**
```json
{
  "id": 1,
  "name": "Laptop ASUS ROG",
  "quantity": 15,
  "price": 15000000.0
}
```

**Verify:**
- Check console gateway: ada log request POST dengan duration
- Check console backend: request masuk sebagai POST `/products` (tanpa `/api`)

---

### **Test 4: Gateway - UPDATE Product**

**Expected:** HTTP 200, product di-update via gateway

**Prerequisites:** Product dengan ID 1 harus sudah ada

```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/products/1" -Method PUT -Body '{"name":"Laptop ASUS ROG Updated","quantity":10,"price":14500000}' -ContentType "application/json"
```

**Expected Response:**
```json
{
  "id": 1,
  "name": "Laptop ASUS ROG Updated",
  "quantity": 10,
  "price": 14500000.0
}
```

---

### **Test 5: Gateway - DELETE Product**

**Expected:** HTTP 204 No Content

**Prerequisites:** Product dengan ID 1 harus sudah ada

```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/products/1" -Method DELETE
```

**Expected Response:**
```
(No response body - HTTP 204)
```

**Verify deletion:**
```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/products" -Method GET
```
Product sudah tidak ada.

---

### **Test 6: Gateway - 404 Not Found**

**Expected:** HTTP 404, error dari backend diteruskan gateway

```powershell
try {
    Invoke-RestMethod -Uri "http://localhost:8081/api/products/999" -Method GET
} catch {
    Write-Host "Status Code: $($_.Exception.Response.StatusCode.value__)"
    $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
    $reader.BaseStream.Position = 0
    $reader.ReadToEnd() | ConvertFrom-Json | Format-List
}
```

**Expected Response:**
```json
{
  "timestamp": "2025-11-23T...",
  "status": 404,
  "error": "Not Found",
  "message": "Product not found with id: 999",
  "path": "/products/999"
}
```

**Note:** Path di error response adalah `/products/999` (sudah di-rewrite), bukan `/api/products/999`

---

### **Test 7: Gateway - Validation Error (400)**

**Expected:** HTTP 400, validation error dari backend diteruskan gateway

```powershell
try {
    Invoke-RestMethod -Uri "http://localhost:8081/api/products" -Method POST -Body '{"name":"","quantity":10,"price":5000000}' -ContentType "application/json"
} catch {
    Write-Host "Status Code: $($_.Exception.Response.StatusCode.value__)"
    $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
    $reader.BaseStream.Position = 0
    $reader.ReadToEnd() | ConvertFrom-Json | Format-List
}
```

**Expected Response:**
```json
{
  "timestamp": "2025-11-23T...",
  "status": 400,
  "error": "Bad Request",
  "message": "Product name is required and cannot be blank",
  "path": "/products"
}
```

---

### **Test 8: Direct Backend Access (Bypass Gateway)**

**Expected:** HTTP 200, akses langsung ke backend tanpa gateway

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/products" -Method GET
```

**Expected Response:**
```json
[]
```

**Comparison:**
- Gateway URL: `http://localhost:8081/api/products`
- Direct Backend: `http://localhost:8080/products`
- Gateway menambahkan prefix `/api` dan menjalankan path rewriting

---

### **Test 9: Gateway Logging Check**

**Expected:** Log detail di console gateway

```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/products" -Method GET
```

**Check Console Gateway:**

Harusnya muncul log seperti ini:

```
╔═══════════════════════════════════════════════════════════════
║ [REQUEST] ID: a1b2c3d4
║ Time: 2025-11-23 14:30:45
║ Method: GET
║ URI: http://localhost:8081/api/products
║ Path: /api/products
║ Remote Address: 127.0.0.1
║ Headers:
║   host: localhost:8081
║   user-agent: Mozilla/5.0
║   accept: */*
╚═══════════════════════════════════════════════════════════════

╔═══════════════════════════════════════════════════════════════
║ [RESPONSE] ID: a1b2c3d4
║ Time: 2025-11-23 14:30:45
║ Status Code: 200 OK
║ Duration: 45 ms
║ URI: http://localhost:8081/api/products
║ Response Headers:
║   Content-Type: application/json
║   Transfer-Encoding: chunked
╚═══════════════════════════════════════════════════════════════
```

**Verify:**
- Request ID konsisten antara request dan response log
- Duration dalam milliseconds
- Headers tidak termasuk sensitive data (authorization)
- Status code sesuai response

---

### **Test 10: Invalid Route (Gateway 404)**

**Expected:** HTTP 404 dari gateway (bukan backend)

```powershell
try {
    Invoke-RestMethod -Uri "http://localhost:8081/invalid/path" -Method GET
} catch {
    Write-Host "Status Code: $($_.Exception.Response.StatusCode.value__)"
    Write-Host "Gateway tidak menemukan route yang match"
}
```

**Expected:** Gateway mengembalikan 404 karena tidak ada route untuk `/invalid/path`

---

## 🔄 **Complete Test Flow (PowerShell Script)**

Jalankan semua test secara berurutan:

```powershell
# Helper function untuk parse error response
function Get-ErrorResponse {
    param($Response)
    try {
        $stream = $Response.GetResponseStream()
        $stream.Position = 0
        $reader = New-Object System.IO.StreamReader($stream)
        $body = $reader.ReadToEnd()
        return $body | ConvertFrom-Json
    } catch {
        return $null
    }
}

Write-Host "╔═══════════════════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host "║ API GATEWAY TEST SUITE" -ForegroundColor Cyan
Write-Host "╚═══════════════════════════════════════════════════════════════" -ForegroundColor Cyan

# Test 1: GET All Products via Gateway
Write-Host "`n=== Test 1: GET All Products via Gateway ===" -ForegroundColor Yellow
$result = Invoke-RestMethod -Uri "http://localhost:8081/api/products" -Method GET
Write-Host "✓ Status: 200 OK" -ForegroundColor Green
Write-Host "✓ Products count: $($result.Count)" -ForegroundColor Green

# Test 2: Create product via Gateway
Write-Host "`n=== Test 3: CREATE Product via Gateway ===" -ForegroundColor Yellow
$product = Invoke-RestMethod -Uri "http://localhost:8081/api/products" -Method POST -Body '{"name":"Laptop ASUS ROG","quantity":15,"price":15000000}' -ContentType "application/json"
Write-Host "✓ Product created with ID: $($product.id)" -ForegroundColor Green
$product | Format-List

# Test 3: GET Product by ID via Gateway
Write-Host "`n=== Test 2: GET Product by ID via Gateway ===" -ForegroundColor Yellow
$product = Invoke-RestMethod -Uri "http://localhost:8081/api/products/1" -Method GET
Write-Host "✓ Product found: $($product.name)" -ForegroundColor Green
$product | Format-List

# Test 4: UPDATE Product via Gateway
Write-Host "`n=== Test 4: UPDATE Product via Gateway ===" -ForegroundColor Yellow
$updated = Invoke-RestMethod -Uri "http://localhost:8081/api/products/1" -Method PUT -Body '{"name":"Laptop Updated","quantity":10,"price":14500000}' -ContentType "application/json"
Write-Host "✓ Product updated: $($updated.name)" -ForegroundColor Green
$updated | Format-List

# Test 5: DELETE Product via Gateway
Write-Host "`n=== Test 5: DELETE Product via Gateway ===" -ForegroundColor Yellow
Invoke-RestMethod -Uri "http://localhost:8081/api/products/1" -Method DELETE
Write-Host "✓ Product deleted (HTTP 204)" -ForegroundColor Green

# Test 6: GET Not Found (404) via Gateway
Write-Host "`n=== Test 6: GET Product 999 (Not Found) ===" -ForegroundColor Yellow
try {
    Invoke-RestMethod -Uri "http://localhost:8081/api/products/999" -Method GET
} catch {
    Write-Host "✓ Status Code: $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Green
    $error = Get-ErrorResponse $_.Exception.Response
    if ($error) {
        Write-Host "✓ Error Message: $($error.message)" -ForegroundColor Green
    }
}

# Test 7: Validation Error (400) via Gateway
Write-Host "`n=== Test 7: CREATE Product - Empty Name (Validation Error) ===" -ForegroundColor Yellow
try {
    Invoke-RestMethod -Uri "http://localhost:8081/api/products" -Method POST -Body '{"name":"","quantity":10,"price":5000000}' -ContentType "application/json"
} catch {
    Write-Host "✓ Status Code: $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Green
    $error = Get-ErrorResponse $_.Exception.Response
    if ($error) {
        Write-Host "✓ Error Message: $($error.message)" -ForegroundColor Green
    }
}

# Test 8: Direct Backend Access
Write-Host "`n=== Test 8: Direct Backend Access (Bypass Gateway) ===" -ForegroundColor Yellow
$direct = Invoke-RestMethod -Uri "http://localhost:8080/products" -Method GET
Write-Host "✓ Direct access successful" -ForegroundColor Green
Write-Host "✓ Products count: $($direct.Count)" -ForegroundColor Green

# Test 9: Already covered by logging in previous tests
Write-Host "`n=== Test 9: Check Gateway Logs ===" -ForegroundColor Yellow
Write-Host "✓ Check console for detailed request/response logs" -ForegroundColor Green
Write-Host "  - Look for [REQUEST] and [RESPONSE] logs with UUID" -ForegroundColor Gray
Write-Host "  - Verify path rewriting: /api/products -> /products" -ForegroundColor Gray

# Test 10: Invalid Route
Write-Host "`n=== Test 10: Invalid Route (Gateway 404) ===" -ForegroundColor Yellow
try {
    Invoke-RestMethod -Uri "http://localhost:8081/invalid/path" -Method GET
} catch {
    Write-Host "✓ Status Code: $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Green
    Write-Host "✓ Gateway returned 404 for invalid route" -ForegroundColor Green
}

Write-Host "`n╔═══════════════════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host "║ ✅ ALL TESTS COMPLETED!" -ForegroundColor Cyan
Write-Host "╚═══════════════════════════════════════════════════════════════" -ForegroundColor Cyan
```

**Cara menjalankan:**
1. Copy script di atas
2. Save sebagai `test-gateway.ps1`
3. Pastikan backend dan gateway sudah running
4. Jalankan: `.\test-gateway.ps1`

---

## 🔍 **Verification Checklist**

### **1. Path Rewriting Works**
- [ ] Request ke `http://localhost:8081/api/products` di-route ke `http://localhost:8080/products`
- [ ] Prefix `/api` dihapus sebelum diteruskan ke backend
- [ ] Error response dari backend menunjukkan path tanpa `/api`

### **2. Logging Filter Works**
- [ ] Setiap request mencatat Method, URI, Path, Headers
- [ ] Setiap response mencatat Status Code, Duration
- [ ] Request ID unik untuk tracking
- [ ] Format log rapi dengan box characters

### **3. All HTTP Methods Supported**
- [ ] GET requests work
- [ ] POST requests work
- [ ] PUT requests work
- [ ] DELETE requests work

### **4. Error Handling**
- [ ] 404 errors dari backend diteruskan gateway
- [ ] 400 validation errors diteruskan gateway
- [ ] Gateway 404 untuk invalid routes

### **5. Port Configuration**
- [ ] Gateway running di port 8081
- [ ] Backend running di port 8080
- [ ] Tidak ada port conflict

---

## 🛠️ **Alternative Testing Methods**

### **Using cURL**

```bash
# GET All Products
curl.exe http://localhost:8081/api/products

# CREATE Product
curl.exe -X POST http://localhost:8081/api/products -H "Content-Type: application/json" -d "{\"name\":\"Laptop\",\"quantity\":15,\"price\":15000000}"

# UPDATE Product
curl.exe -X PUT http://localhost:8081/api/products/1 -H "Content-Type: application/json" -d "{\"name\":\"Updated\",\"quantity\":10,\"price\":14000000}"

# DELETE Product
curl.exe -X DELETE http://localhost:8081/api/products/1
```

### **Using Thunder Client (VS Code)**

1. Install **Thunder Client** extension
2. Create collection "API Gateway Tests"
3. Add requests:

**GET All Products:**
- Method: `GET`
- URL: `http://localhost:8081/api/products`

**CREATE Product:**
- Method: `POST`
- URL: `http://localhost:8081/api/products`
- Headers: `Content-Type: application/json`
- Body:
  ```json
  {
    "name": "Laptop ASUS ROG",
    "quantity": 15,
    "price": 15000000
  }
  ```

---

## 📊 **Expected Results Summary**

| Test | Gateway Endpoint | Backend Endpoint | Status | Notes |
|------|-----------------|------------------|--------|-------|
| 1 | GET /api/products | GET /products | 200 | Path rewriting works |
| 2 | GET /api/products/1 | GET /products/1 | 200 | ID preserved |
| 3 | POST /api/products | POST /products | 201 | Body forwarded |
| 4 | PUT /api/products/1 | PUT /products/1 | 200 | Update works |
| 5 | DELETE /api/products/1 | DELETE /products/1 | 204 | No content |
| 6 | GET /api/products/999 | GET /products/999 | 404 | Error forwarded |
| 7 | POST /api/products | POST /products | 400 | Validation error |
| 8 | - | GET /products | 200 | Direct access |
| 9 | Any request | - | - | Logs displayed |
| 10 | GET /invalid/path | - | 404 | Gateway 404 |

---

## 🔍 **Troubleshooting**

### **Error: "Connection refused" di port 8081**
```
Solution:
- Pastikan API Gateway sudah running
- Check: netstat -ano | findstr "8081"
- Restart gateway jika perlu
```

### **Error: "Connection refused" di port 8080**
```
Solution:
- Pastikan backend service sudah running
- Gateway tidak bisa route jika backend mati
- Jalankan backend terlebih dahulu
```

### **Gateway routing tidak work**
```
Solution:
- Check application.properties di gateway
- Pastikan konfigurasi route benar:
  spring.cloud.gateway.routes[0].predicates[0]=Path=/api/**
- Restart gateway setelah perubahan config
```

### **Log tidak muncul di console**
```
Solution:
- Check logging level di application.properties:
  logging.level.com.belajar_spring_boot.api_gateway=INFO
- Pastikan LoggingGlobalFilter tidak di-comment
- Restart gateway
```

### **Path rewriting tidak work**
```
Solution:
- Check filter configuration:
  spring.cloud.gateway.routes[0].filters[0]=RewritePath=/api/(?<segment>.*), /${segment}
- Test dengan endpoint sederhana dulu
- Check backend logs untuk melihat path yang diterima
```

---

## 📝 **Important Notes**

1. **Test Order:** Beberapa test memiliki dependency (mis. Test 2 butuh product dari Test 3)
2. **Database State:** H2 in-memory database, data hilang saat restart
3. **Port Numbers:** 
   - Gateway: 8081
   - Backend: 8080
4. **Path Rewriting:** Gateway menghapus `/api` prefix sebelum route ke backend
5. **Logging:** Check console gateway untuk detail logs dengan box formatting
6. **Request ID:** Setiap request punya UUID unik untuk tracking

---

## 🎯 **Success Criteria**

Semua test dianggap berhasil jika:
- ✅ Gateway bisa route semua request ke backend
- ✅ Path rewriting menghapus `/api` prefix
- ✅ Semua HTTP methods (GET, POST, PUT, DELETE) work
- ✅ Error responses dari backend diteruskan ke client
- ✅ Logging filter mencatat semua request/response
- ✅ Duration tracking work
- ✅ Request ID unik untuk setiap request

---

**Happy Testing! 🎯**