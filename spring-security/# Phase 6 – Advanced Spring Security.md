# Phase 6 – Advanced Spring Security

## 65. What is CSRF Protection?

**Definition:**

CSRF stands for Cross-Site Request Forgery. It is an attack where an attacker tricks an authenticated user's browser into sending an unwanted request to another website.

**Interview Explanation:**

Suppose a customer logs into a banking application. The browser stores the authentication session cookie.

Now, the customer visits a malicious website while still logged in.

That malicious website may try to trigger a request to the banking application, such as changing account details.

Since the browser automatically sends the session cookie, the banking application might process the unwanted request if it doesn't have proper CSRF protection.

To prevent this, Spring Security provides CSRF protection using CSRF tokens.

**Purpose:**

- Prevent unauthorized requests made through a user's authenticated browser.
- Protect applications that use automatically transmitted credentials, especially session cookies.

**Sample code:**

```java
http
    .csrf(csrf -> csrf
        .csrfTokenRepository(
            CookieCsrfTokenRepository.withHttpOnlyFalse()
        )
    );
```

**Limitation:**

CSRF protection does not prevent XSS attacks. Also, disabling CSRF just because an application uses JWT is not automatically safe. It depends on how credentials are transported and whether browsers send them automatically.

---

## 66. What is CORS?

**Definition:**

CORS stands for Cross-Origin Resource Sharing. It is a browser security mechanism that controls whether a frontend application from one origin can access resources from another origin.

**Interview Explanation:**

Suppose our React frontend runs on:

```text
http://localhost:3000
```

Our Spring Boot backend runs on:

```text
http://localhost:8080
```

Both have different origins because their ports are different.

When React calls the Spring Boot API, the browser checks whether the backend allows requests from that frontend origin.

If the backend doesn't allow it, the browser blocks access to the response.

We configure CORS in Spring Boot to allow trusted frontend origins.

**Sample code:**

```java
@Bean
public CorsConfigurationSource corsConfigurationSource() {

    CorsConfiguration config = new CorsConfiguration();

    config.setAllowedOrigins(
        List.of("http://localhost:3000")
    );

    config.setAllowedMethods(
        List.of("GET", "POST", "PUT", "DELETE")
    );

    config.setAllowedHeaders(
        List.of("Authorization", "Content-Type")
    );

    config.setAllowCredentials(true);

    UrlBasedCorsConfigurationSource source =
        new UrlBasedCorsConfigurationSource();

    source.registerCorsConfiguration("/**", config);

    return source;
}
```

Enable it in Spring Security:

```java
http.cors(Customizer.withDefaults());
```

**Purpose:**

- Allow trusted frontend applications to access backend APIs.
- Control cross-origin browser requests.
- Prevent unauthorized cross-origin access through browser security policies.

**Limitation:**

CORS is not an authentication or authorization mechanism. Non-browser clients are not restricted by browser CORS enforcement. Avoid using wildcard origins with credentials.

---

## 67. What is Session Management?

**Definition:**

Session management is the process of creating, maintaining, controlling and terminating a user's authenticated session.

**Interview Explanation:**

Suppose a customer logs into a banking application.

After successful authentication, the server creates a session and associates it with that customer.

For subsequent requests, the browser sends the session ID, and the server identifies the customer using that session.

Spring Security provides session management features to control how sessions are created, maintained and invalidated.

**Purpose:**

- Maintain authenticated user state.
- Control session lifecycle.
- Manage session security.
- Handle logout and session expiration.

**Limitation:**

Session-based authentication requires session storage and management. In distributed applications, session sharing or another suitable architecture may be required.

---

## 68. What are Session Creation Policies?

**Definition:**

Session creation policies determine how Spring Security creates and uses HTTP sessions during authentication.

**Interview Explanation:**

In Spring Security, we can configure whether the application should always create a session, create one when required, never create one itself, or avoid using sessions entirely.

Spring Security provides four policies.

**1. ALWAYS**

Always create an HTTP session.

**2. IF_REQUIRED**

Create a session only when necessary. This is the default policy.

**3. NEVER**

Spring Security will not create a session, but it can use an existing session.

**4. STATELESS**

Spring Security will neither create nor use an HTTP session to obtain the SecurityContext.

**Sample code:**

```java
http.sessionManagement(session ->
    session.sessionCreationPolicy(
        SessionCreationPolicy.STATELESS
    )
);
```

**Purpose:**

To configure session behavior based on application architecture.

**Limitation:**

