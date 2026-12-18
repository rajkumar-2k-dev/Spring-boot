# Phase 7 – OAuth 2.0 and OpenID Connect

## 79. What is OAuth 2.0?

**Definition:**

OAuth 2.0 is an authorization framework that allows an application to access protected resources on behalf of a user without directly sharing the user's password with that application.

**Interview Explanation:**

Suppose a customer wants to use a third-party financial application to view certain information from their banking account.

Instead of sharing their banking username and password with that application, OAuth 2.0 allows the customer to authorize limited access.

The authorization server issues an access token, and the third-party application uses that token to access permitted resources.

**Purpose:**

- Provide delegated authorization.
- Allow applications to access protected APIs.
- Avoid sharing user passwords with third-party applications.
- Support secure communication between applications.

**Limitation:**

OAuth 2.0 is primarily an authorization framework. It does not, by itself, define how to authenticate a user.

---

## 80. Why is OAuth 2.0 Required?

**Definition:**

OAuth 2.0 is required when an application needs controlled access to another application's protected resources without sharing user credentials.

**Interview Explanation:**

Imagine a customer wants to use a budgeting application that can read their banking transaction information.

Without OAuth 2.0, the application might ask the customer for their banking username and password.

This is risky because the third-party application would receive sensitive login credentials.

With OAuth 2.0, the customer is redirected to the bank's authorization server, logs in there and approves the requested access.

The budgeting application receives an access token with limited permissions.

**Purpose:**

- Avoid password sharing.
- Provide controlled API access.
- Support delegated authorization.
- Allow applications to integrate securely.

**Limitation:**

OAuth 2.0 requires proper token management, scope validation, redirect URI validation and secure client configuration.

---

## 81. What are the OAuth 2.0 Roles?

**Definition:**

OAuth 2.0 defines four main roles that participate in the authorization process.

**Interview Explanation:**

Let's understand them using a banking application.

Suppose a customer wants to allow a financial management application to access their account information.

There are four participants:

1. Resource Owner – The customer who owns the banking data.
2. Client – The financial management application requesting access.
3. Authorization Server – The bank's authorization server that authenticates the customer and issues tokens.
4. Resource Server – The bank's API that stores or provides the protected account information.

**Purpose:**

These roles separate the responsibility of owning data, requesting access, issuing tokens and providing protected resources.

**Limitation:**

Incorrect configuration or communication between these components can expose protected resources.

---

## 82. What is a Resource Owner?

**Definition:**

A Resource Owner is the entity that owns the protected resources and can authorize an application to access them.

**Interview Explanation:**

In a banking application, the customer owns their account information and transaction history.

When a budgeting application requests access to transaction information, the customer is the resource owner.

The customer can approve or deny the requested permissions.

**Purpose:**

- Control access to personal resources.
- Grant authorization to client applications.
- Decide which permissions are allowed.

**Limitation:**

The resource owner should understand the permissions being granted. Granting excessive permissions can expose sensitive information.

---

## 83. What is a Client in OAuth 2.0?

**Definition:**

A Client is an application that requests access to protected resources on behalf of the resource owner or using its own identity.

**Interview Explanation:**

Suppose we develop a financial management application.

This application wants to access banking APIs to display transaction details.

In OAuth 2.0, our financial management application acts as the client.

It requests authorization and obtains an access token before accessing protected APIs.

**Types of clients:**

- Confidential Client – Can securely protect client credentials, such as a backend application.
- Public Client – Cannot securely protect client credentials, such as a browser-based SPA or mobile application.

**Purpose:**

- Request authorization.
- Obtain access tokens.
- Access permitted APIs.

**Limitation:**

A public client cannot safely store a client secret. It should use suitable flows such as Authorization Code with PKCE.

---

## 84. What is an Authorization Server?

**Definition:**

An Authorization Server is a server responsible for authenticating the resource owner, obtaining authorization where required and issuing access tokens to clients.

**Interview Explanation:**

In our banking example, the bank operates an authorization server.

When the budgeting application requests access to the customer's transactions, the authorization server handles the authorization process.

After successful authentication and approval, it issues an access token with the permitted scopes.

**Purpose:**

- Authenticate users when required by the flow.
- Obtain user consent where required.
- Issue access tokens.
- Manage token-related authorization.

