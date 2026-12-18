## Spring Security Archetechture

Spring Security follows a Servlet Filter-based architecture. When a request comes from the client, it first reaches the Servlet Container. DelegatingFilterProxy acts as a bridge between the Servlet Container and Spring Security.

It delegates the request to FilterChainProxy, which selects the appropriate SecurityFilterChain.

The security filters handle different responsibilities like authentication, CSRF protection, session management and authorization.

For username and password authentication, the authentication filter delegates to AuthenticationManager. AuthenticationManager uses an AuthenticationProvider to validate the credentials. The provider can use UserDetailsService to load user details and PasswordEncoder to verify the password.

After successful authentication, the authenticated user information is stored in SecurityContextHolder. Finally, authorization rules decide whether the user can access the requested resource.

# Phase 2 – Spring Security Architecture

## Interview Preparation Notes (Topics 11–22)

---

## 11. Spring Security Architecture

### What is Spring Security Architecture?

Spring Security follows a Servlet Filter-based architecture. When a request comes from a client, it first reaches the Servlet Container. Spring Security intercepts that request through its filter infrastructure and checks whether the user is authenticated and authorized to access the requested resource.

It uses different components like FilterChainProxy, SecurityFilterChain, AuthenticationManager and AuthenticationProvider to handle these responsibilities.

### Why do we need this architecture?

Imagine a banking application. A customer wants to check their account balance.

Before allowing access, the application needs to:

- Identify who the customer is.
- Verify their credentials.
- Check whether they have permission to access the account.
- Allow or reject the request.

Spring Security separates these responsibilities into different components.

### Main components

1. DelegatingFilterProxy – Connects Servlet Container with Spring Security.
2. FilterChainProxy – Selects the appropriate security filter chain.
3. SecurityFilterChain – Defines which security filters execute.
4. AuthenticationFilter – Extracts authentication credentials.
5. AuthenticationManager – Coordinates authentication.
6. AuthenticationProvider – Performs actual authentication.
7. UserDetailsService – Loads user details.
8. UserDetails – Represents user information.
9. PasswordEncoder – Verifies passwords.
10. DaoAuthenticationProvider – Performs database-based username/password authentication.

### Interview answer

"Spring Security follows a Servlet Filter-based architecture. Every incoming request passes through the security filter infrastructure before reaching the controller. These filters handle authentication, authorization, CSRF protection and other security-related operations. Spring Security uses components like AuthenticationManager, AuthenticationProvider and UserDetailsService to authenticate users and determine whether they can access protected resources."

---

## 12. DelegatingFilterProxy

### What is DelegatingFilterProxy?

DelegatingFilterProxy is a Servlet Filter provided by Spring Web. It acts as a bridge between the Servlet Container and Spring-managed filters.

In simple words, Tomcat understands Servlet Filters, while Spring manages its own beans. DelegatingFilterProxy connects these two worlds.

### Why do we need it?

Spring Security components are managed by the Spring IoC container.

However, incoming HTTP requests first reach the Servlet Container.

DelegatingFilterProxy allows the Servlet Container to invoke Spring-managed security infrastructure.

### Responsibility

- Receives filter invocation from the Servlet Container.
- Finds the target Spring-managed filter bean.
- Delegates the request to that filter.
- Connects Servlet filter processing with Spring.

### Important technical details

- It is a class.
- Package: `org.springframework.web.filter`
- It implements the Servlet Filter contract.
- Its target filter is normally `springSecurityFilterChain`, which refers to FilterChainProxy.

### Interview answer

"DelegatingFilterProxy acts as a bridge between the Servlet Container and Spring Security. Since Spring Security filters are managed by the Spring container, this proxy delegates the incoming Servlet filter request to the Spring-managed FilterChainProxy bean."

---

## 13. FilterChainProxy

### What is FilterChainProxy?

FilterChainProxy is the main entry point of Spring Security's filter infrastructure.

When DelegatingFilterProxy forwards a request, FilterChainProxy receives it and identifies which SecurityFilterChain should handle that request.

### Why do we need it?

Imagine a banking application with different security requirements.

- Public APIs may not require authentication.
- Customer APIs require customer authentication.
- Admin APIs require administrator permissions.

FilterChainProxy selects the matching SecurityFilterChain on the configured request based matchers.

### Responsibility