Choosing the wrong policy can cause unexpected authentication behavior. Stateless authentication also requires proper token lifecycle management.

---

## 69. What is Concurrent Session Control?

**Definition:**

Concurrent session control is a Spring Security feature that restricts how many active sessions a user can maintain simultaneously.

**Interview Explanation:**

Suppose a customer logs into a banking application from one browser.

Later, the same customer tries to log in from another browser.

If our application allows only one active session per user, Spring Security can restrict the second login or invalidate the previous session based on the configured strategy.

**Sample code:**

```java
http
    .sessionManagement(session -> session
        .maximumSessions(1)
    );
```

**Purpose:**

- Restrict simultaneous login sessions.
- Control session usage.
- Reduce risks associated with shared accounts.

**Limitation:**

This feature is primarily designed for session-based authentication. In distributed deployments, session tracking needs appropriate shared-session support. It does not automatically limit JWT usage.

---

## 70. What is Exception Handling in Spring Security?

**Definition:**

Exception handling in Spring Security is the process of handling authentication and authorization failures and returning appropriate HTTP responses.

**Interview Explanation:**

Suppose a customer requests an API without providing a valid JWT.

Spring Security identifies that the request is unauthenticated and handles the failure through its authentication entry point.

Now suppose a customer successfully logs in but tries to access an ADMIN-only API.

In this case, the customer is authenticated but doesn't have the required permission. Spring Security handles this through an access denied handler.

**Purpose:**

- Handle authentication failures.
- Handle authorization failures.
- Return appropriate HTTP status codes.
- Provide consistent error responses.

**Limitation:**

We should not expose internal exception details, stack traces or sensitive authentication information in API responses.

---

## 71. What is AuthenticationEntryPoint?

**Definition:**

AuthenticationEntryPoint is a Spring Security interface used to handle requests from unauthenticated users when authentication is required.

**Interview Explanation:**

Suppose a customer tries to access an account API without providing a JWT.

Spring Security identifies that the user is not authenticated.

At this point, AuthenticationEntryPoint handles the failure and returns an appropriate response, commonly HTTP 401 Unauthorized for REST APIs.

**Sample code:**

```java
@Component
public class CustomAuthenticationEntryPoint
        implements AuthenticationEntryPoint {

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception)
            throws IOException {

        response.setStatus(
            HttpServletResponse.SC_UNAUTHORIZED
        );

        response.setContentType("application/json");

        response.getWriter().write(
            "{\"message\":\"Authentication required\"}"
        );
    }
}
```

Configure it:

```java
http.exceptionHandling(ex ->
    ex.authenticationEntryPoint(
        customAuthenticationEntryPoint
    )
);
```

**Purpose:**

- Handle unauthenticated requests.
- Return HTTP 401 responses.
- Customize authentication failure responses.

**Limitation:**

AuthenticationEntryPoint is not intended for handling authenticated users who lack the required permissions. That is generally handled by AccessDeniedHandler.

---

## 72. What is AccessDeniedHandler?

**Definition:**

AccessDeniedHandler is a Spring Security interface used to handle authorization failures when an authenticated user tries to access a resource without sufficient permissions.

**Interview Explanation:**

Suppose a CUSTOMER successfully logs into a banking application.

Now the customer tries to access an API that requires ADMIN authority.

The customer is authenticated, but they don't have the required permission.

Spring Security invokes AccessDeniedHandler, which commonly returns HTTP 403 Forbidden.

**Sample code:**

```java
@Component
public class CustomAccessDeniedHandler
        implements AccessDeniedHandler {

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException exception)
            throws IOException {

        response.setStatus(
            HttpServletResponse.SC_FORBIDDEN
        );

        response.setContentType("application/json");

        response.getWriter().write(
            "{\"message\":\"You do not have permission\"}"
        );
    }
}
```

Configure it:

```java
http.exceptionHandling(ex ->
    ex.accessDeniedHandler(customAccessDeniedHandler)
);
```

**Purpose:**

- Handle authorization failures.
- Return HTTP 403 responses.
- Customize access-denied messages.

**Limitation:**

It does not authenticate users. It handles requests where the authenticated user lacks sufficient access.

---

## 73. What is a Custom Authentication Failure Handler?

**Definition:**

A custom authentication failure handler allows us to define what happens when an authentication attempt fails.

**Interview Explanation:**

Suppose a user enters an incorrect username or password on the banking login page.

By default, Spring Security provides authentication failure handling.

