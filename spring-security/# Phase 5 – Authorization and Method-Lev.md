# Phase 5 – Authorization and Method-Level Security

## 53. What is Role-Based Access Control (RBAC)?

**Definition:**

Role-Based Access Control (RBAC) is an authorization mechanism where access to application resources is provided based on the user's assigned role.

**Interview Explanation:**

In a banking application, different users have different responsibilities.

For example:

- CUSTOMER can view their own account details.
- BANK_MANAGER can approve certain banking operations.
- ADMIN can manage application users.

Instead of giving permissions individually to every user, we assign roles and associate permissions with those roles.

When a user requests an API, Spring Security checks whether the user's role is allowed to access that resource.

**Purpose:**

- Manage access based on responsibilities.
- Avoid assigning permissions individually to every user.
- Centralize authorization management.

**Sample code:**

```java
.requestMatchers("/api/admin/**")
.hasRole("ADMIN")

.requestMatchers("/api/customer/**")
.hasRole("CUSTOMER")
```

**Limitation:**

RBAC can become difficult to manage when applications require highly specific permissions or complex access rules.

---

## 54. What is Authority-Based Access Control?

**Definition:**

Authority-based access control is an authorization mechanism where access is granted based on specific permissions or authorities assigned to a user.

**Interview Explanation:**

In a banking application, simply having a BANK_MANAGER role may not mean the manager can perform every operation.

For example, a manager may have these authorities:

- ACCOUNT_VIEW
- ACCOUNT_APPROVE
- TRANSACTION_VIEW
- TRANSACTION_APPROVE

When the user requests an API, Spring Security checks whether the user has the required authority.

The difference is that roles represent a user's responsibility, whereas authorities represent specific access permissions.

**Purpose:**

- Provide fine-grained access control.
- Assign specific permissions.
- Support complex authorization requirements.

**Sample code:**

```java
.requestMatchers("/api/accounts/**")
.hasAuthority("ACCOUNT_VIEW")

.requestMatchers("/api/transactions/approve")
.hasAuthority("TRANSACTION_APPROVE")
```

**Limitation:**

Managing a large number of authorities can become complicated without a proper role-permission mapping strategy.

---

## 55. What is hasRole()?

**Definition:**

`hasRole()` is a Spring Security authorization method used to check whether the authenticated user has a particular role.

**Interview Explanation:**

Suppose we have an ADMIN API that only administrators can access.

Whenever a request comes to that API, Spring Security checks whether the authenticated user has the ADMIN role.

If the user has the required role, access is allowed. Otherwise, access is denied.

**Sample code:**

```java
.requestMatchers("/api/admin/**")
.hasRole("ADMIN")
```

**Important:**

Spring Security automatically adds the `ROLE_` prefix when using `hasRole()`.

Internally, it checks for:

```text
ROLE_ADMIN
```

**Limitation:**

`hasRole()` is suitable for role-based checks, not for checking arbitrary fine-grained permissions.

---

## 56. What is hasAuthority()?

**Definition:**

`hasAuthority()` is a Spring Security authorization method used to check whether the authenticated user has a specific authority or permission.

**Interview Explanation:**

In a banking application, a manager may have permission to view transactions but may not have permission to approve them.

So, instead of checking the user's role, we check the exact authority required for that operation.

**Sample code:**

```java
.requestMatchers("/api/transactions/**")
.hasAuthority("TRANSACTION_VIEW")
```

**Important Difference:**

`hasAuthority()` checks the exact authority string.

`hasRole("ADMIN")` normally checks for `ROLE_ADMIN`.

**Limitation:**

We must assign the correct authorities to users. Otherwise, legitimate users may be denied access.

---

## 57. What is @PreAuthorize?

**Definition:**

`@PreAuthorize` is a Spring Security annotation used to check authorization before executing a method.

**Interview Explanation:**

Suppose we have a banking service method that approves a transaction.

We don't want every authenticated user to approve transactions.

Only users with the required authority should execute this method.

So, we use `@PreAuthorize` to check the user's permission before the method executes.

**Sample code:**

```java
@PreAuthorize("hasAuthority('TRANSACTION_APPROVE')")
public void approveTransaction(Long transactionId) {

    // Transaction approval logic
}
```

We can also check roles:

```java
@PreAuthorize("hasRole('ADMIN')")
public void deleteUser(Long userId) {

    // Delete user logic
}
```

**Purpose:**

- Protect service methods.
- Perform authorization before execution.
- Support complex security expressions.

**Limitation:**

