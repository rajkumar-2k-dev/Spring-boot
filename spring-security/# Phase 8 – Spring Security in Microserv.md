# Phase 8 – Spring Security in Microservices

## 94. Security in Microservices

### Simple definition

Security in microservices means protecting every service, API, and communication channel so that only authenticated and authorized users or services can access them.

### Real-world story

Imagine a banking application with these services:

- API Gateway
- Customer Service
- Account Service
- Payment Service
- Notification Service

A customer logs in and wants to view account details.

The request travels through the API Gateway and reaches the Account Service.

Now imagine someone directly calls the Account Service without going through the Gateway. If the Account Service has no security of its own, an attacker might access it.

This is why security is needed at multiple levels.

### Important security layers

1. User authentication – Verify who the customer is.
2. Gateway security – Validate incoming requests.
3. Service security – Each service validates the request independently.
4. Service-to-service security – Verify that one service is allowed to call another.
5. Data security – Protect passwords, tokens, and sensitive information.
6. Communication security – Use HTTPS and TLS.

### Interview answer

"In microservices, security cannot depend only on the API Gateway. Each service should validate incoming requests and enforce its own authorization rules. We also need secure service-to-service communication, token validation, and centralized identity management."

---

## 95. API Gateway Authentication

### Simple definition

API Gateway authentication means verifying the identity of a user or client at the entry point before forwarding a request to downstream services.

### Real-world story

A customer wants to view account details.

The request comes with a JWT:

`Authorization: Bearer <JWT_TOKEN>`

The API Gateway receives the request and validates the token.

- If the token is valid, it forwards the request.
- If the token is invalid or expired, it rejects the request.
- If the token is missing, it rejects the request when authentication is required.

### Flow

```text
Customer
   |
   | Request + JWT
   v
API Gateway
   |
   | Validate JWT
   |
   +---- Invalid ---> 401 Unauthorized
   |
   +---- Valid
          |
          v
     Account Service
          |
          v
       Response
```

### Spring Cloud Gateway example

```java
@Configuration
@EnableWebFluxSecurity
public class GatewaySecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http) {

        return http
            .csrf(csrf -> csrf.disable())
            .authorizeExchange(exchange -> exchange
                .pathMatchers("/public/**").permitAll()
                .anyExchange().authenticated()
            )
            .oauth2ResourceServer(oauth2 ->
                oauth2.jwt(Customizer.withDefaults())
            )
            .build();
    }
}
```

The Gateway uses Spring Security's OAuth2 Resource Server support to validate JWTs.

### Important point

The Gateway can authenticate users, but downstream services should not blindly trust every request just because it came through the Gateway.

---

## 96. JWT Validation Across Services

### Simple definition

JWT validation across services means that multiple microservices independently verify the same token before accepting a request.

### Real-world story

A customer logs in and receives a JWT.

The customer views account details and then makes a payment.

Both Account Service and Payment Service need to know whether the token is valid.

Instead of maintaining separate login sessions, both services can validate the JWT using the trusted signing key or public key.

### Flow

```text
             Authentication Server
                      |
                      | Issues JWT
                      v
                   Customer
                      |
                      | JWT
                      v
                 API Gateway
                      |
              Token validation
                      |
             -------------------
             |                 |
             v                 v
       Account Service    Payment Service
             |                 |
        Validate JWT      Validate JWT
             |                 |
          Accept             Accept
```

### Example configuration

In each Spring Boot Resource Server:

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: https://auth.bank.com
```

Spring Security uses the issuer metadata to discover the trusted public keys and validate JWT signatures and claims.

### What does a service validate?

- Signature – Was the token signed by a trusted issuer?
- Expiration – Has the token expired?
- Issuer – Who issued the token?
- Audience – Is this token intended for this service?
- Claims and scopes – Does the token carry the required permissions?

### Important point

A valid JWT does not mean the user can access every API. Each service must still check authorization.

---

## 97. Gateway vs Service-Level Security

### Simple definition

Gateway security protects the entry point of the application. Service-level security protects individual microservices and their business operations.

### Real-world story

Suppose a customer calls:

`GET /accounts/101`

The Gateway verifies the JWT.

But what if the customer changes the account ID to:

`GET /accounts/202`

The token may still be valid. However, account 202 may belong to another customer.

The Account Service must check whether the authenticated customer owns that account.

### Comparison

| Gateway Security              | Service-Level Security              |
| ----------------------------- | ----------------------------------- |
| Entry-point protection        | Individual service protection       |
| Validates incoming tokens     | Validates tokens and permissions    |
| Routing and request filtering | Business-level authorization        |
| Common authentication rules   | Resource ownership and domain rules |
| Can apply rate limiting       | Can enforce business restrictions   |

### Best architecture

```text
Customer
   |
   v