But sometimes our application needs a customized response, such as an invalid-credentials message or an audit log entry.

We can implement AuthenticationFailureHandler to customize that behavior.

**Sample code:**

```java
@Component
public class CustomAuthenticationFailureHandler
        implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception)
            throws IOException {

        response.setStatus(
            HttpServletResponse.SC_UNAUTHORIZED
        );

        response.setContentType("application/json");

        response.getWriter().write(
            "{\"message\":\"Invalid username or password\"}"
        );
    }
}
```

Configure for form login:

```java
http.formLogin(form ->
    form.failureHandler(customFailureHandler)
);
```

**Purpose:**

- Customize failed login responses.
- Log authentication failures.
- Integrate login failure handling with application requirements.

**Limitation:**

AuthenticationFailureHandler handles authentication attempts that fail. It is different from AuthenticationEntryPoint, which handles unauthenticated access to protected resources.

---

## 74. What is a Custom Access Denied Response?

**Definition:**

A custom access denied response is an application-defined error response returned when an authenticated user tries to access a resource without the required permission.

**Interview Explanation:**

Suppose a BANK_MANAGER tries to access an ADMIN-only API.

The user is authenticated, but the application does not allow that operation.

Instead of returning a generic error, we can return a structured JSON response explaining that the user doesn't have permission.

**Sample response:**

```json
{
  "status": 403,
  "error": "FORBIDDEN",
  "message": "You do not have permission to perform this operation"
}
```

We can implement this using AccessDeniedHandler.

**Purpose:**

- Provide consistent API error responses.
- Improve frontend error handling.
- Avoid exposing internal security details.

**Limitation:**

A custom error response does not change the actual authorization decision. The user must still be denied access.

---

## 75. What are Security Headers?

**Definition:**

Security headers are HTTP response headers that instruct browsers to apply additional security restrictions when handling application content.

**Interview Explanation:**

When a banking application sends a response to the browser, we can include security headers to reduce risks such as clickjacking and certain content-injection attacks.

For example, X-Frame-Options can restrict whether our application can be embedded inside another website.

Spring Security provides default security header support and allows customization.

**Common security headers:**

| Header                    | Purpose                              |
| ------------------------- | ------------------------------------ |
| X-Content-Type-Options    | Prevent MIME-type sniffing           |
| X-Frame-Options           | Control framing and clickjacking     |
| Content-Security-Policy   | Restrict allowed content sources     |
| Strict-Transport-Security | Enforce HTTPS in supporting browsers |
| Referrer-Policy           | Control referrer information         |

**Sample code:**

```java
http.headers(headers ->
    headers
        .frameOptions(frame ->
            frame.deny()
        )
        .contentTypeOptions(Customizer.withDefaults())
);
```

**Purpose:**

- Add browser-level security protections.
- Reduce common web attack risks.
- Control browser content behavior.

**Limitation:**

Security headers are not a replacement for input validation, authorization or secure coding practices. Incorrect policies can also break application functionality.

---

## 76. What are XSS and SQL Injection?

These are two common web application security vulnerabilities.

### A. Cross-Site Scripting (XSS)

**Definition:**

XSS is a security vulnerability where an attacker injects malicious JavaScript into a web page that is viewed by other users.

**Interview Explanation:**

Suppose a banking application allows customers to enter feedback.

An attacker submits malicious JavaScript instead of normal text.

If the application displays that content without proper output encoding, the browser may execute the injected script.

This could allow attackers to steal sensitive information or perform unwanted actions in the user's browser.

**Prevention:**

- Encode output appropriately.
- Sanitize untrusted HTML when HTML is required.
- Use Content Security Policy.
- Avoid unsafe DOM manipulation.
- Protect authentication credentials.

**Limitation:**

CSP alone cannot eliminate every XSS vulnerability. Proper output encoding and safe frontend coding are essential.

### B. SQL Injection

**Definition:**

SQL Injection is a vulnerability where an attacker manipulates SQL queries through malicious input.

**Interview Explanation:**

Suppose a banking application creates SQL queries by directly concatenating user input.

An attacker may provide specially crafted input to change the intended SQL query and access unauthorized database information.

To prevent this, we should use parameterized queries or prepared statements instead of directly concatenating user input.

**Unsafe code:**

```java
String sql =
    "SELECT * FROM users WHERE username = '"
    + username + "'";
```

**Safe approach:**

```java
String sql =
    "SELECT * FROM users WHERE username = ?";

PreparedStatement ps =
    connection.prepareStatement(sql);

ps.setString(1, username);
```

