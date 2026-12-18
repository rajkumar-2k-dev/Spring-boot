# Phase 3 – Spring Security Configuration & Authentication

## Interview Preparation Notes (Topics 23–35)

---

## 23. Spring Security Dependencies

### What are Spring Security dependencies?

Spring Security dependencies are libraries that we add to our Spring Boot application to implement authentication, authorization and other security features.

In simple words, dependencies provide the security functionality that our application needs instead of us implementing everything manually.

### Why do we need them?

Suppose we are developing a banking application.

We need:

- Spring Security to protect APIs.
- Spring Web to create REST APIs.
- Spring Data JPA to communicate with the database.
- MySQL Driver to connect with MySQL.

Each dependency provides a different responsibility.

### Important dependencies

| Dependency           | Responsibility                                   |
| -------------------- | ------------------------------------------------ |
| Spring Web           | Create REST APIs                                 |
| Spring Security      | Authentication and authorization                 |
| Spring Data JPA      | Database operations                              |
| MySQL Driver         | Connect Java application with MySQL              |
| Spring Boot DevTools | Automatic application restart during development |

### Maven dependencies

```xml
<!-- REST API -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<!-- Spring Security -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<!-- Spring Data JPA -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<!-- MySQL Driver -->
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

### Interview answer

"In a Spring Boot application, we add Spring Security starter dependency to implement authentication and authorization. If we are developing REST APIs, we also need Spring Web. For database-based authentication, we generally use Spring Data JPA and a database driver such as MySQL Connector."

---

## 24. Default Spring Security Configuration

### What is Default Spring Security Configuration?

When we add Spring Security dependency to a Spring Boot application without creating our own security configuration, Spring Boot automatically provides a default security setup.

In simple words, we don't need to write any security configuration initially. Spring Boot protects the application automatically.

### Why do we need it?

Imagine we have created a banking application with several APIs.

Without security, anyone might access protected endpoints.

Spring Boot provides default security so that our application is not left unprotected simply because we haven't configured security yet.

### What happens internally?

When we add:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

Spring Boot's security auto-configuration provides:

1. Default security filter infrastructure.
2. Default authentication configuration.
3. A generated default user.
4. A generated password.
5. Form-based login support.
6. HTTP Basic authentication support.
7. Authentication requirement for requests by default.

### Default username and password

Username:

```text
user
```

Password:

```text
Generated automatically in application console
```

Example console output:

```text
Using generated security password: xxxxxxxx
```

### What happens when we access an API?

Suppose we have:

```java
@RestController
public class BankingController {

    @GetMapping("/account")
    public String account() {
        return "Account Details";
    }
}
```

If we access:

```text
GET http://localhost:8080/account
```

Spring Security requires authentication.

Without valid credentials, access is rejected.

### Important point

Spring Boot's default security configuration is not the same as our custom SecurityFilterChain configuration.

When we define our own SecurityFilterChain bean, Spring Boot's default web security configuration backs off, allowing our custom rules to take effect.

Depending on the beans we define, Boot may also back off from providing its default user configuration.

### Interview answer

"When we add Spring Security dependency to a Spring Boot application, Spring Boot automatically configures basic security. It creates a default user with a generated password, enables form login and HTTP Basic authentication, and protects all requests by default. We can override these defaults by defining our own SecurityFilterChain bean."

---

## 25. Custom SecurityFilterChain Configuration

### What is Custom SecurityFilterChain Configuration?

Custom SecurityFilterChain configuration means defining our own security rules instead of depending on Spring Boot's default security configuration.

In simple words, we decide which APIs are public, which APIs require authentication and which APIs require particular roles.

### Why do we need it?

Consider a banking application.

We have three types of APIs:

- Public APIs – No login required.
- Customer APIs – Customer login required.
- Admin APIs – Only administrators can access.

Default security cannot represent all our application-specific requirements. So we configure our own rules.

### Code

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth

                .requestMatchers("/api/public/**")
                .permitAll()

                .requestMatchers("/api/admin/**")
                .hasRole("ADMIN")

                .requestMatchers("/api/customer/**")
                .hasRole("CUSTOMER")

                .anyRequest()
                .authenticated()
            )

            .formLogin(Customizer.withDefaults());

        return http.build();
    }
}
```

### Understand the code

**1. `@Configuration`**

Tells Spring that this class contains bean configuration.

**2. `@EnableWebSecurity`**

Enables Spring Security's web security support.

**3. `@Bean`**

Registers the returned SecurityFilterChain as a Spring bean.