API Gateway
   | Authentication
   | Rate Limiting
   | Routing
   |
   v
Account Service
   | JWT Validation
   | Account Ownership Check
   |
   v
Account Database
```

### Interview answer

"The API Gateway provides centralized entry-point security, but it should not be the only security layer. Each microservice must enforce authorization for its own resources because requests might reach services through internal communication or other paths."

---

## 98. Service-to-Service Authentication

### Simple definition

Service-to-service authentication means verifying the identity of one microservice when it communicates with another microservice.

### Real-world story

A customer makes a payment.

The Payment Service needs to call the Notification Service to send a payment confirmation.

How does Notification Service know that the request genuinely came from the Payment Service?

It needs to authenticate the calling service.

### Common approaches

1. OAuth 2.0 Client Credentials – A service obtains an access token using its own client identity.
2. Mutual TLS (mTLS) – Both services verify each other's certificates.
3. Workload identity – A platform provides a trusted identity to each running service.

### Flow

```text
Payment Service
      |
      | Request access token
      v
Authorization Server
      |
      | Access Token
      v
Payment Service
      |
      | Request + Service Token
      v
Notification Service
      |
      | Validate token and permissions
      v
    Accept
```

### Important point

A service should not use a human customer's username and password to authenticate itself. It should use its own service identity.

---

## 99. OAuth2 Client Credentials

### Simple definition

OAuth 2.0 Client Credentials is a grant type used when one application or service needs to access another service without a human user being involved.

### Real-world story

The Payment Service needs to send a notification after completing a transaction.

There is no customer actively logging in to the Notification Service. Payment Service authenticates using its own client ID and client secret.

The Authorization Server issues an access token.

Payment Service uses that token to call Notification Service.

### Flow

```text
Payment Service
      |
      | client_id + client_secret
      v
Authorization Server
      |
      | Access Token
      v
Payment Service
      |
      | Authorization: Bearer <token>
      v
Notification Service
      |
      | Validate token
      v
     Success
```

### Spring Security configuration

Add the OAuth2 client dependency:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-client</artifactId>
</dependency>
```

Example configuration:

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          notification-client:
            provider: bank-auth
            client-id: payment-service
            client-secret: ${PAYMENT_CLIENT_SECRET}
            authorization-grant-type: client_credentials
            scope:
              - notification.send

        provider:
          bank-auth:
            token-uri: https://auth.bank.com/oauth2/token
```

A `WebClient` can use the configured OAuth2 client to obtain and attach access tokens:

```java
@Bean
WebClient notificationWebClient(
        OAuth2AuthorizedClientManager manager) {

    ServletOAuth2AuthorizedClientExchangeFilterFunction oauth =
        new ServletOAuth2AuthorizedClientExchangeFilterFunction(manager);

    oauth.setDefaultClientRegistrationId("notification-client");

    return WebClient.builder()
        .apply(oauth.oauth2Configuration())
        .build();
}
```

This is a typical servlet-based OAuth2 client setup. The authorized client manager must also be configured with a client-credentials provider.

### Important points

- No human user is involved.
- The service authenticates using its own credentials.
- Access tokens should have limited scopes and short lifetimes.
- Client secrets must never be hardcoded in source code.

### Interview comparison

| Authorization Code                   | Client Credentials                 |
| ------------------------------------ | ---------------------------------- |
| User is involved                     | No human user                      |
| User delegates access                | Service accesses another service   |
| Used for user login/delegated access | Used for machine-to-machine access |

---

## 100. Centralized Authorization

### Simple definition

Centralized authorization means managing common access policies from a central system instead of maintaining separate role and permission definitions in every service.

### Real-world story

A bank has many services:

- Account Service
- Payment Service
- Loan Service
- Customer Service

Suppose a BANK_MANAGER can approve payments and view account information.

If every service maintains its own role definitions, permission changes become difficult to manage.

A central authorization system can manage policies and provide trusted identity or permission information to services.

### Architecture

```text
             Identity / Authorization Server
                         |
                  Roles and Policies
                         |
          -------------------------------
          |              |              |
          v              v              v
     Account Service Payment Service  Loan Service
          |              |              |
       Enforce         Enforce         Enforce
       Policy          Policy          Policy
