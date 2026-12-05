# Spring Framework -- Learning Notes

A framework is a ready-made structure that helps developers build
applications easily without writing everything from scratch.

## What is Spring Framework?

Spring is an open-source Java framework used to develop Java
applications.

The main purpose of Spring is to make application development easier.

Before Spring, developers had to manually create objects and manage
their dependencies. When the application became bigger, managing these
objects became difficult.

Spring solves this problem by providing a feature called IoC, which
means Spring takes responsibility for creating and managing objects.

For example, in a banking application, if CustomerService needs
CustomerRepository, Spring can automatically create and provide that
object.

This reduces code dependency and makes the application easier to
maintain and test.

------------------------------------------------------------------------

## IoC

IoC stands for Inversion of Control.

It is a principle in which the responsibility of creating and managing
objects is transferred from the developer to the Spring container.

Normally, in Java, we create objects manually using the `new` keyword.

But in Spring, the IoC container creates and manages objects called
beans and provides the required dependencies.

For example, if CustomerService needs CustomerRepository, Spring manages
the repository object and provides it to CustomerService.

The main purpose of IoC is to reduce tight coupling and make the
application easier to maintain and test.

------------------------------------------------------------------------

## DI

Dependency Injection is a process of providing the required object to a
class from outside instead of creating it inside the class.

### What is tight coupling?

One class is strongly dependent on a particular implementation of
another class.

This makes changing and testing the application difficult.

### Types of Dependency Injection

#### 1. Constructor Injection

**Recommended**

The dependency is provided through the constructor.

``` java
@Service
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(
        CustomerRepository repository) {
        this.repository = repository;
    }
}
```

**Easy explanation:** Spring provides the required object when creating
the CustomerService object.

**When to use:** When a dependency is mandatory.

#### 2. Setter Injection

The dependency is provided through a setter method.

``` java
@Service
public class CustomerService {

    private CustomerRepository repository;

    @Autowired
    public void setRepository(
        CustomerRepository repository) {
        this.repository = repository;
    }
}
```

**Easy explanation:** Spring provides the object through a setter method
after object creation.

**When to use:** When a dependency is optional or needs to be changed
after object creation.

#### 3. Field Injection

The dependency is provided directly to a class variable.

``` java
@Service
public class CustomerService {

    @Autowired
    private CustomerRepository repository;
}
```

**Easy explanation:** Spring directly injects the required object into
the variable.

**When to use:** It is supported, but generally avoided in production
code because testing and managing dependencies become harder.

### Why is Constructor Injection recommended?

"Constructor Injection is recommended in Spring because it ensures that
all mandatory dependencies are provided when the object is created. It
also supports immutability using final variables and makes unit testing
easier."

### What happens if Spring finds two implementations of the same interface?

Spring may throw NoUniqueBeanDefinitionException because it cannot
decide which implementation to inject.

We can resolve this using `@Primary` or `@Qualifier`.

------------------------------------------------------------------------

## Bean

**Simple definition:** A Spring Bean is an object that is created,
configured and managed by the Spring IoC container.

### 4. How do we create a Spring Bean?

This is very important for interviews.

Spring provides annotations to identify classes as Spring-managed
components.

#### A. `@Component`

This annotation tells Spring:

"Please identify this class and manage its object as a Spring Bean."

**Example:**

``` java
@Component
public class Employee {

    public void display() {
        System.out.println("Employee Details");
    }
}
```

Spring detects this class through component scanning and creates its
bean.

**Simple meaning:** `@Component` tells Spring to manage this class as a
bean.

#### B. `@Service`

This annotation is generally used for service-layer classes.

**For example:**

``` java
@Service
public class CustomerService {

    public void registerCustomer() {
        System.out.println("Customer Registered");
    }
}
```

**What is the responsibility of CustomerService?**

It handles business logic.

For example: - Customer registration. - Account creation. - Money
transfer.

**Simple meaning:** `@Service` identifies a class that contains business
logic.

#### C. `@Repository`

This annotation is generally used for database-related classes.

**Example:**

``` java
@Repository
public class CustomerRepository {

    public void saveCustomer() {
        System.out.println("Customer saved in DB");
    }
}
```

Its responsibility is to communicate with the database.

**Simple meaning:** `@Repository` identifies a class responsible for
database operations.

**One additional benefit:** Spring can translate certain persistence
exceptions into its common DataAccessException hierarchy.

#### D. `@Controller`

This annotation is used in Spring MVC applications to handle web
requests and return views.

**Example:**

``` java
@Controller
public class CustomerController {

    @GetMapping("/customer")
    public String getCustomer() {
        return "customer";
    }
}
```

**Simple meaning:** `@Controller` handles web requests and generally
returns a view name.

#### E. `@RestController`

This is commonly used in Spring Boot REST APIs.

**Example:**

``` java
@RestController
public class CustomerController {

    @GetMapping("/customer")
    public String getCustomer() {
        return "Customer Details";
    }
}
```

**Simple meaning:** `@RestController` handles REST API requests and
returns response data directly, usually as JSON or text.

**Important:** `@Service`, `@Repository`, `@Controller` and
`@RestController` are specialized forms of `@Component`. They are all
eligible for component scanning.

### What is `@Bean`? (Very important)

Now you have learned `@Component`.

### What is the difference between `@Component` and `@Bean`?

Let's understand.

Sometimes we want Spring to manage an object, but we cannot add
`@Component` to its class.

For example, consider a third-party library class.

We cannot modify that library's source code to add a Spring annotation.

In that situation, we can create its object inside a configuration class
using `@Bean`.

### Difference between `@Component` and `@Bean`?

"Both `@Component` and `@Bean` are used to register objects as Spring
Beans. `@Component` is applied directly to a class and Spring discovers
it through component scanning. `@Bean` is applied to a method inside a
configuration class, where we explicitly define how the object should be
created."

------------------------------------------------------------------------

## Bean Scope -- Interview Questions

### Q1. What is Bean Scope?

"Bean Scope defines how Spring creates and manages bean instances."

### Q2. What is the default Bean Scope?

"Singleton is the default Bean Scope in Spring."

### Q3. Does Singleton mean only one object in the entire JVM?

"No. It means one instance per Spring IoC container and per bean
definition."

### Q4. What is Prototype Scope?

"It creates a new bean instance every time the bean is requested from
the Spring container."

### Q5. Is Singleton bean thread-safe?

"Not automatically. Multiple threads can access the same Singleton bean,
so we should generally design Singleton service beans to be stateless or
handle shared mutable state safely."

### Q6. Does Spring destroy Prototype beans automatically?

"Spring manages their creation and initialization, but it does not
automatically invoke their destruction callbacks after handing them to
the caller."

------------------------------------------------------------------------

## What is the Spring Bean Lifecycle?

"Spring Bean Lifecycle is the process through which Spring creates,
initializes, manages and destroys a bean. First, Spring creates the
object and injects its dependencies. Then initialization methods are
executed. The bean becomes ready to use. When the application shuts
down, Spring calls the destruction methods. We can use `@PostConstruct`
for initialization and `@PreDestroy` for cleanup."

### FYR: Steps

1.  **Bean Instantiation**

    Spring creates the object.

2.  **Dependency Injection**

    Spring provides the required objects.

3.  **Initialization**

    Spring calls initialization methods.

4.  **Bean Ready**

    The bean is ready to handle requests.

5.  **Destruction**

    Spring calls cleanup methods when the application context shuts
    down.