**Limitation:**

The authorization server must securely manage client registrations, signing keys, token expiration, scopes and authorization policies.

---

## 85. What is a Resource Server?

**Definition:**

A Resource Server is an application or API that hosts protected resources and accepts valid access tokens to authorize requests.

**Interview Explanation:**

In a banking application, the account management API is a resource server.

When the budgeting application sends an access token to retrieve transaction information, the resource server validates the token and checks the required scope.

If the token is valid and has sufficient permission, it returns the requested information.

**Purpose:**

- Protect APIs.
- Validate access tokens.
- Enforce scopes and permissions.
- Provide protected resources.

**Sample request:**

```http
GET /api/accounts
Authorization: Bearer <access_token>
```

**Limitation:**

The resource server must validate the token correctly, including its signature, issuer, audience and expiry where applicable. Possessing a valid token does not automatically grant access to every resource.

---

## 86. What is Authorization Code Flow?

**Definition:**

Authorization Code Flow is an OAuth 2.0 flow where the client obtains an authorization code after the resource owner authorizes access, and exchanges that code for an access token.

**Interview Explanation:**

Suppose a customer wants to log in to a financial application using an external identity provider.

First, the application redirects the customer to the authorization server.

The customer authenticates and grants the requested permissions.

The authorization server redirects the browser back to the application with an authorization code.

The application exchanges that code for an access token through the token endpoint.

The application can then use the access token to access protected APIs.

**Execution flow:**

```text
Client Application
       |
       | Authorization Request
       v
Authorization Server
       |
       v
Customer Login & Consent
       |
       v
Authorization Code
       |
       v
Client Redirect URI
       |
       v
Exchange Code for Token
       |
       v
Access Token
       |
       v
Protected API
```

**Purpose:**

- Securely authorize applications.
- Avoid directly exposing access tokens in browser redirects.
- Support user-delegated API access.

**Important:**

Modern applications should use Authorization Code Flow with PKCE, especially public clients such as SPAs and mobile applications.

**Limitation:**

The client must securely handle authorization codes, redirect URIs, state validation and PKCE verification.

---

## 87. What is Client Credentials Flow?

**Definition:**

Client Credentials Flow is an OAuth 2.0 flow where an application authenticates using its own client credentials to obtain an access token.

**Interview Explanation:**

In a microservices banking architecture, suppose the Payment Service needs to communicate with the Notification Service.

There may not be a human user involved in this communication.

The Payment Service authenticates itself using its client ID and client secret or another supported client authentication mechanism.

The authorization server issues an access token, and the Payment Service sends that token when calling the Notification Service.

**Execution flow:**

```text
Payment Service
       |
       | Client ID + Authentication
       v
Authorization Server
       |
       v
Access Token
       |
       v
Notification Service
       |
       v
Validate Token & Scope
       |
       v
Process Request
```

**Purpose:**

- Authenticate applications.
- Secure service-to-service communication.
- Avoid using human user credentials for machine-to-machine access.

**Limitation:**

Client Credentials Flow does not represent a logged-in user. Client secrets must be protected, and tokens should have limited scopes and appropriate expiration.

---

## 88. What is OpenID Connect (OIDC)?

**Definition:**

OpenID Connect is an identity layer built on top of OAuth 2.0 that provides user authentication and identity information.

**Interview Explanation:**

OAuth 2.0 mainly focuses on authorization, meaning what an application is allowed to access.

But sometimes we also need to know who the user is.

For example, when a customer clicks Login with Google, the application needs to identify the Google account that authenticated the user.

OpenID Connect solves this by introducing an ID Token containing information about the authenticated user.

**Purpose:**

- Authenticate users.
- Provide standardized identity information.
- Support Single Sign-On.
- Enable integrations with identity providers such as Google.

**Important Difference:**

OAuth 2.0 answers: What can this application access?

OpenID Connect answers: Who is the authenticated user?

**Limitation:**

OIDC does not replace application authorization. Our application must still decide which resources and operations the authenticated user can access.

---

## 89. What is the Difference Between ID Token and Access Token?

**Definition:**

An ID Token contains information about the authenticated user, whereas an Access Token is used to access protected resources.

**Interview Explanation:**

Suppose a customer logs into our application using Google.

