# Assignment 2: Spring Boot Secured Web Application

วิชา 01219325 Software Development Security (KU)  
แพ็กเกจหลัก: `ku.restaurant` — ตามใบแลป 1–9 ของ อ. Usa Sammapun

> โปรเจกต์นี้ทำไว้ให้รีวิว **ยังไม่ได้ส่งใน Google Classroom**

## โครงสร้าง

| โฟลเดอร์ | คำอธิบาย |
|---------|----------|
| `restaurant/` | Backend Spring Boot 3.4 / Java 21 |
| `restaurant-frontend/` | Frontend React + Vite (Lab 8–9) |
| `labs/` | ใบแลปต้นฉบับที่ดาวน์โหลดมา |

## วิธีรัน (โหมดทดสอบเร็ว — H2 + HTTP)

ค่าเริ่มต้นใช้ profile `test`: พอร์ต **8090**, H2 in-memory, ไม่ต้องมี Docker/PostgreSQL

```bash
cd restaurant
cp src/main/resources/.env.example src/main/resources/.env   # ถ้ายังไม่มี .env
./mvnw spring-boot:run
# หรือ: mvn spring-boot:run
# หรือ: java -jar target/restaurant-0.0.1-SNAPSHOT.jar
```

บัญชี seed (เปิดด้วย `app.seed-users=true` ใน profile test):

| username | password   | role        |
|----------|------------|-------------|
| jenny    | password1  | ROLE_USER   |
| boss     | password1  | ROLE_ADMIN  |

ตัวอย่างเรียก API:

```bash
# สมัคร
curl -s -X POST http://localhost:8090/api/auth/signup \
  -H 'Content-Type: application/json' \
  -d '{"name":"Alice","username":"alice","password":"password1"}'

# ล็อกอิน (ได้ทั้ง cookie __Host-token และ token ใน JSON สำหรับ Postman/curl)
curl -s -D - -X POST http://localhost:8090/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"boss","password":"password1"}'

# เรียก API ด้วย Bearer
curl -s http://localhost:8090/api/restaurants -H "Authorization: Bearer <TOKEN>"
```

## วิธีรันโหมด Lab เต็ม (PostgreSQL + HTTPS + Frontend)

1. รัน PostgreSQL ตาม Lab 3 เช่น  
   `docker run --name postgres_restaurant -e POSTGRES_USER=manager -e POSTGRES_PASSWORD=abc123 -p 5432:5432 -d postgres`
2. แก้ `.env` ให้ชี้ PostgreSQL และตั้ง `spring.profiles.active=dev` ใน `application.properties`
3. สร้าง cert ด้วย mkcert แล้ววางเป็น `restaurant/src/main/resources/keystore.p12` (รหัสผ่านเริ่มต้น `changeit`) — **อย่า commit ไฟล์นี้**
4. รัน backend ที่พอร์ต **8443**
5. Frontend:

```bash
cd restaurant-frontend
cp .env.example .env
# ใส่ VITE_GOOGLE_CLIENT_ID ของตัวเองถ้าจะลอง Lab 9
npm install
npm run dev   # https://localhost:3001
```

แนะนำทดสอบ frontend ด้วย Firefox ตามใบแลป

## Mapping ใบแลป → โค้ด