```

### Common approaches

1. OAuth2 scopes and claims – Permissions represented in access tokens.
2. Central policy engine – Services ask a policy decision system whether access is allowed.
3. Identity provider roles – Roles managed centrally and included in tokens or retrieved from a trusted source.

### Important distinction

Centralized authorization does not mean every request must call one central server.

A service can validate a signed token and enforce locally cached or token-based policies. For complex policies, it can consult a central policy decision point.

### Interview answer

"Centralized authorization helps maintain consistent access policies across microservices. We can manage roles and permissions centrally, while each service remains responsible for enforcing the authorization decision for its own business resources."

---

## 101. Role and Permission Propagation

### Simple definition

Role and permission propagation means carrying trusted user authorization information from one service to another so that downstream services can make access decisions.

### Real-world story

A bank customer logs in.

The identity system gives the customer a token containing:

- Role: CUSTOMER
- Scope: account.read
- User ID: 501

The customer requests account details.

The Account Service receives the token and checks whether the customer has `account.read`.

### Example JWT payload

```json
{
  "sub": "customer501",
  "iss": "https://auth.bank.com",
  "aud": ["account-service"],
  "scope": "account.read",
  "roles": ["CUSTOMER"],
  "exp": 1893456000
}
```

This is an illustrative payload. Actual claim names and formats depend on the identity provider.

### Spring Security example

```java
@RestController
@RequestMapping("/accounts")
public class AccountController {

    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_account.read')")
    public String getAccounts() {
        return "Account details";
    }
}
```

### Important security points

- Do not trust roles sent directly by the frontend.
- Only accept claims from a trusted issuer.
- Use appropriate audience restrictions.
- Avoid putting excessive permissions into JWTs.
- Don't blindly copy all incoming headers into downstream requests.
- A user's role does not automatically prove ownership of a particular account.

### Interview answer

"We can propagate roles and scopes through signed access tokens. Downstream services validate the token and use the claims for authorization. For resource-specific access, the service also checks its own business data, such as account ownership."

---

## 102. Secure Inter-Service Communication

### Simple definition

Secure inter-service communication means protecting requests and responses exchanged between microservices against unauthorized access, interception, and tampering.

### Real-world story

Payment Service calls Notification Service.

If communication happens without proper protection, an attacker inside the network might intercept or impersonate a service.

We need to protect both the communication channel and the identity of the calling service.

### Common security mechanisms

1. HTTPS/TLS – Encrypts data during transmission.
2. Mutual TLS – Both client and server authenticate using certificates.
3. OAuth2 access tokens – Establish service identity and permissions.
4. Network policies – Restrict which services can communicate.
5. Secret management – Protect credentials and certificates.

### Communication flow

```text
Payment Service
      |
      | HTTPS + Service Token
      | Optional mTLS
      v
Notification Service
      |
      | Verify certificate
      | Validate access token
      | Check permission
      v
     Accept
```

### Important distinction

TLS protects the communication channel.

OAuth2 tokens provide identity and authorization information.

They solve different problems and can be used together.

---

## 103. Token Relay

### Simple definition

Token relay means forwarding an existing user's access token from one component to another so the downstream service can identify the user and enforce authorization.

### Real-world story

A customer logs in and receives an access token.

The customer calls the API Gateway.

The Gateway calls Account Service.

Account Service then needs to call Loan Service on behalf of the same customer.

Instead of creating a new user identity, the Gateway or Account Service can relay the user's access token when the token is valid and intended for that downstream service.

### Flow

```text
Customer
   |
   | User Access Token
   v
API Gateway
   |
   | Forward Token
   v
Account Service
   |
   | Forward Token (if appropriate)
   v
Loan Service
```

### Spring Cloud Gateway concept

Spring Cloud Gateway provides a `TokenRelay` filter for forwarding an OAuth2 access token from an authorized client.

Example route configuration:

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: account-service
          uri: http://localhost:8081
          predicates:
            - Path=/accounts/**
          filters:
            - TokenRelay=
```

This requires the Gateway to be configured as an OAuth2 client and the relevant authorized client to be available.

### Important security points