With Spring Data JPA:

```java
Optional<User> findByUsername(String username);
```

**Purpose of prevention:**

- Protect application data.
- Prevent unauthorized database access.
- Protect data confidentiality and integrity.

**Limitation:**

Parameterized queries prevent SQL injection in parameter values, but dynamic SQL identifiers and other query construction still require careful validation.

---

## 77. What is Secure Password Storage?

**Definition:**

Secure password storage means storing passwords using a strong one-way password hashing algorithm instead of storing plain-text passwords.

**Interview Explanation:**

Suppose a customer registers with a password in our banking application.

We should never store that password directly in the database.

Instead, we use a password hashing algorithm such as BCrypt to generate a password hash and store that hash.

During login, Spring Security compares the entered password against the stored hash using the configured PasswordEncoder.

We never need to decrypt the original password.

**Sample code:**

```java
@Bean
public PasswordEncoder passwordEncoder() {

    return new BCryptPasswordEncoder();
}
```

Encoding a password:

```java
String encodedPassword =
    passwordEncoder.encode("MyPassword123");
```

Matching during login:

```java
boolean matches =
    passwordEncoder.matches(
        "MyPassword123",
        encodedPassword
    );
```

**Purpose:**

- Protect passwords if the database is compromised.
- Avoid plain-text password storage.
- Support secure password verification.

**Limitation:**

Password hashing does not protect against weak passwords, phishing or credential theft. Use appropriate password policies and modern password hashing algorithms with suitable work factors.

---

## 78. What are HTTPS and TLS?

**Definition:**

HTTPS stands for Hypertext Transfer Protocol Secure. It is HTTP communication protected using TLS (Transport Layer Security).

TLS provides encryption, integrity and server authentication during communication.

**Interview Explanation:**

Suppose a customer logs into a banking application and sends their username and password.

If the application uses plain HTTP, the communication is not encrypted by TLS and sensitive information could be exposed during transmission.

To prevent this, banking applications use HTTPS.

HTTPS uses TLS to establish a secure connection between the browser and backend server.

During the TLS handshake, the server presents its certificate, the browser verifies it, and both parties establish shared encryption keys.

After that, application data is transmitted through the protected connection.

**Purpose:**

- Encrypt data during transmission.
- Protect data integrity.
- Authenticate the server through its certificate.
- Protect credentials and sensitive API communication.

**Limitation:**

HTTPS protects data in transit, but it does not automatically protect against application vulnerabilities, compromised devices, malicious insiders or insecure backend storage.

---

# Complete Advanced Spring Security Understanding

Consider a customer using a banking application.

1. The customer communicates with the backend through HTTPS.
2. CORS determines whether the browser is allowed to access the backend from the frontend origin.
3. CSRF protection helps prevent forged browser requests when automatically transmitted credentials are used.
4. Spring Security manages the customer's authentication session or stateless token configuration.
5. The JWT filter or session authentication mechanism identifies the customer.
6. Authorization determines whether the customer can perform the requested operation.
7. Security headers provide additional browser-side protections.
8. Input validation and safe query handling help prevent XSS and SQL injection.
9. BCrypt protects stored passwords.
10. Exception handling returns appropriate 401 and 403 responses.

# Important Interview Differences

| Concepts                     | Key difference                                                                         |
| ---------------------------- | -------------------------------------------------------------------------------------- |
| CSRF vs CORS                 | CSRF prevents forged authenticated requests; CORS controls browser cross-origin access |
| AuthenticationEntryPoint     | Handles unauthenticated access                                                         |
| AccessDeniedHandler          | Handles insufficient permissions                                                       |
| AuthenticationFailureHandler | Handles failed authentication attempts                                                 |
| 401 vs 403                   | 401 = unauthenticated; 403 = authenticated but not authorized                          |
| Session vs Stateless         | Server-managed session vs authentication without traditional HTTP session              |
| BCrypt vs Encryption         | BCrypt is one-way hashing; encryption is reversible with the appropriate key           |
| HTTP vs HTTPS                | HTTPS protects HTTP communication using TLS                                            |

# Interview Closing Explanation

"In Spring Security, advanced security features help us protect applications at different levels. CSRF and CORS handle different browser security concerns. Session management controls authenticated sessions, while AuthenticationEntryPoint and AccessDeniedHandler handle security failures. We also use security headers, secure password hashing, input validation and HTTPS to protect the application against common security threats."
