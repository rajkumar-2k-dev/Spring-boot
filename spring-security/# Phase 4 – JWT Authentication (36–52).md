# Phase 4 – JWT Authentication (36–52)

## Interview Preparation – Conversational Explanations

### 36. What is JWT?

JWT stands for JSON Web Token. It is a token-based authentication mechanism used to securely transfer user information between the client and server.

For example, in a banking application, when a customer logs in successfully, the backend generates a JWT and sends it to the frontend. For subsequent API requests, the frontend sends that token to identify the customer.

The backend validates the token and identifies the authenticated user.

**Purpose:** To authenticate users using a signed token instead of sending their username and password with every request.

**Limitation:** JWT payload is encoded, not encrypted by default. Anyone possessing the token can read its payload.

---

### 37. Why is JWT Required?

JWT is required because we don't want users to enter their username and password for every API request.

For example, after logging into a banking application, a customer may perform multiple operations like checking account balance, viewing transactions and transferring funds.

Instead of repeatedly sending login credentials, the frontend sends the JWT with every request.

The backend validates the token and identifies the customer.

**Purpose:** To simplify authentication, support stateless APIs and make authentication easier across distributed applications.

**Limitation:** Token management becomes our responsibility, including expiration, refresh and revocation.

---

### 38. Session-Based vs Token-Based Authentication

Both approaches are used to authenticate users, but the way they maintain authentication information is different.

In session-based authentication, after successful login, the server creates a session and stores the user's authentication information. The browser receives a session ID and sends it with subsequent requests.

In token-based authentication, the server generates a token after successful login. The client stores the token and sends it with subsequent requests. The server validates the token.

For example:

- Session-based: Server remembers the authenticated customer using a session.
- Token-based: Server identifies the customer using a validated token.

**Purpose:** Both approaches avoid asking for login credentials on every request.

**Limitation:** Sessions require session management, while JWT requires token lifecycle management. JWT is not automatically more secure than sessions.

---

### 39. Explain JWT Structure.

JWT contains three parts: Header, Payload and Signature.

**1. Header:** Contains information about the token type and signing algorithm.

**2. Payload:** Contains claims such as username, role and expiration time.

**3. Signature:** Used to verify that the token has not been modified.

The three parts are separated by dots.

```text
Header.Payload.Signature
```

For example, when a banking customer logs in, the JWT payload might contain the customer's username and role.

The backend uses the signature to verify the token before trusting its claims.

**Purpose:** Each part has a separate responsibility for describing, carrying and verifying token information.

**Limitation:** JWT payload is not encrypted by default, so we should never store passwords or confidential banking information in it.

---

### 40. How is a JWT Token Generated?

JWT generation happens after successful user authentication.

First, the customer provides a username and password. Spring Security validates those credentials against the configured user store.

If authentication is successful, the backend creates a JWT containing claims like username and expiration time. Then it signs the token using a secret key or private key.

Finally, the backend sends the token to the frontend.

**Sample code:**

```java
public String generateToken(String username) {

    return Jwts.builder()
            .subject(username)
            .issuedAt(new Date())
            .expiration(
                new Date(System.currentTimeMillis() + 900000)
            )
            .signWith(secretKey)
            .compact();
}
```

This example uses the JJWT 0.12.x API and assumes a properly configured signing key.

**Purpose:** To issue a signed authentication token after successful login.

**Limitation:** The signing key must be protected. If someone gets access to the key, they may be able to generate fraudulent tokens.

---

### 41. How is a JWT Token Validated?

JWT validation happens whenever the client sends a token to access a protected API.

The backend checks whether the token is correctly signed, whether it has expired and whether it is structurally valid.

If everything is valid, the backend extracts the claims and identifies the user.

If the token is invalid or expired, the backend rejects the authentication.

**Purpose:** To ensure that the backend trusts only valid tokens.

**Sample code:**

```java
public Claims validateToken(String token) {

    return Jwts.parser()
            .verifyWith(secretKey)
            .build()
            .parseSignedClaims(token)
            .getPayload();
}
```

**Limitation:** A valid JWT does not automatically mean the user has permission to access every API. Authorization must also be checked.

---