- Acts as the central security filter coordinator.
- Selects the matching SecurityFilterChain.
- Executes its security filters.
- Manages security filter processing and related infrastructure.

### Important technical details

- It is a class.
- Package: `org.springframework.security.web`
- It works with one or more SecurityFilterChain instances.

### Interview answer

"FilterChainProxy is the central entry point of Spring Security's filter infrastructure. It receives requests from DelegatingFilterProxy and checks which SecurityFilterChain matches the incoming request. It then executes the filters configured in that chain."

---

## 14. SecurityFilterChain

### What is SecurityFilterChain?

SecurityFilterChain is an interface that defines a collection of security filters that should execute for matching HTTP requests.

In simple words, it defines which security filters should be applied to a particular type of request.

### Why do we need it?

Different APIs may have different security requirements.

For example:

- `/api/public/**` – Public access.
- `/api/customer/**` – Authenticated customer access.
- `/api/admin/**` – Admin-only access.

We can configure different SecurityFilterChain beans for different requirements.

### Responsibility

- Defines the security filters for a request.
- Determines whether the chain matches an incoming request.
- Provides the configured filters to FilterChainProxy.

### Important technical details

- It is an interface.
- Package: `org.springframework.security.web`
- A common implementation is `DefaultSecurityFilterChain`.

### Code

```java
@Bean
public SecurityFilterChain securityFilterChain(
        HttpSecurity http) throws Exception {

    http.authorizeHttpRequests(auth -> auth
        .requestMatchers("/api/public/**").permitAll()
        .anyRequest().authenticated()
    );

    return http.build();
}
```

### Interview answer

"SecurityFilterChain defines which security filters should execute for a particular request. We configure it using HttpSecurity and return it as a Spring bean. FilterChainProxy uses these chains to select the appropriate security configuration for incoming requests."

---

## 15. AuthenticationFilter

### What is AuthenticationFilter?

An authentication filter is a security filter that extracts authentication information from an incoming HTTP request and passes it to AuthenticationManager for verification.

In simple words, the filter receives the login information and forwards it to the authentication infrastructure.

### Why do we need it?

When a user sends credentials, Spring Security needs a component to extract those credentials and initiate authentication.

Different authentication mechanisms use different filters.

### Important authentication filters

**1. UsernamePasswordAuthenticationFilter**

- Used for form-based username/password login.
- Extracts username and password from login form parameters.
- Creates an unauthenticated UsernamePasswordAuthenticationToken.
- Delegates authentication to AuthenticationManager.

**2. BasicAuthenticationFilter**

- Used for HTTP Basic authentication.
- Extracts credentials from the Authorization header.
- Creates an authentication token.
- Delegates authentication to AuthenticationManager.

**3. BearerTokenAuthenticationFilter**

- Used for OAuth2 Resource Server bearer-token authentication.
- Extracts the bearer token from the Authorization header.
- Delegates authentication to the authentication infrastructure.

### Important distinction

AuthenticationFilter is not one universal class that handles every authentication mechanism. It is also the name of a specific Spring Security filter class used in certain authentication setups.

### Interview answer

"Authentication filters are responsible for extracting credentials or authentication information from incoming requests and passing them to AuthenticationManager. For example, UsernamePasswordAuthenticationFilter handles form login, BasicAuthenticationFilter handles HTTP Basic authentication, and BearerTokenAuthenticationFilter handles bearer tokens."

---

## 16. AuthenticationManager

### What is AuthenticationManager?

AuthenticationManager is an interface responsible for coordinating the authentication process.

When a filter receives credentials, it sends an Authentication object to AuthenticationManager.

AuthenticationManager finds an appropriate AuthenticationProvider to authenticate the user.

### Why do we need it?

We don't want every authentication filter to contain its own username/password validation logic.

AuthenticationManager provides a common entry point for different authentication mechanisms.

### Responsibility

- Receives an Authentication object.
- Coordinates authentication.
- Delegates authentication to a suitable provider.
- Returns an authenticated Authentication object if successful.
- Authentication fails with an exception if credentials are invalid.

### Important technical details

- It is an interface.
- Package: `org.springframework.security.authentication`
- Its default implementation is ProviderManager.

### Main method

```java
Authentication authenticate(
    Authentication authentication
);
```

### Interview answer

"AuthenticationManager is the main interface that coordinates authentication. When an authentication filter receives user credentials, it passes an Authentication object to AuthenticationManager. Its implementation, usually ProviderManager, delegates the authentication request to a suitable AuthenticationProvider."

