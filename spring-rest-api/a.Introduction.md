## Spring REST API

A **Spring REST API** is a web service built using **Spring Boot** that allows different applications to communicate over the internet using HTTP protocols.

Think of it this way:

```text
Mobile App
      |
Web Application
      |
Frontend (React/Angular)
      |
      v
Spring REST API
      |
      v
Database
```

The REST API acts as a **middle layer** between the client (UI) and the database.

---

## What is REST?

REST stands for **Representational State Transfer**.

It is an architectural style used to create web services that are:

- Stateless
- Scalable
- Lightweight
- Easy to maintain

A REST API exposes resources through URLs.

Example:

```text
/users
/products
/orders
/employees
```

Each resource can be manipulated using HTTP methods.

---

## Why Do We Use Spring REST API?

Suppose you have:

- React Frontend
- Android Mobile App
- Database

Instead of allowing each application to access the database directly, we create a REST API.

```text
React App
      |
Android App
      |
      v
Spring REST API
      |
      v
MySQL Database
```

Benefits:

- Security
- Reusability
- Maintainability
- Scalability

---

## REST API Request Lifecycle

When a client sends a request:

```text
Client
   |
   | GET /users/1
   v
Controller
   |
   v
Service
   |
   v
Repository
   |
   v
Database
```

Response returns in reverse order:

```text
Database
   |
Repository
   |
Service
   |
Controller
   |
Client
```

---

## Main Components of Spring REST API

### 1. Controller

Handles incoming HTTP requests.

```java
@RestController
@RequestMapping("/users")
public class UserController {

}
```

Example:

```java
@GetMapping("/{id}")
public User getUser(@PathVariable Long id) {
    return service.getUser(id);
}
```

---

### 2. Service

Contains business logic.

```java
@Service
public class UserService {

    public User getUser(Long id) {
        // Business Logic
    }
}
```

---

### 3. Repository

Interacts with the database.

```java
@Repository
public interface UserRepository
        extends JpaRepository<User, Long> {

}
```

---

### 4. Entity

Represents a database table.

```java
@Entity
public class User {

    @Id
    private Long id;

    private String name;
}
```

---

## HTTP Methods in REST API

### GET

Fetch data

```http
GET /users/1
```

Response:

```json
{
  "id": 1,
  "name": "Raj"
}
```

---

### POST

Create new data

```http
POST /users
```

Request:

```json
{
  "name": "Raj"
}
```

---

### PUT

Update complete record

```http
PUT /users/1
```

---

### PATCH

Update partial record

```http
PATCH /users/1
```

---

### DELETE

Delete record

```http
DELETE /users/1
```

---

## What Happens Internally?

Example:

```http
GET /users/1
```

Spring Boot:

1. Receives request.
2. DispatcherServlet intercepts request.
3. Finds matching Controller.
4. Executes Service.
5. Calls Repository.
6. Fetches data from Database.
7. Converts Java Object to JSON.
8. Sends response.

```text
Request
   |
DispatcherServlet
   |
Controller
   |
Service
   |
Repository
   |
Database
```

---

## Why `@RestController`?

```java
@RestController
public class UserController {
}
```

Equivalent to:

```java
@Controller
@ResponseBody
```

It tells Spring:

> "Return JSON response instead of rendering HTML pages."

---

## JSON Conversion

Java Object:

```java
User user =
new User(1L, "Raj");
```

Spring automatically converts it into:

```json
{
  "id": 1,
  "name": "Raj"
}
```

using the Jackson library.

---

## Stateless Nature of REST

REST APIs are stateless.

Every request contains all required information.

Good:

```http
GET /users/1
Authorization: Bearer token
```

Bad:

```text
Server remembers previous request state.
```

Because stateless APIs:

- Scale better
- Perform better
- Are easier to deploy

---

## Real Project Example

Employee Management System

```text
GET     /employees
GET     /employees/{id}
POST    /employees
PUT     /employees/{id}
DELETE  /employees/{id}
```