- Token relay is not the same as issuing a new token.
- The downstream service must validate the token.
- The token's audience must be appropriate for the downstream service.
- Do not forward tokens to unrelated or untrusted services.
- Use token exchange or another delegated-token approach when the original token is not intended for the downstream audience.

### Interview answer

"Token relay allows the Gateway or another service to forward the user's existing OAuth2 access token to a downstream service. The downstream service validates the token and performs its own authorization checks."

---

## 104. Public Key vs Private Key

### Simple definition

A private key is kept secret and is used to sign data. A public key can be shared and is used to verify that signature.

### Real-world story

Imagine the bank's Authorization Server issues JWTs.

It signs each token using its private key.

Account Service receives the token and verifies the signature using the matching public key.

Account Service does not need to know the private key.

### Flow

```text
Authorization Server
       |
       | Sign JWT using PRIVATE KEY
       v
      JWT
       |
       v
   Account Service
       |
       | Verify using PUBLIC KEY
       v
   Valid / Invalid
```

### Comparison

| Private Key                             | Public Key                           |
| --------------------------------------- | ------------------------------------ |
| Must remain secret                      | Can be shared                        |
| Signs JWT in asymmetric signing         | Verifies JWT signature               |
| Stored securely                         | Distributed to trusted services      |
| Only authorized signer should access it | Services can use it for verification |

### Important point

A public key does not allow someone to create a valid signature corresponding to the private key.

---

## 105. RSA vs HMAC JWT Signing

### Simple definition

RSA and HMAC are two different approaches to signing JWTs.

- HMAC uses one shared secret for signing and verification.
- RSA uses a private key for signing and a public key for verification.

### Real-world story

Imagine five microservices need to validate JWTs.

With HMAC, all five services need access to the same secret key. If one service is compromised, the attacker may be able to create tokens too.

With RSA, only the Authorization Server needs the private key. The five services need only the public key to verify tokens.

### Comparison

| HMAC                                                 | RSA                                                       |
| ---------------------------------------------------- | --------------------------------------------------------- |
| Symmetric signing                                    | Asymmetric signing                                        |
| Shared secret                                        | Private/public key pair                                   |
| Same secret signs and verifies                       | Private key signs, public key verifies                    |
| Simpler key management for small trusted systems     | Better separation between issuer and many validators      |
| Compromised verifier secret can allow token creation | Public-key compromise alone does not allow token creation |

### JWT algorithm examples

- HS256 – HMAC with SHA-256.
- RS256 – RSA with SHA-256.

### Important security point

Use a strong secret for HMAC and protect it carefully. For RSA, protect the private key and distribute only trusted public keys.

Services should explicitly trust the expected signing algorithms and issuer. They must not accept an algorithm merely because the token requests it.

### Interview answer

"HMAC uses the same secret key for signing and verification, while RSA uses a private key to sign and a public key to verify. In microservices, RSA is often useful because many services can verify tokens without sharing the signing private key."

---

## 106. Key Rotation

### Simple definition

Key rotation means periodically replacing cryptographic keys with new keys to reduce the risk of long-term key exposure.

### Real-world story

A bank has been using RSA key A to sign JWTs.

After some time, the security team decides to replace it with key B.

But thousands of users may still have valid tokens signed with key A.

If the bank immediately deletes key A, those tokens will fail validation.

So the bank needs a safe rotation process.

### Key rotation flow

```text
Before Rotation
----------------
Issuer signs using Key A
Services verify using Public Key A


During Rotation
----------------
Issuer signs using Key B
Services trust Public Key A + Public Key B


After Old Tokens Expire
-----------------------
Issuer signs using Key B
Services verify using Public Key B
Old Public Key A can be retired
```

### JWKS

JWKS means JSON Web Key Set.

It is a standard format for publishing public keys that services can use to verify JWT signatures.

A JWT header can contain a `kid` (Key ID), which helps the validator identify which trusted key should be used.

### Example JWT header

```json
{
  "alg": "RS256",
  "kid": "bank-key-2026-02",
  "typ": "JWT"
}
```

### Production considerations

- Publish the new public key before using it to sign tokens.
- Keep the old public key available while old tokens remain valid.
- Use a unique key ID for each key.
- Monitor key distribution and validation failures.
- Remove retired keys only after the required transition period.
- Have an emergency rotation process if a key is compromised.

### Interview answer

