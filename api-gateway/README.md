# 🚀 API Gateway - Spring Cloud Gateway

API Gateway sederhana menggunakan Spring Cloud Gateway dengan routing, path rewriting, dan logging filter.

## 📋 Fitur

### 1. **Routing Dasar**
- Route semua request dari `/api/*` ke backend service
- Backend service: `http://localhost:8080`

### 2. **Path Rewriting**
- `/api/products` → `/products`
- `/api/products/{id}` → `/products/{id}`
- Menggunakan regex pattern untuk menghapus prefix `/api`

### 3. **Logging Filter**
- Log detail request (method, URI, headers, remote address)
- Log detail response (status code, duration, headers)
- Request ID unik untuk tracking
- Format log yang mudah dibaca

## 🏗️ Struktur Folder

```
api-gateway/
├── src/
│   ├── main/
│   │   ├── java/com/belajar_spring_boot/api_gateway/
│   │   │   ├── ApiGatewayApplication.java
│   │   │   └── filter/
│   │   │       └── LoggingGlobalFilter.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── pom.xml
└── README.md
```

## 🚀 Cara Menjalankan

### 1. Jalankan Backend Service terlebih dahulu
```bash
cd belajar-spring-boot/belajar-spring-boot
mvnw.cmd spring-boot:run
```
Backend akan berjalan di `http://localhost:8080`

### 2. Jalankan API Gateway
```bash
cd api-gateway/api-gateway
mvnw.cmd spring-boot:run
```
API Gateway akan berjalan di `http://localhost:8081`

## 🧪 Testing

### Test menggunakan browser atau curl:

```bash
# Get all products (melalui gateway)
curl http://localhost:8081/api/products

# Get product by ID (melalui gateway)
curl http://localhost:8081/api/products/1

# Create new product (melalui gateway)
curl -X POST http://localhost:8081/api/products ^
  -H "Content-Type: application/json" ^
  -d "{\"name\":\"Laptop\",\"price\":15000000,\"stock\":10}"

# Bandingkan dengan akses langsung ke backend
curl http://localhost:8080/products
```

## 📊 Output Log

Ketika request masuk, log akan menampilkan:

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
║   user-agent: curl/7.68.0
║   accept: */*
╚═══════════════════════════════════════════════════════════════

╔═══════════════════════════════════════════════════════════════
║ [RESPONSE] ID: a1b2c3d4
║ Time: 2025-11-23 14:30:45
║ Status Code: 200 OK
║ Duration: 123 ms
║ URI: http://localhost:8081/api/products
║ Response Headers:
║   Content-Type: application/json
║   Transfer-Encoding: chunked
╚═══════════════════════════════════════════════════════════════
```

## ⚙️ Konfigurasi

File: `application.properties`

```properties
# Server berjalan di port 8081
server.port=8081

# Routing configuration
spring.cloud.gateway.routes[0].id=backend-service
spring.cloud.gateway.routes[0].uri=http://localhost:8080
spring.cloud.gateway.routes[0].predicates[0]=Path=/api/**
spring.cloud.gateway.routes[0].filters[0]=RewritePath=/api/(?<segment>.*), /${segment}

# Logging level
logging.level.org.springframework.cloud.gateway=DEBUG
```

## 📝 Penjelasan Kode

### LoggingGlobalFilter
- **GlobalFilter**: Interface untuk membuat filter yang diterapkan ke semua route
- **Ordered**: Menentukan urutan eksekusi filter (order = -1, dieksekusi pertama)
- **doFinally()**: Callback yang dipanggil setelah response selesai
- Mencatat waktu eksekusi request
- Generate UUID untuk tracking request

### Path Rewriting
- Pattern: `/api/(?<segment>.*)`
- Replacement: `/${segment}`
- Contoh: `/api/products/123` → `/products/123`

## 🔧 Dependencies

- Spring Boot 3.5.8
- Spring Cloud Gateway 2025.0.0
- Spring Boot Actuator
- Spring Boot DevTools

## 📌 Catatan

- API Gateway berjalan di port **8081**
- Backend service harus berjalan di port **8080**
- Sensitive headers (authorization) tidak di-log untuk keamanan
- Request ID unik memudahkan troubleshooting