Google provides two important tokens.

The ID Token tells our application who successfully authenticated.

The Access Token allows the application to access permitted APIs on behalf of the user.

**Differences:**

| ID Token                     | Access Token                              |
| ---------------------------- | ----------------------------------------- |
| Used for authentication      | Used for authorization                    |
| Identifies the user          | Grants access to resources                |
| Intended for the OIDC client | Intended for the resource server          |
| Contains identity claims     | Contains or represents access permissions |
| Validated by the OIDC client | Validated by the resource server          |

**Example:**

ID Token payload:

```json
{
  "sub": "123456789",
  "email": "user@example.com",
  "iss": "https://accounts.google.com",
  "aud": "your-client-id"
}
```

Access Token:

```text
eyJhbGciOi...
```

**Purpose:**

Separate user authentication from API authorization.

**Limitation:**

Never use an ID Token as a replacement for an API access token. The audience and intended purpose of each token are different.

---

## 90. What is the Difference Between JWT and OAuth 2.0?

**Definition:**

JWT is a token format, whereas OAuth 2.0 is an authorization framework.

**Interview Explanation:**

JWT defines how information is structured and digitally signed inside a token.

OAuth 2.0 defines how an application obtains authorization and accesses protected resources.

For example, in a banking application, OAuth 2.0 defines the process through which a client obtains an access token.

That access token may be formatted as a JWT or may be an opaque token.

So, JWT and OAuth 2.0 are not alternatives. They solve different problems and can work together.

**Differences:**

| JWT                         | OAuth 2.0                      |
| --------------------------- | ------------------------------ |
| Token format                | Authorization framework        |
| Defines token structure     | Defines authorization flows    |
| Contains claims             | Defines access-token issuance  |
| Can be signed               | Can issue JWT or opaque tokens |
| Does not define OAuth flows | Defines authorization flows    |

**Purpose:**

JWT represents token information, while OAuth 2.0 manages delegated authorization.

**Limitation:**

Using JWT does not automatically provide OAuth 2.0 functionality. Similarly, OAuth 2.0 does not require every access token to be a JWT.

---

## 91. What is Spring Security OAuth2 Client?

**Definition:**

Spring Security OAuth2 Client provides support for applications that act as OAuth 2.0 clients and interact with external authorization servers.

**Interview Explanation:**

Suppose our Spring Boot application provides Login with Google functionality.

Instead of implementing the complete OAuth authorization flow manually, we can use Spring Security OAuth2 Client.

Spring Security handles the authorization redirect, authorization code processing and token exchange.

After successful authentication through OIDC, our application can identify the user.

**Maven dependency:**

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-client</artifactId>
</dependency>
```

**Sample configuration:**

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: ${GOOGLE_CLIENT_ID}
            client-secret: ${GOOGLE_CLIENT_SECRET}
            scope:
              - openid
              - profile
              - email
```

**Security configuration:**

```java
@Bean
public SecurityFilterChain securityFilterChain(
        HttpSecurity http) throws Exception {

    http
        .authorizeHttpRequests(auth -> auth
            .anyRequest().authenticated()
        )
        .oauth2Login(Customizer.withDefaults());

    return http.build();
}
```

**Purpose:**

- Integrate external login providers.
- Handle OAuth 2.0 authorization flows.
- Support OIDC login.
- Reduce manual OAuth implementation.

**Limitation:**

OAuth2 Client does not automatically secure every custom API. We still need to configure application authorization and protect tokens and client credentials.

---

## 92. What is Spring Security OAuth2 Resource Server?

**Definition:**

Spring Security OAuth2 Resource Server provides functionality to protect APIs using OAuth 2.0 access tokens.

**Interview Explanation:**

Suppose our banking application exposes an Account API.

An external application obtains an access token from an authorization server and sends it to our Account API.

Our Spring Boot application acts as the resource server.

Spring Security validates the access token and checks the required authorities or scopes before allowing access.

**Maven dependency:**

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>
```

**Configuration:**

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: https://issuer.example.com
```

**Security configuration:**

```java
@Bean
public SecurityFilterChain securityFilterChain(
        HttpSecurity http) throws Exception {

    http
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/accounts/**")
            .hasAuthority("SCOPE_account.read")
            .anyRequest().authenticated()
        )
        .oauth2ResourceServer(oauth2 ->
            oauth2.jwt(Customizer.withDefaults())
        );

    return http.build();
}
```