---

## 17. AuthenticationProvider

### What is AuthenticationProvider?

AuthenticationProvider is an interface that defines how a particular authentication mechanism should validate credentials.

In simple words, it contains the actual authentication responsibility.

### Why do we need it?

Different applications may use different authentication mechanisms.

For example:

- Username and password authentication.
- LDAP authentication.
- Custom authentication.
- Multi-factor authentication.

Instead of putting all authentication logic in one class, Spring Security separates it into different providers.

### Responsibility

- Determines whether it supports a particular Authentication type.
- Validates credentials.
- Returns an authenticated Authentication object.
- Rejects invalid credentials.

### Important methods

```java
boolean supports(Class<?> authentication);

Authentication authenticate(
    Authentication authentication
);
```

### Important technical details

- It is an interface.
- Package: `org.springframework.security.authentication`
- DaoAuthenticationProvider is one implementation.

### Interview answer

"AuthenticationProvider is responsible for performing actual authentication. AuthenticationManager delegates the authentication request to a suitable provider. For database-based username/password authentication, Spring Security uses DaoAuthenticationProvider."

---

## 18. UserDetailsService

### What is UserDetailsService?

UserDetailsService is an interface that loads user information based on a username.

In a real banking application, customer details may be stored in a database. We implement UserDetailsService to retrieve those details through a repository.

### Why do we need it?

Spring Security needs user information to authenticate a customer.

Instead of directly accessing the database, DaoAuthenticationProvider uses UserDetailsService to load the user.

### Responsibility

- Receives a username.
- Retrieves the user information.
- Converts the application user into UserDetails.
- Returns the user information to the authentication provider.

### Main method

```java
UserDetails loadUserByUsername(
    String username
);
```

### Example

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

### Important point

UserDetailsService only loads user details. It does not verify the password.

Password verification is handled by the authentication provider using PasswordEncoder.

### Interview answer

"UserDetailsService is an interface used to load user information using a username. In database-based authentication, we implement this interface and retrieve customer information through our repository. It returns a UserDetails object to DaoAuthenticationProvider, which uses that information to validate the credentials."

---

## 19. UserDetails

### What is UserDetails?

UserDetails is an interface that represents the authenticated user's information required by Spring Security.

In simple words, it is the standard format Spring Security uses to understand user information.

### Why do we need it?

Our application may have its own user entity with fields like:

- Customer ID.
- Username.
- Password.
- Role.
- Email.

Spring Security does not need every application-specific field.

It needs a standard representation containing authentication-related information.

UserDetails provides that representation.

### Responsibility

- Stores the username.
- Provides the encoded password.
- Provides the user's authorities.
- Provides account status information.

### Important methods

```java
String getUsername();

String getPassword();

Collection<? extends GrantedAuthority>
    getAuthorities();

boolean isAccountNonExpired();

boolean isAccountNonLocked();

boolean isCredentialsNonExpired();

boolean isEnabled();
```

### Important technical details

- It is an interface.
- Package: `org.springframework.security.core.userdetails`
- Spring provides a common implementation called `User`.

### Interview answer

"UserDetails is an interface that represents user information required by Spring Security. It provides the username, encoded password, authorities and account status information. Our UserDetailsService loads the user from the database and converts it into a UserDetails object."

---

## 20. PasswordEncoder

### What is PasswordEncoder?

PasswordEncoder is an interface used to encode passwords and verify raw passwords against stored encoded passwords.

In simple words, we should never store customer passwords as plain text. We store secure password hashes and verify submitted passwords using PasswordEncoder.

### Why do we need it?

Suppose a customer registers with:

```text
password123
```

We should not store the original password directly in the database.

Instead, we encode it using BCrypt and store the resulting hash.

When the customer logs in, Spring Security verifies the submitted password against the stored hash.

### Responsibility

- Encodes passwords before storing them.
- Verifies submitted passwords.
- Helps protect passwords if the database is exposed.

### Important methods

```java
String encode(CharSequence rawPassword);

boolean matches(
    CharSequence rawPassword,
    String encodedPassword
);
```

### Code

```java
@Bean
public PasswordEncoder passwordEncoder() {

    return new BCryptPasswordEncoder();
}
```

Password verification:

```java
passwordEncoder.matches(
    "password123",
    storedEncodedPassword
);
```

### Important technical details

- PasswordEncoder is an interface.
- BCryptPasswordEncoder is a common implementation.
- BCrypt uses a salt and is designed for password hashing.
- We do not decrypt BCrypt passwords.

### Interview answer

"PasswordEncoder is used to securely encode passwords and verify submitted passwords. During registration, we store the encoded password in the database. During login, DaoAuthenticationProvider uses PasswordEncoder.matches() to compare the submitted password with the stored encoded password. We commonly use BCryptPasswordEncoder."

---

## 21. DaoAuthenticationProvider

### What is DaoAuthenticationProvider?

DaoAuthenticationProvider is an implementation of AuthenticationProvider that performs username/password authentication using UserDetailsService and PasswordEncoder.

In simple words, it is the component that connects Spring Security's authentication process with our user details service and password verification mechanism.

### Why do we need it?

In a database-based banking application, Spring Security needs to retrieve the customer details and verify the submitted password.

DaoAuthenticationProvider combines these responsibilities.

### Responsibility

1. Receives an authentication request.
2. Loads user information through UserDetailsService.
3. Retrieves the stored encoded password.
4. Uses PasswordEncoder to verify the password.
5. Performs additional account-status checks.
6. Returns a successful Authentication object.

### Internal working

```text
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
Database
        |
        v
UserDetails
        |
        v
PasswordEncoder.matches()
        |
        v
Authentication Success
```

### Code

```java
@Bean
public DaoAuthenticationProvider
daoAuthenticationProvider(
        CustomUserDetailsService userDetailsService,
        PasswordEncoder passwordEncoder) {

    DaoAuthenticationProvider provider =
        new DaoAuthenticationProvider(
            userDetailsService
        );

    provider.setPasswordEncoder(passwordEncoder);

    return provider;
}
```

### Important technical details

- It is a class.
- It extends AbstractUserDetailsAuthenticationProvider.
- It implements AuthenticationProvider indirectly through its parent class.

### Interview answer

"DaoAuthenticationProvider is an implementation of AuthenticationProvider used for username/password authentication. It uses UserDetailsService to load user information from the database and PasswordEncoder to verify the submitted password. After successful validation, it returns an authenticated Authentication object."

---

## 22. Authentication Flow – Internal Working

### What is authentication flow?

Authentication flow explains how Spring Security verifies a user's identity internally, starting from the incoming HTTP request until successful authentication.

Let's understand it with a banking example.

A customer wants to check their account balance.

They send:

```text
Username: rajkumar
Password: password123
```

### Complete execution flow

**Step 1 – Client sends the request**

Postman sends an HTTP request with authentication credentials.

**Step 2 – Tomcat Servlet Container**

Tomcat receives the incoming HTTP request and starts Servlet filter processing.

**Step 3 – DelegatingFilterProxy**

It acts as a bridge between the Servlet Container and Spring Security.

It delegates processing to FilterChainProxy.

**Step 4 – FilterChainProxy**

It selects the appropriate SecurityFilterChain based on the incoming request.

**Step 5 – SecurityFilterChain**

The configured security filters start executing.

**Step 6 – Authentication Filter**

For our HTTP Basic example, BasicAuthenticationFilter extracts the username and password from the Authorization header.

It creates an unauthenticated UsernamePasswordAuthenticationToken.

**Step 7 – AuthenticationManager**

The filter passes the Authentication object to AuthenticationManager.

AuthenticationManager coordinates authentication.

**Step 8 – ProviderManager**

ProviderManager is the default implementation of AuthenticationManager.

It selects a suitable AuthenticationProvider.

**Step 9 – DaoAuthenticationProvider**

DaoAuthenticationProvider handles database-based username/password authentication.

It calls UserDetailsService to retrieve the user.

**Step 10 – UserDetailsService**

Our CustomUserDetailsService calls UserRepository.

The repository retrieves the customer record from MySQL.

**Step 11 – UserDetails**

The database user is converted into a UserDetails object containing the username, encoded password and authorities.

**Step 12 – PasswordEncoder**

DaoAuthenticationProvider uses PasswordEncoder.matches() to compare the submitted password with the encoded password from the database.

**Step 13 – Authentication Success**

If the credentials are valid, DaoAuthenticationProvider returns an authenticated Authentication object containing the user's details and authorities.

