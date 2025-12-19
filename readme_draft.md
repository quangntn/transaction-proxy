# Demo: @Async + @Transactional Issue

Project này demonstrate vấn đề khi sử dụng `@Async` và `@Transactional` trên cùng một method trong Spring Boot.

**Phiên bản:**
- Spring Boot: 2.7.18
- Java: 21
- PostgreSQL: 12+

## Vấn đề

Khi đặt cả `@Async` và `@Transactional` trên cùng một method:
- Spring tạo proxy cho method đó
- `@Async` được xử lý trước và chạy method trong thread pool
- `@Transactional` không hoạt động đúng cách vì transaction context không được truyền sang async thread
- **Kết quả**: Transaction KHÔNG rollback khi có exception!

## Cấu trúc Project

```
src/main/java/com/example/demo/
├── AsyncTransactionalDemoApplication.java
├── entity/
│   └── User.java
├── repository/
│   └── UserRepository.java
├── service/
│   ├── UserServiceBroken.java      # ❌ Cách SAI
│   └── UserServiceCorrect.java     # ✅ Cách ĐÚNG
└── controller/
    └── TestController.java
```

## Yêu cầu

- Java 21 (đã test và hoạt động tốt)
- Maven 3.8+
- PostgreSQL 12+

## Cài đặt

### 1. Tạo database PostgreSQL

```sql
CREATE DATABASE async_demo;
```

### 2. Cấu hình database (nếu cần)

Chỉnh sửa `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/async_demo
spring.datasource.username=postgres
spring.datasource.password=your_password
```

### 3. Build và chạy

```bash
mvn clean install
mvn spring-boot:run
```

## Testing

### Test 1: Cách SAI (Transaction KHÔNG rollback)

**Không có lỗi:**
```bash
curl -X POST "http://localhost:8080/api/test/broken?shouldFail=false"
```

**Có lỗi (user vẫn được tạo!):**
```bash
curl -X POST "http://localhost:8080/api/test/broken?shouldFail=true"
```

**Kết quả mong đợi**: User vẫn được lưu vào database mặc dù có exception! ❌

### Test 2: Cách ĐÚNG (Transaction rollback thành công)

**Không có lỗi:**
```bash
curl -X POST "http://localhost:8080/api/test/correct?shouldFail=false"
```

**Có lỗi (transaction rollback):**
```bash
curl -X POST "http://localhost:8080/api/test/correct?shouldFail=true"
```

**Kết quả mong đợi**: User KHÔNG được lưu vào database vì transaction đã rollback! ✅

### Kiểm tra users trong database

```bash
curl http://localhost:8080/api/test/users
```

### Xóa tất cả users

```bash
curl -X DELETE http://localhost:8080/api/test/users
```

## Kết quả quan sát

### Scenario 1: BROKEN với shouldFail=true

```json
{
  "method": "BROKEN (@Async + @Transactional on same method)",
  "shouldFail": true,
  "userCountBefore": 0,
  "userCountAfter": 1,
  "userCreated": true,
  "explanation": "User vẫn được tạo mặc dù có exception! Transaction KHÔNG rollback!"
}
```

**Log sẽ hiển thị:**
- User được save với ID
- Exception được throw
- Nhưng user VẪN tồn tại trong database ❌

### Scenario 2: CORRECT với shouldFail=true

```json
{
  "method": "CORRECT (Separate @Async and @Transactional)",
  "shouldFail": true,
  "userCountBefore": 0,
  "userCountAfter": 0,
  "userCreated": false,
  "explanation": "User KHÔNG được tạo vì transaction đã rollback đúng cách!"
}
```

**Log sẽ hiển thị:**
- User được save với ID
- Exception được throw
- Transaction rollback - user KHÔNG tồn tại trong database ✅

## Giải thích kỹ thuật

### Tại sao BROKEN không hoạt động?

```java
@Async
@Transactional  // ❌ Không hoạt động!
public CompletableFuture<User> method() {
    // Transaction context bị mất khi chạy trong async thread
}
```

**Lý do:**
1. `@Async` tạo proxy và chạy method trong thread pool
2. Transaction context không được propagate sang async thread
3. Khi exception xảy ra, không có transaction manager nào để rollback

### Tại sao CORRECT hoạt động?

```java
// Service 1: Chỉ có @Async
@Async
public CompletableFuture<User> asyncMethod() {
    return transactionalService.transactionalMethod();
}

// Service 2: Chỉ có @Transactional
@Transactional  // ✅ Hoạt động đúng!
public User transactionalMethod() {
    // Transaction được quản lý đúng cách
}
```

**Lý do:**
1. Method async gọi đến method transactional riêng biệt
2. Transaction được tạo và quản lý trong async thread
3. Khi exception xảy ra, transaction manager rollback đúng cách

## Các giải pháp khác

### Giải pháp 2: Sử dụng TransactionTemplate

```java
@Async
public CompletableFuture<User> method() {
    return CompletableFuture.supplyAsync(() -> 
        transactionTemplate.execute(status -> {
            // Transactional code here
        })
    );
}
```

### Giải pháp 3: Programmatic Transaction Management

```java
@Async
public CompletableFuture<User> method() {
    TransactionStatus status = transactionManager.getTransaction(
        new DefaultTransactionDefinition()
    );
    try {
        // Do work
        transactionManager.commit(status);
    } catch (Exception e) {
        transactionManager.rollback(status);
    }
}
```

## Kết luận

**KHÔNG BAO GIỜ** đặt `@Async` và `@Transactional` trên cùng một method!

**Luôn luôn:**
- Tách riêng logic async và transactional
- Để method async gọi đến method transactional
- Hoặc sử dụng programmatic transaction management

## Tham khảo

- [Spring @Async Documentation](https://docs.spring.io/spring-framework/docs/current/reference/html/integration.html#scheduling-annotation-support-async)
- [Spring @Transactional Documentation](https://docs.spring.io/spring-framework/docs/current/reference/html/data-access.html#transaction-declarative)
- [Common Pitfalls in @Async](https://www.baeldung.com/spring-async)