**4. `HttpSecurity`**

Provides the API to configure HTTP security features.

**5. `authorizeHttpRequests()`**

Defines authorization rules for incoming requests.

**6. `http.build()`**

Builds and returns the configured SecurityFilterChain.

### Responsibility

- Defines authentication mechanisms.
- Configures authorization rules.
- Configures CSRF protection.
- Configures session management.
- Configures login and logout behavior.

### Interview answer

"Custom SecurityFilterChain allows us to define our application's security requirements. We configure it using HttpSecurity and define rules such as permitAll, authenticated and hasRole. Spring Security builds the filter chain based on these configurations, and FilterChainProxy uses the chain for incoming requests."

---

## 26. In-Memory Authentication

### What is In-Memory Authentication?

In-memory authentication means storing user details inside the application's memory instead of retrieving them from a database.

In simple words, we define usernames, passwords and roles directly in our application configuration.

### Why do we need it?

Suppose we are developing a small application or testing Spring Security.

We don't want to create a database and user management functionality immediately.

We can create test users in memory and understand the authentication process.

### Code

```java
@Configuration
public class SecurityConfig {

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder passwordEncoder) {

        UserDetails customer = User.builder()
            .username("rajkumar")
            .password(
                passwordEncoder.encode("password123")
            )
            .roles("CUSTOMER")
            .build();

        UserDetails admin = User.builder()
            .username("admin")
            .password(
                passwordEncoder.encode("admin123")
            )
            .roles("ADMIN")
            .build();

        return new InMemoryUserDetailsManager(
            customer,
            admin
        );
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

### How does it work?

1. We create user objects using User.builder().
2. We define their usernames and passwords.
3. We assign roles.
4. We register them with InMemoryUserDetailsManager.
5. When authentication happens, Spring Security loads user information from memory.

### Responsibility

- Stores user details in application memory.
- Provides user information during authentication.
- Useful for testing and demonstrations.

### Limitations

- Users are not permanently stored.
- Restarting the application removes runtime changes.
- Not suitable as the main user store for most production banking applications.

### Interview answer

"In-memory authentication means storing user information inside application memory instead of using a database. Spring Security provides InMemoryUserDetailsManager for this purpose. It is useful for learning, testing and small applications where persistent user storage is not required."

---

## 27. Database-Based Authentication

### What is Database-Based Authentication?

Database-based authentication means retrieving user information from a database and validating the submitted credentials against the stored user information.

In simple words, instead of hardcoding usernames and passwords in our application, we store users in MySQL or another database.

### Why do we need it?

Consider a banking application with thousands of customers.

We cannot manually create every customer inside our Java configuration.

We need a database to store and manage customer login information.

### Database structure

```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL
);
```

Example:

| id  | username | password    | role     |
| --- | -------- | ----------- | -------- |
| 1   | rajkumar | BCrypt hash | CUSTOMER |
| 2   | admin    | BCrypt hash | ADMIN    |

### Architecture

```text
Client
  |
  v
Authentication Filter
  |
  v
AuthenticationManager
  |
  v
ProviderManager
  |
  v
DaoAuthenticationProvider
  |
  v
UserDetailsService
  |
  v
UserRepository
  |
  v
MySQL Database
  |
  v
UserDetails
  |
  v
PasswordEncoder
  |
  v