**Step 14 – SecurityContextHolder**

The authentication filter stores the authenticated Authentication object in the current SecurityContext.

**Step 15 – AuthorizationFilter**

Spring Security checks whether the authenticated user has permission to access the requested API.

**Step 16 – Controller**

If authorization succeeds, the request proceeds to the Controller, Service and Repository layers.

### Complete flow diagram

```text
Client / Postman
      |
      v
Tomcat Servlet Container
      |
      v
DelegatingFilterProxy
      |
      v
FilterChainProxy
      |
      v
SecurityFilterChain
      |
      v
BasicAuthenticationFilter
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
PasswordEncoder.matches()
      |
      v
Authenticated Authentication Object
      |
      v
SecurityContextHolder
      |
      v
AuthorizationFilter
      |
      v
Banking Controller
      |
      v
Response to Client
```

### What happens when authentication fails?

**Wrong password:**

- DaoAuthenticationProvider detects invalid credentials.
- AuthenticationException is thrown.
- BasicAuthenticationFilter handles the authentication failure.
- The client receives HTTP 401 Unauthorized.

**User does not exist:**

- UserDetailsService cannot find the username.
- UsernameNotFoundException is thrown.
- Authentication fails.
- The client receives HTTP 401 Unauthorized.

**User has insufficient permissions:**

- Authentication succeeds.
- AuthorizationFilter checks the authorities.
- The required role is missing.
- The client receives HTTP 403 Forbidden.

### Interview answer

"When a request comes with credentials, it reaches the appropriate authentication filter. For HTTP Basic authentication, BasicAuthenticationFilter extracts the username and password and creates an unauthenticated UsernamePasswordAuthenticationToken.

The filter passes it to AuthenticationManager. ProviderManager selects DaoAuthenticationProvider, which uses UserDetailsService to load user details from the database.

After loading the user, DaoAuthenticationProvider uses PasswordEncoder to verify the submitted password against the stored encoded password.

If authentication succeeds, an authenticated Authentication object is returned and stored in SecurityContextHolder. Finally, AuthorizationFilter checks whether the user has permission to access the requested API."

---

# Important Revision – Component Relationships

| Component                            | Type      | Main responsibility             |
| ------------------------------------ | --------- | ------------------------------- |
| DelegatingFilterProxy                | Class     | Servlet-to-Spring bridge        |
| FilterChainProxy                     | Class     | Selects security chain          |
| SecurityFilterChain                  | Interface | Defines filters                 |
| BasicAuthenticationFilter            | Class     | Extracts Basic credentials      |
| UsernamePasswordAuthenticationFilter | Class     | Processes form login            |
| AuthenticationManager                | Interface | Coordinates authentication      |
| ProviderManager                      | Class     | Selects authentication provider |
| AuthenticationProvider               | Interface | Defines authentication logic    |
| DaoAuthenticationProvider            | Class     | Database-based authentication   |
| UserDetailsService                   | Interface | Loads user information          |
| UserDetails                          | Interface | Represents user details         |
| PasswordEncoder                      | Interface | Encodes and verifies passwords  |

---

# Remember These Five Important Differences

1. **FilterChainProxy vs SecurityFilterChain:** FilterChainProxy selects the appropriate chain; SecurityFilterChain defines the filters for that chain.

2. **AuthenticationManager vs AuthenticationProvider:** AuthenticationManager coordinates authentication; AuthenticationProvider performs authentication.

3. **UserDetailsService vs UserDetails:** UserDetailsService loads user information; UserDetails represents that information.

4. **AuthenticationProvider vs DaoAuthenticationProvider:** AuthenticationProvider is an interface; DaoAuthenticationProvider is an implementation.

5. **Authentication vs Authorization:** Authentication verifies who the user is; authorization checks what the user can access.

---

# Final Interview Preparation Tip

Don't memorize all 12 definitions independently.

Understand this single story:

A customer sends a login request. The request enters the security filter chain. The authentication filter extracts the credentials and sends them to AuthenticationManager. ProviderManager selects DaoAuthenticationProvider. The provider loads user details through UserDetailsService, verifies the password using PasswordEncoder, and returns an authenticated Authentication object. SecurityContextHolder holds the authenticated identity, and authorization rules determine what the customer can access.

If you can explain this flow naturally, you can answer most basic and intermediate Spring Security architecture interview questions.