**Purpose:**

- Protect REST APIs.
- Validate OAuth 2.0 access tokens.
- Verify JWT signatures and relevant claims.
- Enforce scope-based authorization.

**Limitation:**

The resource server needs correct issuer, audience and authority mapping configuration. A valid token from an unrelated issuer or for another audience should not be accepted.

---

## 93. How do you Integrate Google Login in Spring Boot?

**Definition:**

Google Login integration means allowing users to authenticate into our application using their Google account through OAuth 2.0 and OpenID Connect.

**Interview Explanation:**

Suppose we are developing a Spring Boot application and want to provide a Login with Google option.

First, we register our application in Google Cloud Console and obtain a client ID and client secret.

Then we add the Spring Security OAuth2 Client dependency and configure Google's client details.

When the user clicks Login with Google, Spring Security redirects the user to Google's authorization server.

The user authenticates with Google and grants the requested access.

Google redirects the browser back to our application with an authorization code.

Spring Security exchanges that code for tokens and processes the OIDC authentication response.

Finally, our application identifies the authenticated Google user.

**Step 1: Maven dependency**

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-client</artifactId>
</dependency>
```

**Step 2: Application configuration**

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: ${GOOGLE_CLIENT_ID}
            client-secret: ${GOOGLE_CLIENT_SECRET}
            scope:
              - openid
              - profile
              - email
```

**Step 3: Security configuration**

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/public/**").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2Login(Customizer.withDefaults());

        return http.build();
    }
}
```

**Step 4: Login URL**

```text
/oauth2/authorization/google
```

Opening this URL starts the Google login flow.

**Purpose:**

- Provide external authentication.
- Avoid managing Google users' passwords.
- Support Single Sign-On.
- Simplify user login experience.

**Limitation:**

We must configure valid redirect URIs, securely store client credentials and verify the OIDC identity. Google authentication alone does not automatically assign our application's ADMIN or CUSTOMER roles.

---

# Complete OAuth 2.0 and OIDC Flow

Consider a customer logging into a financial management application using Google.

1. Customer clicks Login with Google.
2. Spring Security OAuth2 Client redirects the browser to Google.
3. Google authenticates the customer.
4. Google obtains authorization for the requested scopes.
5. Google redirects back with an authorization code.
6. Spring Security exchanges the authorization code for tokens.
7. Google provides an ID Token and, where requested, an Access Token.
8. Spring Security validates the OIDC authentication response and establishes the authenticated user.
9. Our application identifies the user and applies its own authorization rules.
10. The application grants access to the permitted resources.

# Important Interview Differences

| Concept                 | Main responsibility               |
| ----------------------- | --------------------------------- |
| OAuth 2.0               | Delegated authorization           |
| OIDC                    | Authentication and identity layer |
| Resource Owner          | Owns protected data               |
| Client                  | Requests access                   |
| Authorization Server    | Issues tokens                     |
| Resource Server         | Protects APIs                     |
| Authorization Code Flow | User-delegated authorization      |
| Client Credentials Flow | Machine-to-machine authorization  |
| ID Token                | Identifies authenticated user     |
| Access Token            | Provides access to resources      |
| OAuth2 Client           | Initiates OAuth/OIDC client flows |
| OAuth2 Resource Server  | Validates access tokens for APIs  |

# Important Interview Closing Explanation

"OAuth 2.0 is an authorization framework used to provide secure delegated access to protected resources. It defines different roles and authorization flows, such as Authorization Code Flow and Client Credentials Flow. OpenID Connect is built on top of OAuth 2.0 and adds authentication using an ID Token. In Spring Boot, we can use OAuth2 Client for Google login and OAuth2 Resource Server to secure our REST APIs using access tokens."

---

# What I Should Know as a 4-Year Java Developer

Focus especially on these concepts:

1. OAuth 2.0 vs JWT.
2. OAuth 2.0 vs OpenID Connect.
3. Four OAuth roles.
4. Authorization Code Flow with PKCE.
5. Client Credentials Flow.
6. ID Token vs Access Token.
7. OAuth2 Client vs Resource Server.
8. Google Login integration.