| Lab | หัวข้อ | ไฟล์/จุดสำคัญ |
|-----|--------|----------------|
| 1 | Restaurant API + JPA + H2 | `entity/Restaurant`, `repository/*`, `service/RestaurantService`, `controller/RestaurantController` |
| 2 | UUID, DTO, JWT, signup/login, Argon2 | `dto/*`, `security/JwtUtil`, `JwtCookieAuthFilter` (รองรับ Bearer ด้วย), `SecurityConfig`, `AuthenticationController` |
| 3 | Profile, RBAC | `application-*.properties`, `SecurityConfig` (GET=USER/ADMIN, เขียน=ADMIN) |
| 4 | Validation + GlobalExceptionHandler | `@Valid` บน DTO, `GlobalExceptionHandler`; **EntityExistsException** เมื่อ username ซ้ำ (ตาม optional ของการบ้าน) |
| 5 | Logging | `listener/AuthenticationEventListener` — ล็อก login สำเร็จ/ล้มเหลว และ **roles** ของคนที่ล็อกอิน (การบ้าน Lab 5) |
| 6 | Pagination | `GET /api/restaurants?offset&pageSize&sortBy`, `config/JacksonConfig` |
| 7 | Column encryption | `security/AttributeEncryptor` บน `User.name` (`@Convert`), คีย์ `DB_SECRET` |
| 8 | Cookie JWT, CORS, HTTPS, React | `AUTH_COOKIE_NAME=__Host-token`, `CorsConfig`, `restaurant-frontend/`, `/api/auth/me`, logout |
| 9 | Google OAuth | `POST /api/auth/google`, `User.provider`, `GoogleLoginButton.jsx` — ต้องใส่ Client ID เอง |

### ข้อเพิ่มจากโจทย์ Assignment 2

1. **JwtUtil / filter → GlobalExceptionHandler** — `JwtUtil.validateJwtToken` โยน `JwtException` แทน `System.out`; filter ส่งต่อด้วย `HandlerExceptionResolver`
2. **ล็อก roles ตอน sign-in** — ใน `AuthenticationEventListener.onSuccess`
3. **EntityExistsException ตอนสมัคร username ซ้ำ** — ใน `UserService.createUser`

## สิ่งที่ตรวจแล้ว (บนเครื่องนี้, profile test)

- สมัคร / validation 400 / username ซ้ำ 400  
- login ผิด 401, login ถูกได้ JWT + Set-Cookie  
- GET โดยไม่มีโทเคน 401; jenny GET ได้; jenny POST โดนกัน (401 ตามที่ Lab 3 ระบุ); boss POST ได้  
- pagination (`content` + `page.totalElements`)  
- rating validation, ชื่อร้านซ้ำ, หาไม่เจอ 404  
- `/api/auth/me` ส่ง role  
- logout ทำให้โทเคนใช้ต่อไม่ได้  
- ล็อก roles ตอน login  
- Google OAuth ยังไม่ใส่ Client ID → ตอบ 503 พร้อมข้อความชัดเจน  

## สิ่งที่ต้องใส่เอง / ยังตรวจครบไม่ได้

1. **Google OAuth Client ID** (`GOOGLE_CLIENT_ID` / `VITE_GOOGLE_CLIENT_ID`) จาก Google Cloud ด้วยบัญชี @ku.th ตาม Lab 9  
2. **mkcert `keystore.p12`** สำหรับ HTTPS โหมด `dev`  
3. **PostgreSQL** ถ้าจะรัน profile `dev`  
4. ตรวจ encryption ที่ DB: เปิด H2 console (`/h2-console/`) หรือ psql แล้วดูคอลัมน์ `user_info.name` ต้องเป็น ciphertext ไม่ใช่ชื่อจริง — ในโหมด test ใช้ H2 แบบ in-memory ตรวจผ่าน JDBC ภายนอกไม่ได้ จึงยืนยันจากโค้ด `@Convert` + Cipher แล้ว  
5. รหัสลับใน `.env` ที่มากับเดโมใช้ทดสอบเท่านั้น **ควรเปลี่ยนก่อนส่งจริง**

## Secrets / ความปลอดภัย

- อย่า commit `.env`, `keystore.p12`, โฟลเดอร์ `log/`  
- มี `.env.example` เป็นแม่แบบ  
- login response ในโหมด test ส่ง `token` ใน JSON ด้วย เพื่อให้ curl/Postman ใช้ง่าย (Lab 8 เน้น cookie; cookie ยังถูกเซ็ตตามแลป)

## ส่งงาน

ตาม Classroom: ส่ง GitHub link หรือไฟล์ `.zip`  
ไฟล์พร้อมรีวิว: `assignment2-spring-boot.zip` ในโฟลเดอร์นี้ (ยัง**ไม่**ได้อัปโหลดให้ Classroom)
