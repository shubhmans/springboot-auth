# JWT Project (Spring Boot) — Access + Refresh tokens (Java 21)

This sample Spring Boot project demonstrates:
- Access tokens (short-lived JWT with roles claim).
- Refresh tokens (stored server-side, revocable).
- Endpoints: register, login (returns access+refresh), refresh (exchange refresh token for a new access token), logout (revoke refresh token).
- Role-based authorization (ROLE_USER, ROLE_ADMIN).
- Validation and centralized error handling returning standard ApiError objects.
- OpenAPI / Swagger UI (springdoc) for interactive API docs.
- Lombok used to reduce boilerplate.

Default accounts (created at startup):
- admin / adminpass -> roles ADMIN, USER
- user  / userpass  -> role USER

How to run locally:
1. Build:
   mvn -DskipTests package

2. Run:
   mvn spring-boot:run
   or:
   java -jar target/jwtproject-0.0.1-SNAPSHOT.jar

3. H2 console:
   http://localhost:8080/h2-console
   JDBC URL: jdbc:h2:mem:testdb

4. Swagger UI:
   http://localhost:8080/swagger-ui/index.html

API examples (curl):

Register:
curl -X POST -H "Content-Type: application/json" -d '{"username":"alice","password":"alicepass"}' http://localhost:8080/api/auth/register

Login (returns access + refresh token):
curl -X POST -H "Content-Type: application/json" -d '{"username":"user","password":"userpass"}' http://localhost:8080/api/auth/login

Call protected route with access token:
curl -H "Authorization: Bearer <ACCESS_TOKEN>" http://localhost:8080/api/user/hello

Refresh access token:
curl -X POST -H "Content-Type: application/json" -d '{"refreshToken":"<REFRESH_TOKEN>"}' http://localhost:8080/api/auth/refresh

Logout (revoke refresh token):
curl -X POST -H "Content-Type: application/json" -d '{"refreshToken":"<REFRESH_TOKEN>"}' http://localhost:8080/api/auth/logout

Docker:
Build and run:
docker build -t jwtproject:latest .
docker run -e JWT_SECRET="ReplaceWithSecureSecretHere" -p 8080:8080 jwtproject:latest

Notes:
- Don't keep JWT secrets in code or property files in production. Use environment variables or a secret manager.
- Consider rotating refresh tokens and detecting reuse for stronger security.
- Add validation, tests and rate limiting as needed for production readiness.