Method security must be enabled. Also, Spring's proxy-based method security can be bypassed by self-invocation within the same bean.

---

## 58. What is @PostAuthorize?

**Definition:**

`@PostAuthorize` is a Spring Security annotation that checks authorization after a method has executed but before its result is returned to the caller.

**Interview Explanation:**

Suppose a customer requests account details using an account ID.

The service fetches the account details, but we need to ensure that the returned account actually belongs to the logged-in customer.

We can use `@PostAuthorize` to check the returned object's ownership.

If the condition fails, Spring Security denies access to the result.

**Sample code:**

```java
@PostAuthorize(
    "returnObject.customerUsername == authentication.name"
)
public Account getAccount(Long accountId) {

    return accountRepository.findById(accountId)
            .orElseThrow();
}
```

Here, `returnObject` represents the method's returned object.

**Purpose:**

- Validate access based on returned data.
- Check resource ownership.
- Apply authorization after method execution.

**Limitation:**

The method executes before authorization is checked. Therefore, avoid using `@PostAuthorize` as the only protection for methods that perform sensitive operations or cause irreversible changes.

---

## 59. What is @Secured?

**Definition:**

`@Secured` is a Spring Security annotation used to restrict method execution based on the user's granted roles or authorities.

**Interview Explanation:**

Suppose an administrative method should only be executed by users having the ADMIN role.

We can use `@Secured` to specify the required role.

Spring Security checks the user's authorities before allowing the method to execute.

**Sample code:**

```java
@Secured("ROLE_ADMIN")
public void deleteCustomer(Long customerId) {

    // Delete customer logic
}
```

**Purpose:**

- Protect methods using role-based access restrictions.
- Apply authorization directly to methods.

**Limitation:**

`@Secured` supports simpler authorization checks and does not provide the rich expression capabilities of `@PreAuthorize`.

---

## 60. What is @RolesAllowed?

**Definition:**

`@RolesAllowed` is a standard Java security annotation used to specify which roles are allowed to execute a particular method.

**Interview Explanation:**

Suppose only ADMIN and BANK_MANAGER users can access a customer approval method.

Instead of writing complex authorization logic, we can specify the allowed roles using `@RolesAllowed`.

**Sample code:**

```java
@RolesAllowed({
    "ADMIN",
    "BANK_MANAGER"
})
public void approveCustomer(Long customerId) {

    // Customer approval logic
}
```

**Purpose:**

- Restrict methods based on allowed roles.
- Use a standard Java security annotation.
- Support simple role-based authorization.

**Limitation:**

It supports role-based checks rather than complex permission expressions. Its interpretation also depends on the configured role prefix.

---

## 61. What is Method-Level Security?

**Definition:**

Method-level security means applying authentication and authorization checks directly to individual Java methods instead of restricting access only at the URL or API level.

**Interview Explanation:**

In a banking application, we may have different operations such as:

- View account details.
- Approve transactions.
- Delete customers.
- Transfer funds.

All these operations may exist inside the same service layer.

URL-level security alone may not be sufficient to control access to every business operation.

So, we apply security annotations directly to service methods.

For example:

```java
@Service
public class TransactionService {

    @PreAuthorize(
        "hasAuthority('TRANSACTION_VIEW')"
    )
    public List<Transaction> getTransactions() {

        return transactionRepository.findAll();
    }

    @PreAuthorize(
        "hasAuthority('TRANSACTION_APPROVE')"
    )
    public void approveTransaction(Long id) {

        // Approval logic
    }
}
```

**Purpose:**

- Protect business operations.
- Apply fine-grained authorization.
- Keep security rules close to business methods.

**Limitation:**

Method-level security relies on Spring's method interception mechanism. Self-invocation and calls that bypass the Spring proxy can bypass these checks.

---

## 62. What is @EnableMethodSecurity?

**Definition:**

`@EnableMethodSecurity` is a Spring Security annotation used to enable method-level security in a Spring application.

**Interview Explanation:**

By default, defining annotations such as `@PreAuthorize` in our service methods is not enough.

We need to enable method security in our configuration class.

Once enabled, Spring Security can intercept method calls and evaluate the authorization expressions.

**Sample code:**

```java
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

}
```

After enabling it, we can use annotations like:

- @PreAuthorize
- @PostAuthorize
- @Secured (enable with `securedEnabled = true`)
- @RolesAllowed (enable with `jsr250Enabled = true`)

Example:

```java
@Configuration
@EnableMethodSecurity(
    securedEnabled = true,
    jsr250Enabled = true
)
public class SecurityConfig {

}
```

**Purpose:**
To activate method-level authorization checks.

