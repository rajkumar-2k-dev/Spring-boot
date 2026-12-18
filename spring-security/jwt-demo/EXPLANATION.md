# Spring Security + JWT: Explanation Sheet

## 1. What is JWT?
A JSON Web Token is a signed string with three parts: `header.payload.signature`.

- Header: the signing algorithm.
- Payload: claims such as `sub` (username), `iat` (issued at), `exp` (expiry).
- Signature: made with the secret key. If anyone changes the payload, verification fails.

The payload is only encoded, **not encrypted**. Never put passwords or private data in it.

## 2. Flow

    Register:  client -> AuthController -> BCrypt hash -> database
    Login:     client -> AuthController -> AuthenticationManager
                      -> DbUserDetailsService -> password check -> JwtService -> token
    API call:  client (Bearer token) -> JwtAuthFilter -> verify token -> load user
                      -> SecurityContext -> authorization rules -> controller

## 3. File guide (read in this order)

| File | Job |
|---|---|
| AppUser, UserRepository | User table and queries |
| DbUserDetailsService | Converts our user into Spring Security's `UserDetails` |
| JwtService | Creates and verifies tokens |
| JwtAuthFilter | Reads the token on each request and marks the user as logged in |
| SecurityConfig | Which URLs are public, which need login or ADMIN |
| AuthController | Register and login |
| DemoController | Protected APIs for testing |
| DataSeeder | Creates the demo admin |

## 4. Key ideas
- **Authentication** = who are you? **Authorization** = what may you do?
- **Stateless**: the server keeps no session. Every request carries the token.
- **BCrypt**: one-way, salted password hashing.
- **401** = not logged in or bad token. **403** = logged in but not allowed.
- **CSRF** is disabled because the browser does not send this header automatically. If you store the token in a cookie, turn CSRF protection back on.

## 5. How to run
1. Install JDK 17 or newer.
2. Unzip. In IntelliJ: File > Open > select `pom.xml` > Open as Project. In Eclipse: File > Import > Existing Maven Projects.
3. Wait for Maven to download dependencies (internet needed).
4. Run `JwtDemoApplication` (or `mvn spring-boot:run`).
5. Test with `requests.http` (IntelliJ Ultimate, or VS Code REST Client) or Postman.

The database is in memory, so users are erased on restart.

## 6. Practice tasks
1. Set expiry to 60000 ms and see what happens after one minute.
2. Change one character in the token signature and call `/api/hello`.
3. Paste your token into a JWT decoder (demo tokens only) and read the claims.
4. Add a `/api/profile` endpoint.
5. Add refresh tokens.

## 7. Before using in a real project
Set your own secret through `JWT_SECRET`, remove `DataSeeder`, use HTTPS and a real database, and add rate limiting on login. Spring Security also has built-in JWT support (OAuth2 Resource Server). Learn this custom filter first, then compare.