### 42. What are JWT Claims?

Claims are pieces of information stored inside the JWT payload.

For example, in a banking application, we may store the username, role, token issuer and expiration time.

Some standard claims are:

- sub – Subject or username.
- iss – Token issuer.
- aud – Intended audience.
- exp – Expiration time.
- iat – Issued-at time.
- nbf – Not valid before.
- jti – Unique token identifier.

**Purpose:** Claims provide information about the token and the user it represents.

**Limitation:** Claims are readable by anyone possessing the token. Avoid storing sensitive information.

---

### 43. What is JWT Expiration?

JWT expiration defines how long a token remains valid.

For example, in a banking application, we may configure an access token to expire after 15 minutes.

After 15 minutes, the backend rejects that token. The customer can obtain a new access token using a valid refresh token.

**Sample code:**

```java
.expiration(
    new Date(System.currentTimeMillis() + 15 * 60 * 1000)
)
```

**Purpose:** To reduce the risk of stolen tokens being used for a long period.

**Limitation:** Expiration alone does not immediately invalidate an unexpired token.

---

### 44. What is an Access Token?

An access token is a credential that the frontend sends to access protected backend APIs.

For example, after a customer logs into a banking application, the backend provides an access token.

When the customer requests account details, the frontend sends the token in the Authorization header.

```http
GET /api/accounts

Authorization: Bearer <access_token>
```

The backend validates the token and processes the request if the user is authorized.

**Purpose:** To provide authenticated access to protected resources.

**Limitation:** If an attacker steals the access token, they may use it until it expires or is revoked.

---

### 45. What is a Refresh Token?

A refresh token is used to obtain a new access token when the existing access token expires.

For example, assume the access token expires after 15 minutes, but the customer is still using the banking application.

Instead of asking the customer to log in again, the frontend sends the refresh token to the backend.

The backend validates the refresh token and issues a new access token.

**Purpose:** To maintain the user's login experience without repeatedly asking for credentials.

**Limitation:** Refresh tokens are sensitive credentials. They need secure storage, expiration, revocation and preferably rotation.

---

### 46. What is a Custom JWT Authentication Filter?

A custom JWT authentication filter is a filter that intercepts incoming HTTP requests and checks the JWT before the request reaches the protected application resources.

For example, whenever a customer requests account details, our JWT filter extracts the token from the Authorization header and validates it.

If the token is valid, it identifies the user and establishes authentication in Spring Security.

We create this filter to centralize JWT authentication instead of writing the same validation logic in every controller.

**Purpose:** To handle JWT authentication centrally for incoming requests.

**Limitation:** The filter should handle authentication only. Business logic should remain in the service layer.

---

### 47. What is OncePerRequestFilter?

OncePerRequestFilter is a Spring framework class that provides a convenient way to create filters that execute once per request within a single request thread, with specific handling for request dispatches.

We commonly extend this class when implementing a custom JWT authentication filter.

For example, when a banking customer sends an API request, our JWT filter executes and validates the token before the protected API is accessed.

**Sample code:**

```java
@Component
public class JwtAuthenticationFilter
        extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        // JWT validation logic

        chain.doFilter(request, response);
    }
}
```

**Purpose:** To provide a standard structure for implementing request filters and help avoid duplicate execution.

**Limitation:** It does not guarantee exactly one execution across every possible servlet dispatch or async scenario.

---

### 48. How do you Add a JWT Filter to the Spring Security Filter Chain?

After creating our custom JWT filter, we need to register it with Spring Security.

We commonly use `addFilterBefore()` to execute our JWT filter before `UsernamePasswordAuthenticationFilter`.

This allows our filter to validate the JWT and establish authentication before the remaining relevant security processing.

**Sample code:**

```java
@Bean
public SecurityFilterChain securityFilterChain(
        HttpSecurity http) throws Exception {

    http
        .csrf(csrf -> csrf.disable())

        .sessionManagement(session ->
            session.sessionCreationPolicy(
                SessionCreationPolicy.STATELESS
            )
        )

        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/auth/**").permitAll()
            .anyRequest().authenticated()
        )

        .addFilterBefore(
            jwtAuthenticationFilter,
            UsernamePasswordAuthenticationFilter.class
        );

    return http.build();
}
```