Authentication Success
```

### Important components

**Entity**

Represents the database users table.

**Repository**

Retrieves user details from the database.

**UserDetailsService**

Loads the user using the username.

**DaoAuthenticationProvider**

Coordinates database-based username/password verification.

**PasswordEncoder**

Verifies the submitted password against the stored hash.

### Interview answer

"Database-based authentication means storing user credentials in a database instead of hardcoding them in the application. We implement UserDetailsService and retrieve user information through our repository. DaoAuthenticationProvider uses the returned UserDetails and PasswordEncoder to verify the credentials."

---

## 28. Custom UserDetailsService

### What is Custom UserDetailsService?

Custom UserDetailsService is our own implementation of Spring Security's UserDetailsService interface.

We implement it when we want to load user information from our application's database or another custom user store.

### Why do we need it?

Spring Security doesn't automatically know our database table structure.

For example, our users table may contain:

- Customer username.
- Encoded password.
- Customer role.
- Account status.

We implement UserDetailsService to retrieve this information and convert it into a format Spring Security understands.

### Code

```java
@Service
public class CustomUserDetailsService
        implements UserDetailsService {

    private final UserRepository repository;

    public CustomUserDetailsService(
            UserRepository repository) {

        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(
            String username) {

        AppUser user = repository
            .findByUsername(username)
            .orElseThrow(() ->
                new UsernameNotFoundException(
                    "User not found"
                )
            );

        return User.builder()
            .username(user.getUsername())
            .password(user.getPassword())
            .roles(user.getRole())
            .build();
    }
}
```

### How does it work?

1. DaoAuthenticationProvider receives an authentication request.
2. It calls loadUserByUsername().
3. Our CustomUserDetailsService receives the username.
4. It calls UserRepository.
5. Repository retrieves the user from the database.
6. The service converts the database entity into UserDetails.
7. It returns UserDetails to DaoAuthenticationProvider.

### Important point

UserDetailsService does not validate passwords.

Its responsibility is to load user details.

Password verification happens inside the authentication provider using PasswordEncoder.

### Interview answer

"CustomUserDetailsService is our implementation of UserDetailsService. We use it to retrieve user information from our database through the repository. It converts our database entity into a UserDetails object and returns it to DaoAuthenticationProvider for authentication."

---

## 29. Password Encoding – BCrypt

### What is BCrypt?

BCrypt is a password hashing algorithm used to securely store passwords.

Spring Security provides BCryptPasswordEncoder as an implementation of PasswordEncoder.

In simple words, instead of storing the actual password in the database, we store its BCrypt hash.

### Why do we need it?

Suppose a customer registers with:

```text
password123
```

If we store this password directly in MySQL, anyone who gains access to the database can read it.

Instead, we convert it into a BCrypt hash before storing it.

### Code

```java
@Bean
public PasswordEncoder passwordEncoder() {

    return new BCryptPasswordEncoder();
}
```

During registration:

```java
String rawPassword = "password123";

String encodedPassword =
    passwordEncoder.encode(rawPassword);
```

Save the encoded password in the database.

### Example

```text
Raw Password:
password123

BCrypt Hash:
$2a$10$xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
```

The actual hash will be different.

### Important characteristics

- BCrypt is a one-way password hashing algorithm.
- It uses a salt.
- It is intentionally computationally expensive.
- Encoding the same password multiple times can produce different hashes.
- We cannot decrypt a BCrypt hash to retrieve the original password.

### Responsibility

- Protects stored passwords.
- Makes offline password guessing more expensive.
- Provides password hashing and verification functionality.

### Interview answer

"BCrypt is a one-way password hashing algorithm used to securely store passwords. Spring Security provides BCryptPasswordEncoder. During registration, we encode the raw password and store the resulting hash in the database. During login, we use matches() to verify the submitted password against the stored hash."

---

## 30. Password Matching

### What is Password Matching?

Password matching means verifying whether the password submitted by the user matches the encoded password stored in the database.

In simple words, during login, we need to check whether the customer has entered the correct password.

### Why do we need it?

Suppose our database contains:

```text
Username: rajkumar

Encoded Password:
$2a$10$xxxxxxxxxxxxxxxxxxxxxxxxxxxx
```

The customer enters:

```text
password123
```

We need to verify whether this raw password matches the stored BCrypt hash.

### Code

```java
String rawPassword = "password123";

String storedPassword =
    user.getPassword();

boolean matched =
    passwordEncoder.matches(
        rawPassword,
        storedPassword
    );
```

### Possible results

Correct password:

```java
true
```

Incorrect password:

```java
false
```

### Important difference: encode() vs matches()

**encode()**

Used mainly during registration or password changes.

```java
passwordEncoder.encode("password123");
```

It generates a password hash.

**matches()**

Used during authentication.

```java
passwordEncoder.matches(
    "password123",
    storedEncodedPassword
);
```

It checks whether the submitted password matches the stored hash.

### Important interview point

Why don't we use equals() to compare passwords?

Because BCrypt uses a random salt. Encoding the same password again can produce a different hash.

Therefore, we use matches() instead of equals().

### Interview answer

"Password matching is the process of verifying the raw password entered by the user against the encoded password stored in the database. We use PasswordEncoder.matches() for this. We should not use equals() because BCrypt generates salted hashes, so the same password can produce different encoded values."

---

## 31. Role-Based Authorization

### What is Role-Based Authorization?

Role-based authorization means allowing or restricting access to application resources based on the user's assigned role.

In simple words, after identifying who the user is, we check what that user is allowed to do.

### Why do we need it?

Consider a banking application.

We have different users:

- CUSTOMER – Can view their own accounts.
- ADMIN – Can access administrative functions.
- BANK_MANAGER – Can access manager-specific functions.

Not every authenticated user should have access to every API.

### Code

```java
@Bean
public SecurityFilterChain securityFilterChain(
        HttpSecurity http) throws Exception {

    http.authorizeHttpRequests(auth -> auth

        .requestMatchers("/api/admin/**")
        .hasRole("ADMIN")

        .requestMatchers("/api/customer/**")
        .hasRole("CUSTOMER")

        .anyRequest()
        .authenticated()
    );

    return http.build();
}
```

### How does it work?

Suppose the database contains:

```text
Username: rajkumar
Role: CUSTOMER
```

When Rajkumar authenticates successfully, Spring Security creates an authenticated object with:

```text
ROLE_CUSTOMER
```

If he requests:

```text
/api/admin/dashboard
```

Spring Security checks whether he has ROLE_ADMIN.

He doesn't have it.

Therefore, access is denied with HTTP 403 Forbidden.

### Important: hasRole() vs hasAuthority()

**hasRole()**

```java
.hasRole("ADMIN")
```

Spring Security automatically checks for:

```text
ROLE_ADMIN
```

**hasAuthority()**

```java
.hasAuthority("ROLE_ADMIN")
```

It checks the exact authority supplied.

For example, if you use:

```java
.roles("ADMIN")
```

Spring Security creates the authority:

```text
ROLE_ADMIN
```

But if you use:

```java
.authorities("ACCOUNT_VIEW")
```

The authority is:

```text
ACCOUNT_VIEW
```

### Interview answer

"Role-based authorization means restricting application resources based on the roles assigned to users. For example, in a banking application, customers can access customer APIs, whereas administrators can access administrative APIs. We can configure this using hasRole() or hasAuthority() in Spring Security."

---

## 32. URL-Based Authorization

### What is URL-Based Authorization?

URL-based authorization means defining security rules based on the HTTP request URL and, optionally, the HTTP method.

In simple words, we decide which users can access which endpoints based on their URL patterns.

### Why do we need it?

Consider a banking application.

Different endpoints have different security requirements.

| API                | Access              |
| ------------------ | ------------------- |
| `/api/public/**`   | Everyone            |
| `/api/customer/**` | CUSTOMER            |
| `/api/admin/**`    | ADMIN               |
| `/api/account/**`  | Authenticated users |

We can define all these rules centrally in SecurityConfig.

### Code

```java
@Bean
public SecurityFilterChain securityFilterChain(
        HttpSecurity http) throws Exception {

    http.authorizeHttpRequests(auth -> auth

        .requestMatchers("/api/public/**")
        .permitAll()

        .requestMatchers("/api/admin/**")
        .hasRole("ADMIN")

        .requestMatchers("/api/customer/**")
        .hasRole("CUSTOMER")

        .requestMatchers("/api/account/**")
        .authenticated()

        .anyRequest()
        .denyAll()
    );

    return http.build();
}
```

### HTTP method-based authorization

We can also restrict access based on HTTP methods.

Example:

```java
.requestMatchers(
    HttpMethod.GET,
    "/api/accounts/**"
).hasAuthority("ACCOUNT_VIEW")

.requestMatchers(
    HttpMethod.POST,
    "/api/accounts/**"
).hasAuthority("ACCOUNT_CREATE")
```

### Important point

Spring Security evaluates authorization matchers in their configured order. The first matching rule is applied.

Therefore, more specific rules should generally come before broader rules.

### Interview answer

"URL-based authorization allows us to configure access rules based on request URL patterns and HTTP methods. For example, public APIs can use permitAll(), customer APIs can use hasRole('CUSTOMER'), and admin APIs can use hasRole('ADMIN'). We configure these rules centrally using authorizeHttpRequests()."

---

## 33. Public vs Protected APIs

### What is a Public API?

A public API is an endpoint that can be accessed without providing authentication credentials.

Example:

```text
/api/public/branches
/api/public/products
/api/public/interest-rates
```

### What is a Protected API?

A protected API requires authentication or specific authorization before allowing access.

Example:

```text
/api/customer/profile
/api/account/balance
/api/admin/dashboard
```

### Why do we need both?

In a banking application, some information should be publicly accessible.

For example:

- Branch information.
- Banking products.
- Interest rates.

But sensitive information should be protected.

For example:

- Account balance.
- Customer profile.
- Transaction history.
- Payment details.

### Code

```java
@Bean
public SecurityFilterChain securityFilterChain(
        HttpSecurity http) throws Exception {

    http.authorizeHttpRequests(auth -> auth

        .requestMatchers("/api/public/**")
        .permitAll()

        .requestMatchers("/api/customer/**")
        .authenticated()

        .anyRequest()
        .authenticated()
    );

    return http.build();
}
```

### Important difference

| Public API                    | Protected API                           |
| ----------------------------- | --------------------------------------- |
| No authentication required    | Authentication required                 |
| Uses permitAll()              | Uses authenticated() or role rules      |
| Accessible to anonymous users | Requires a valid authenticated identity |
| Example: Branch details       | Example: Account balance                |

### Important interview point

Does permitAll() mean the request completely bypasses Spring Security?

No.

The request still passes through the security filter chain. The authorization rule simply allows access without requiring an authenticated user.

### Interview answer

"Public APIs are endpoints that can be accessed without authentication, whereas protected APIs require users to authenticate before accessing them. In Spring Security, we configure public endpoints using permitAll() and protected endpoints using authenticated() or role-based rules."

---

## 34. Form-Based Login

### What is Form-Based Login?

Form-based login is an authentication mechanism where the user enters their username and password through a login form.

Spring Security provides built-in form login support.

In simple words, when a user accesses a protected web page without logging in, Spring Security redirects them to a login page.

### Why do we need it?

Consider an internet banking web application.

The customer opens the banking website.

If the customer is not authenticated, the application displays a login page.

After entering the correct credentials, Spring Security authenticates the customer and allows access to the requested page.

### Enable form login

```java
@Bean
public SecurityFilterChain securityFilterChain(
        HttpSecurity http) throws Exception {

    http
        .authorizeHttpRequests(auth -> auth

            .requestMatchers("/login")
            .permitAll()

            .anyRequest()
            .authenticated()
        )

        .formLogin(Customizer.withDefaults());

    return http.build();
}
```

### How does it work internally?

1. Customer accesses a protected URL.
2. Spring Security finds that the user is not authenticated.
3. The authentication entry point redirects the browser to the login page.
4. Customer enters username and password.
5. The login request is processed by UsernamePasswordAuthenticationFilter.
6. The filter creates an unauthenticated UsernamePasswordAuthenticationToken.
7. It sends the token to AuthenticationManager.
8. AuthenticationManager delegates to AuthenticationProvider.
9. Credentials are validated.
10. On success, Spring Security establishes the authenticated security context.
11. The browser is redirected to the originally requested page, when applicable.

### Important components

**UsernamePasswordAuthenticationFilter**

Processes the form login request.

**AuthenticationManager**

Coordinates authentication.

**AuthenticationProvider**

Validates the credentials.

**SecurityContextHolder**

Holds the authenticated user's security context for the current processing.

**SecurityContextRepository and session infrastructure**

Help persist and restore the security context across requests.

### Default login URL

```text
/login
```

Default login processing URL:

```text
/login
```

Default form parameter names:

```text
username
password
```

### Interview answer

"Form-based login is an authentication mechanism where users provide their username and password through a login form. Spring Security provides built-in support using formLogin(). UsernamePasswordAuthenticationFilter processes the login submission and delegates authentication to AuthenticationManager. After successful authentication, Spring Security maintains the user's authenticated context, commonly using an HTTP session."

---

## 35. HTTP Basic Authentication

### What is HTTP Basic Authentication?

HTTP Basic Authentication is an authentication mechanism where the client sends the username and password through the HTTP Authorization header.

In simple words, Postman or another HTTP client sends credentials with the request instead of submitting a traditional login form.

### Why do we need it?

Suppose we are developing REST APIs for a banking application.

We want to test protected endpoints using Postman.

HTTP Basic Authentication allows us to provide credentials directly in Postman without creating a custom login page.

### Enable HTTP Basic

```java
@Bean
public SecurityFilterChain securityFilterChain(
        HttpSecurity http) throws Exception {

    http
        .authorizeHttpRequests(auth -> auth

            .requestMatchers("/api/public/**")
            .permitAll()

            .anyRequest()
            .authenticated()
        )

        .httpBasic(Customizer.withDefaults());

    return http.build();
}
```

### How does it work internally?

1. Client sends an HTTP request.
2. Client includes the Authorization header.
3. Credentials are Base64 encoded.
4. BasicAuthenticationFilter reads the Authorization header.
5. It decodes the username and password.
6. It creates an unauthenticated UsernamePasswordAuthenticationToken.
7. It sends the token to AuthenticationManager.
8. AuthenticationManager delegates to AuthenticationProvider.
9. UserDetailsService loads user information.
10. PasswordEncoder verifies the password.
11. If authentication succeeds, the authenticated object is stored in SecurityContextHolder.
12. The request proceeds to authorization checks.

### Example request

```http
GET /api/account HTTP/1.1
Host: localhost:8080
Authorization: Basic cmFqa3VtYXI6cGFzc3dvcmQxMjM=
```

Decoded credentials:

```text
rajkumar:password123
```

### Important technical points

- HTTP Basic uses Base64 encoding, not encryption.
- Anyone who can read the header can decode the credentials.
- Always use HTTPS in real applications.
- Basic Authentication typically requires credentials to be sent with each request.
- Spring Security can use session-based security context persistence depending on configuration, but HTTP Basic itself does not provide a login session.

### Form Login vs HTTP Basic

| Form-Based Login                          | HTTP Basic                                                  |
| ----------------------------------------- | ----------------------------------------------------------- |
| Uses login form                           | Uses Authorization header                                   |
| Username/password form submission         | Base64-encoded credentials                                  |
| Uses UsernamePasswordAuthenticationFilter | Uses BasicAuthenticationFilter                              |
| Common for browser-based applications     | Common for API testing and simple API clients               |
| Commonly uses HTTP session                | Does not inherently establish a login session               |
| Can redirect to login page                | Typically returns 401 with a Basic authentication challenge |

### Interview answer

"HTTP Basic Authentication is an authentication mechanism where the client sends username and password in the Authorization header using Base64 encoding. Spring Security uses BasicAuthenticationFilter to extract the credentials and delegates authentication to AuthenticationManager. The credentials are validated through AuthenticationProvider. We generally use HTTPS because Base64 is encoding, not encryption."

---

# Final Revision – Topics 23–35

| No. | Topic                                 | Remember this                       |
| --- | ------------------------------------- | ----------------------------------- |
| 23  | Spring Security Dependencies          | Add security functionality          |
| 24  | Default Spring Security Configuration | Automatic security setup            |
| 25  | Custom SecurityFilterChain            | Define our own security rules       |
| 26  | In-Memory Authentication              | Users stored in memory              |
| 27  | Database-Based Authentication         | Users loaded from database          |
| 28  | Custom UserDetailsService             | Load user details                   |
| 29  | Password Encoding – BCrypt            | Secure password hashing             |
| 30  | Password Matching                     | Verify raw password against hash    |
| 31  | Role-Based Authorization              | Access based on user roles          |
| 32  | URL-Based Authorization               | Access based on URL and HTTP method |
| 33  | Public vs Protected APIs              | Open access vs authenticated access |
| 34  | Form-Based Login                      | Browser login form                  |
| 35  | HTTP Basic Authentication             | Credentials in Authorization header |

---

# Important Differences for Interviews

### 1. Default vs Custom Security Configuration

- Default: Spring Boot configures security automatically.
- Custom: We define our own SecurityFilterChain and security rules.

### 2. In-Memory vs Database Authentication

- In-memory: User details are maintained in application memory.
- Database: User details are retrieved from persistent storage.

### 3. UserDetailsService vs CustomUserDetailsService

- UserDetailsService: Spring Security interface.
- CustomUserDetailsService: Our implementation of that interface.

### 4. encode() vs matches()

- encode(): Generates a password hash.
- matches(): Verifies a raw password against a stored hash.

### 5. hasRole() vs hasAuthority()

- hasRole("ADMIN"): Checks for ROLE_ADMIN.
- hasAuthority("ACCOUNT_VIEW"): Checks for the exact authority.

### 6. Form Login vs HTTP Basic

- Form Login: Credentials submitted through a login form.
- HTTP Basic: Credentials sent through an Authorization header.

---

# Final Interview Preparation Tip

Don't try to memorize all 13 topics separately.

Understand this practical banking application story:

First, we add Spring Security dependency. Spring Boot provides default security automatically. Then we create our own SecurityFilterChain to define which APIs are public and which APIs are protected.

For testing, we can start with in-memory authentication. In a real banking application, we generally use database-based authentication. We implement CustomUserDetailsService to load user details through our repository.

We use BCryptPasswordEncoder to encode passwords during registration and matches() to verify passwords during login.

After authentication, we use role-based and URL-based authorization to control access to banking APIs.

For browser-based applications, we can use form login. For simple API clients, we can use HTTP Basic Authentication over HTTPS.

If you understand this complete story, you can explain most beginner and intermediate Spring Security configuration and authentication questions in an interview.