"Key rotation is the process of replacing cryptographic keys safely. In JWT-based microservices, we publish the new public key, start signing with the new private key, and temporarily keep the old public key available until tokens signed with it expire."

---

## 107. Secure Secrets Management

### Simple definition

Secure secrets management means storing and accessing sensitive values such as passwords, API keys, database credentials, and private keys without exposing them in source code or logs.

### Real-world story

Suppose the Payment Service needs to connect to a database.

A developer writes:

```java
String password = "Bank@123";
```

This is dangerous.

If the code is pushed to Git, anyone with repository access may see the password.

Instead, the application should retrieve the secret from a secure external source.

### Common approaches

1. Environment variables – Keep secrets outside source code.
2. HashiCorp Vault – Centralized secrets management.
3. AWS Secrets Manager – Managed secret storage on AWS.
4. Azure Key Vault – Managed keys, certificates, and secrets on Azure.
5. Kubernetes Secrets – Secret objects for Kubernetes workloads; protect them with encryption at rest and strict access controls.

### Spring Boot example

Instead of hardcoding a database password:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/bankdb
    username: bank_user
    password: ${DB_PASSWORD}
```

The application gets `DB_PASSWORD` from its runtime environment or a secure secrets provider.

### Important security practices

- Never commit secrets to Git.
- Never print secrets in application logs.
- Give each service only the secrets it needs.
- Rotate credentials regularly.
- Use separate secrets for development, testing, and production.
- Restrict access using least privilege.
- Prefer short-lived credentials where possible.
- Secure private signing keys with an appropriate key-management system.

### Interview answer

"In production, we should never hardcode passwords, API keys, or private keys. We store them in a secure secrets manager or inject them through a protected runtime configuration. We also follow least privilege, secret rotation, and access auditing."

---

# Phase 8 – Complete Microservices Security Flow

Let's connect all 14 topics with one banking example.

A customer logs in and wants to make a payment.

```text
                 Customer
                    |
                    | Login
                    v
           Authorization Server
                    |
                    | Access Token
                    v
               API Gateway
                    |
             Validate JWT
                    |
                    v
             Payment Service
                    |
          Validate JWT + Permission
                    |
             Process Payment
                    |
                    v
             Notification Service
                    |
           Service Authentication
                    |
             Send Notification
```

### What happens at each stage?

1. Customer authenticates with the Authorization Server.
2. Authorization Server issues a signed access token.
3. Customer sends the token to the API Gateway.
4. Gateway validates the JWT.
5. Payment Service validates the JWT again.
6. Payment Service checks the required role, scope, and business permissions.
7. Payment Service authenticates to Notification Service using a service identity or OAuth2 Client Credentials.
8. Communication is protected using HTTPS/TLS, optionally with mTLS.
9. Services verify signatures using trusted public keys.
10. The Authorization Server rotates signing keys safely.
11. Application secrets are retrieved from a secure secrets manager.

# Important Interview Differences

| Topic                             | Main purpose                                     |
| --------------------------------- | ------------------------------------------------ |
| API Gateway Authentication        | Protect the entry point                          |
| Service-Level Security            | Protect individual microservices                 |
| JWT Validation                    | Verify token authenticity and claims             |
| Service-to-Service Authentication | Verify the calling service                       |
| Client Credentials                | Get a token for machine-to-machine communication |
| Centralized Authorization         | Manage common access policies                    |
| Token Relay                       | Forward an existing user access token            |
| Public/Private Keys               | Sign and verify tokens                           |
| HMAC vs RSA                       | Symmetric vs asymmetric signing                  |
| Key Rotation                      | Replace cryptographic keys safely                |
| Secrets Management                | Protect passwords and keys                       |

# Final Interview Summary

If an interviewer asks, "How do you secure microservices in a banking application?", you can explain:

"In a microservices architecture, I would use an API Gateway as the entry point. The user authenticates with an Authorization Server and receives an access token. The Gateway validates the token and forwards the request to the required microservice.

However, I would not depend only on Gateway security. Each microservice should independently validate the token and check the required roles, scopes, and business permissions.

For service-to-service communication, I would use OAuth2 Client Credentials or mutual TLS, depending on the requirement. For JWT signing, I would prefer an asymmetric approach such as RSA when many services need to validate tokens, because only the Authorization Server needs the private key.

I would also implement key rotation, HTTPS, secure secrets management, and least-privilege access to make the architecture production-ready."

---

**Phase 8 complete – Topics 94 to 107.**