**Limitation:**

Without enabling the relevant support, annotations may not enforce the expected authorization checks.

---

## 63. What is Custom Authorization Logic?

**Definition:**

Custom authorization logic means implementing our own business-specific access validation instead of relying only on predefined roles and authorities.

**Interview Explanation:**

In a banking application, suppose a customer wants to view an account.

Checking whether the user has the ACCOUNT_VIEW authority is not enough.

We must also verify whether the requested account belongs to that particular customer.

For example, Customer A should not be able to access Customer B's account simply by changing the account ID.

For this, we can create a custom authorization service and use it inside `@PreAuthorize`.

**Sample code:**

```java
@Component("accountSecurity")
public class AccountSecurity {

    public boolean canAccessAccount(Long accountId) {

        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return accountRepository
                .existsByIdAndCustomerUsername(
                    accountId, username
                );
    }
}
```

Use it in the service:

```java
@PreAuthorize(
    "@accountSecurity.canAccessAccount(#accountId)"
)
public Account getAccount(Long accountId) {

    return accountRepository.findById(accountId)
            .orElseThrow();
}
```

**Purpose:**

- Implement business-specific authorization.
- Validate resource ownership.
- Support dynamic authorization rules.

**Limitation:**

Custom authorization logic can become complex. Keep it reusable, testable and efficient. Avoid unnecessary database queries.

---

## 64. What is Permission-Based Authorization?

**Definition:**

Permission-based authorization is an approach where access is granted based on specific actions a user is allowed to perform on application resources.

**Interview Explanation:**

In a banking application, we may have different permissions such as:

- ACCOUNT_VIEW
- ACCOUNT_CREATE
- ACCOUNT_UPDATE
- ACCOUNT_DELETE
- TRANSACTION_APPROVE

A user may have permission to view an account but may not have permission to update or delete it.

We can assign permissions to roles and assign those roles to users.

For example:

ADMIN:

- ACCOUNT_VIEW
- ACCOUNT_CREATE
- ACCOUNT_UPDATE
- ACCOUNT_DELETE

CUSTOMER:

- ACCOUNT_VIEW

BANK_MANAGER:

- ACCOUNT_VIEW
- TRANSACTION_APPROVE

When a user requests an operation, Spring Security checks whether the user has the required permission.

**Sample code:**

```java
@PreAuthorize(
    "hasAuthority('ACCOUNT_UPDATE')"
)
public void updateAccount(Long accountId) {

    // Update account logic
}
```

**Purpose:**

- Provide fine-grained access control.
- Separate roles from actual permissions.
- Support flexible permission management.

**Limitation:**

Permission management becomes complex when an application has many users, roles, resources and operations. A centralized role-permission mapping is helpful.

---

# Complete Authorization Flow

Consider a banking customer requesting an account update.

1. Customer logs in and receives a JWT.
2. Customer sends a request to update an account.
3. JWT authentication filter validates the token.
4. Spring Security identifies the authenticated user.
5. The request reaches the service method.
6. `@PreAuthorize` checks whether the user has ACCOUNT_UPDATE authority.
7. Custom authorization logic checks whether the account belongs to that customer, if required.
8. If all required checks pass, the business logic executes.
9. Otherwise, Spring Security denies access.

# Important Interview Differences

| Concept               | Main purpose                              |
| --------------------- | ----------------------------------------- |
| RBAC                  | Access based on roles                     |
| Authority             | Access based on granted authorities       |
| hasRole()             | Checks a role with ROLE\_ prefix          |
| hasAuthority()        | Checks an exact authority                 |
| @PreAuthorize         | Checks before method execution            |
| @PostAuthorize        | Checks after method execution             |
| @Secured              | Method security using authorities/roles   |
| @RolesAllowed         | Standard Java role-based annotation       |
| Method-Level Security | Protects individual methods               |
| @EnableMethodSecurity | Enables method security                   |
| Custom Authorization  | Implements business-specific access rules |
| Permission-Based      | Controls specific actions on resources    |

# Important: Authentication vs Authorization

**Authentication:** Who are you?

Example: Spring Security validates the customer's JWT and identifies the customer.

**Authorization:** What are you allowed to do?

Example: Spring Security checks whether that customer has permission to view an account or approve a transaction.

**My interview explanation:**

"In Spring Security, authentication identifies the user, whereas authorization determines what resources or operations that user can access. We can implement authorization using roles, authorities and method-level security annotations like @PreAuthorize. For complex business requirements, we can also implement custom authorization logic to check resource ownership and specific permissions."
