# Restaurant

Secured restaurant application with a Spring Boot API and a React frontend.

## Stack

- Java 21, Spring Boot 3.4, Spring Security, JWT
- React and Vite
- H2 by default, PostgreSQL for the `dev` profile

## Backend

```bash
cd restaurant
cp src/main/resources/.env.example src/main/resources/.env
mvn spring-boot:run
```

The default profile is `test`. The API runs at http://localhost:8090.

| Username | Password | Role |
|----------|----------|------|
| jenny | password1 | USER |
| boss | password1 | ADMIN |

## Frontend

```bash
cd restaurant-frontend
cp .env.example .env
npm install
npm run dev
```

The frontend runs at https://localhost:3001 and calls https://localhost:8443.

## Dev profile

Set `spring.profiles.active=dev` in `restaurant/src/main/resources/application.properties`, point `.env` at PostgreSQL, and add `restaurant/src/main/resources/keystore.p12` for HTTPS.

Google sign-in uses `GOOGLE_CLIENT_ID` and `VITE_GOOGLE_CLIENT_ID`.