**Purpose:** To integrate custom JWT authentication into Spring Security's request-processing flow.

**Limitation:** Incorrect filter registration or ordering can cause authentication problems. CSRF should only be disabled when appropriate for the application's authentication design.

---

### 49. How do you Extract Username from JWT?

After validating the JWT, we can extract the username from its subject claim.

For example, if the JWT contains `sub: rajkumar`, the backend can extract that username and load the corresponding user details from the database.

**Sample code:**

```java
public String extractUsername(String token) {

    return Jwts.parser()
            .verifyWith(secretKey)
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .getSubject();
}
```

**Purpose:** To identify which user is making the request.

**Limitation:** Never trust the username from an unverified JWT payload.

---

### 50. What is SecurityContextHolder and Why Do We Set Authentication in It?

SecurityContextHolder is a Spring Security class that provides access to the current SecurityContext.

After successfully validating a JWT, we need to inform Spring Security that the request belongs to an authenticated user.

For that, we create an Authentication object and store it inside SecurityContextHolder.

After that, Spring Security can identify the current user and check their authorities.

**Sample code:**

```java
UsernamePasswordAuthenticationToken authentication =
    new UsernamePasswordAuthenticationToken(
        userDetails,
        null,
        userDetails.getAuthorities()
    );

SecurityContextHolder.getContext()
        .setAuthentication(authentication);
```

**Purpose:** To make authenticated user information available to Spring Security during request processing.

**Limitation:** SecurityContextHolder does not validate JWTs by itself. We must validate the token before setting authentication.

---

### 51. What is Stateless Authentication?

Stateless authentication means the server does not maintain a traditional HTTP session to remember the authenticated user between requests.

Instead, the client sends the JWT with every request, and the backend validates it independently.

For example, in a microservices architecture, multiple application instances can validate a signed JWT without needing to retrieve a traditional HTTP session from a shared session store.

In Spring Security, we configure this using:

```java
.sessionManagement(session ->
    session.sessionCreationPolicy(
        SessionCreationPolicy.STATELESS
    )
)
```

**Purpose:** To reduce dependency on HTTP session management and support scalable distributed APIs.

**Limitation:** Token revocation requires additional mechanisms, and the backend still needs to verify each token.

---

### 52. How Does Logout Work in JWT Authentication?

JWT logout is different from session-based logout.

In session-based authentication, the backend can invalidate the session.

But in JWT authentication, the token is self-contained. Simply removing it from the frontend does not invalidate the token on the backend.

For example, when a banking customer clicks Logout, the frontend deletes the stored access token and the backend revokes the refresh token.

If immediate access-token invalidation is required, we can maintain a token denylist using the JWT ID (jti) until the token expires.

**Purpose:** To prevent further use of tokens after the customer logs out.

**Common approaches:**

1. Delete tokens from the client.
2. Revoke refresh tokens.
3. Maintain an access-token denylist.
4. Use short-lived access tokens and refresh-token rotation.

**Limitation:** Client-side deletion alone does not invalidate a previously issued access token. Server-side revocation requires additional state management.

---

# Complete JWT Authentication Flow – Interview Summary

Suppose a customer logs into a banking application.

1. The customer enters a username and password.
2. Spring Security authenticates the credentials.
3. After successful authentication, the backend generates an access token and refresh token.
4. The backend sends the tokens to the frontend.
5. The frontend sends the access token in the Authorization header for protected API requests.
6. Our custom JWT authentication filter intercepts the request.
7. The filter extracts and validates the JWT.
8. After validation, it extracts the username.
9. It loads the user details and authorities.
10. It creates an Authentication object and stores it in SecurityContextHolder.
11. Spring Security checks authorization.
12. If the user has the required permission, the request reaches the controller and the backend returns the response.

If the access token expires, the frontend can request a new one using a valid refresh token.

When the customer logs out, the application removes the client-side tokens and revokes the refresh token. Additional server-side access-token revocation can be implemented when required.

**My understanding:** JWT handles token-based identity verification, while Spring Security manages authentication and authorization throughout the request lifecycle.
