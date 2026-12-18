# **Spring Data JPA – Interview Questions & Answers**

**Target: 3–5 Years Java Developer | Banking / Fintech Projects**

Each question includes:

- Definition – interview-ready English.
- Banking example – practical understanding.
- Code – implementation.
- Production scenario – problem and solution.

## **1. What is ORM?**

**Definition:**

ORM stands for Object Relational Mapping. It is a technique used to map Java objects to relational database tables. It reduces manual JDBC code by handling object-to-table mapping.

**Banking example:**

A Java `Account` class maps to the `account` database table. Each Account object represents one account record.

**Code:**

```
@Entity
@Table(name = "account")
public class Account {

    @Id
    private Long id;

    private BigDecimal balance;
}
```

**Production scenario:**

Question: Developers are writing repetitive JDBC code to convert database records into Java objects. How would you simplify it?

Answer: I would use an ORM framework like Hibernate to handle object-relational mapping and reduce repetitive database conversion code.

## **2. What is JPA?**

**Definition:**

JPA stands for Java Persistence API, now called Jakarta Persistence. It is a specification that defines standard rules for managing Java objects and database operations. It provides annotations and interfaces but does not provide its own implementation.

**Banking example:**

In a banking application, I use JPA annotations such as `@Entity`, `@Id` and `@OneToMany` to define how account and customer objects map to database tables.

**Code:**

```
@Entity
public class Customer {

    @Id
    @GeneratedValue
    private Long id;

    private String name;
}
```

**Production scenario:**

Question: Why do we need JPA when Hibernate already exists?

Answer: Hibernate is a specific ORM implementation. JPA provides a standard specification so that applications can use a common persistence API without depending directly on Hibernate-specific APIs.

## **3. What is Hibernate?**

**Definition:**

Hibernate is an ORM framework and a popular implementation of the JPA specification. It maps Java objects to database tables, generates SQL queries and manages entity persistence.

**Banking example:**

When I save an Account entity, Hibernate generates the required INSERT query and executes it through JDBC.

**Code:**

```
Account account = new Account();
account.setBalance(new BigDecimal("50000"));

accountRepository.save(account);
```

**Production scenario:**

Question: Your application needs to communicate with a database without writing SQL for every operation. What would you use?

Answer: I would use Hibernate through JPA. It handles entity mapping, SQL generation, dirty checking and entity lifecycle management.

## **4. What is Spring Data JPA?**

**Definition:**

Spring Data JPA is a part of the Spring Data project that simplifies database operations. It provides repository interfaces and automatically implements common CRUD, pagination, sorting and query methods.

**Banking example:**

For Account Management, I create an AccountRepository extending JpaRepository. I don't need to manually implement basic methods like findById, save and deleteById.

**Code:**

```
public interface AccountRepository
        extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNumber(String accountNumber);
}
```

**Production scenario:**

Question: Your project contains 50 repository classes with repetitive CRUD implementations. How would you reduce this code?

Answer: I would use Spring Data JPA repositories. It automatically provides common database operations and reduces boilerplate code.

## **5. Explain the relationship between ORM, JPA, Hibernate and Spring Data JPA.**

**Definition:**

ORM is a technique for mapping objects to database tables. JPA is a specification, Hibernate implements that specification, and Spring Data JPA simplifies repository operations using JPA.

**Banking example:**

In Account Management, Spring Data JPA provides the repository, JPA defines the persistence standard, Hibernate generates SQL and JDBC communicates with Oracle.

**Code:**

```
@Entity
public class Account {
    @Id
    private Long id;
}

public interface AccountRepository
        extends JpaRepository<Account, Long> {
}
```

**Production scenario:**

Question: If you change Hibernate to another JPA provider, what happens?

Answer: If I use standard JPA APIs and the replacement provider supports the required mappings and features, I can reduce provider dependency. However, provider-specific features and configurations may require changes.

## **6. What is JpaRepository?**

**Definition:**

JpaRepository is a Spring Data JPA interface that provides ready-made database operations. It supports CRUD operations, pagination, sorting and flushing.

**Banking example:**

In a Customer Onboarding module, I extend JpaRepository to perform customer registration, customer retrieval and deletion.

**Code:**

```
public interface CustomerRepository
        extends JpaRepository<Customer, Long> {
}
```

**Production scenario:**

Question: You need to retrieve customer records with pagination. How would you implement it?

Answer: I would use JpaRepository with Pageable and PageRequest rather than retrieving all records at once.

## **7. What is an Entity?**

**Definition:**

An Entity is a Java class that represents a database table. Each entity instance represents a database record, and its properties map to table columns.

**Banking example:**

The Customer entity represents the customer table. Each Customer object represents one bank customer.

**Code:**

```
@Entity
@Table(name = "customer")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerName;
}
```

**Production scenario:**

Question: Your entity is not mapped to the expected database table. How would you resolve it?

Answer: I would verify the `@Entity` and `@Table` annotations, column mappings, entity scanning configuration and database schema.

## **8. What is the Entity Lifecycle?**

**Definition:**

An entity has four major lifecycle states: Transient, Managed, Detached and Removed. Hibernate tracks managed entities through the persistence context and automatically synchronizes their changes with the database.

**Banking example:**

When creating a new customer, the object is transient. After persisting it, the entity becomes managed. When the persistence context closes, it becomes detached.

**Code:**

```
Customer customer = new Customer();

// Transient

entityManager.persist(customer);

// Managed

entityManager.detach(customer);

// Detached

entityManager.remove(entityManager.merge(customer));

// Removed
```

**Production scenario:**

Question: You modified a detached entity, but the database is not updated. Why?

Answer: A detached entity is not tracked by the persistence context. I would merge the detached entity to copy its state into a managed entity and commit the transaction.

## **9. What is Persistence Context?**

**Definition:**

Persistence Context is an environment managed by EntityManager that maintains entity instances. It tracks managed entities, ensures entity identity within the context and detects changes through dirty checking.

**Banking example:**

When I retrieve an Account entity and update its balance inside a transaction, Hibernate tracks that change through the persistence context.

**Code:**

```
@Transactional
public void updateBalance(Long id) {

    Account account =
        entityManager.find(Account.class, id);

    account.setBalance(new BigDecimal("60000"));
}
```

**Production scenario:**

Question: Your application is loading thousands of entities and consuming too much memory. What would you do?

Answer: I would avoid loading all entities into one persistence context. I would use pagination or batch processing and periodically flush and clear the persistence context.

## **10. What is Dirty Checking?**

**Definition:**

Dirty checking is a Hibernate mechanism that automatically detects changes made to managed entities. During flush, Hibernate generates the required UPDATE statements for modified entities.

**Banking example:**

When an account balance changes from ₹40,000 to ₹50,000 inside a transaction, Hibernate detects the change and updates the database.

**Code:**

```
@Transactional
public void updateAccount(Long id) {

    Account account =
        accountRepository.findById(id).orElseThrow();

    account.setBalance(new BigDecimal("50000"));
}
```

**Production scenario:**

Question: You updated an entity but forgot to call save(). Will the database update?

Answer: If the entity is managed within an active transaction, Hibernate detects the changes through dirty checking and synchronizes them during flush. Explicitly calling save is generally unnecessary in this case.

## **11. What is Lazy Loading?**

**Definition:**

Lazy loading means associated data is fetched only when the application accesses that relationship. It helps avoid loading unnecessary associated data.

**Banking example:**

When retrieving a customer, we may not need all their account details immediately. We can configure the Customer-to-Account relationship as LAZY.

**Code:**

```
@OneToMany(fetch = FetchType.LAZY)
private List<Account> accounts;
```

**Production scenario:**

Question: Your API throws LazyInitializationException. How would you fix it?

Answer: I would check whether the lazy association is accessed after the persistence context is closed. I would fetch the required data inside the service transaction using JOIN FETCH, EntityGraph or DTO projection.

## **12. What is Eager Loading?**

**Definition:**

Eager loading means associated data is requested immediately when the entity is loaded. It is useful when the associated data is always required for a particular operation.

**Banking example:**

If a specific account-detail operation always requires its associated customer information, I can use an appropriate eager fetching strategy for that use case.

**Code:**

```
@ManyToOne(fetch = FetchType.EAGER)
private Customer customer;
```

**Production scenario:**

Question: Your API becomes slow after configuring several relationships as EAGER. What would you do?

Answer: I would inspect the generated SQL and identify unnecessary joins or additional queries. I would prefer LAZY mappings and explicitly fetch the required associations using JOIN FETCH or EntityGraph.

## **13. What is the N+1 Query Problem?**

**Definition:**

The N+1 problem occurs when Hibernate executes one query to retrieve the main records and additional queries for each associated entity. It increases database calls and reduces application performance.

**Banking example:**

When fetching 100 accounts and accessing the customer for each account, Hibernate may execute one query for accounts and 100 queries for customers.

**Code – Solution using JOIN FETCH:**

```
@Query("""
    SELECT a FROM Account a
    JOIN FETCH a.customer
    """)
List<Account> findAllWithCustomer();
```

**Production scenario:**

Question: An API executes 500 SQL queries for one request. How would you investigate?

Answer: I would enable SQL logging and query statistics, identify repeated queries and inspect entity relationships. I would resolve unnecessary database calls using JOIN FETCH, EntityGraph, DTO projection or batch fetching.

## **14. What is @Transactional?**

**Definition:**

`@Transactional` manages database operations as a single transaction. It helps maintain data consistency by committing successful operations and rolling back eligible failures.

**Banking example:**

During a fund transfer, money must be debited from one account and credited to another account. Both operations should succeed together.

**Code:**

```
@Transactional
public void transferMoney(
        Account from, Account to,
        BigDecimal amount) {

    from.setBalance(from.getBalance().subtract(amount));

    to.setBalance(to.getBalance().add(amount));
}
```

**Production scenario:**

Question: Money is debited from Account A, but crediting Account B fails. How would you handle it?

Answer: I would execute both database updates inside a single transaction. If an eligible exception occurs, the transaction should roll back to prevent partial updates.

## **15. What is JPQL?**

**Definition:**

JPQL stands for Java Persistence Query Language. It is used to query entity classes and their properties rather than directly querying database tables and columns.

**Banking example:**

I need to retrieve all accounts with a balance greater than ₹50,000.

**Code:**

```
@Query("""
    SELECT a FROM Account a
    WHERE a.balance > :amount
    """)
List<Account> findByBalance(
    @Param("amount") BigDecimal amount);
```

**Production scenario:**

Question: You need a query that works across different database platforms. What would you prefer?

Answer: I would prefer JPQL for standard entity-based queries because it is database-independent in principle, subject to provider and database differences.

## **16. What is a Native Query?**

**Definition:**

A Native Query allows developers to execute actual SQL directly against the database. It is useful when complex database-specific SQL or database-specific features are required.

**Banking example:**

I need to retrieve customer details using a complex Oracle SQL query.

**Code:**

```
@Query(
    value = "SELECT * FROM account WHERE balance > :amount",
    nativeQuery = true
)
List<Account> findAccounts(
    @Param("amount") BigDecimal amount);
```

**Production scenario:**

Question: JPQL cannot efficiently express a complex database-specific query. What would you do?

Answer: I would consider a native SQL query after evaluating its database dependency and maintainability.

## **17. What is Pagination and Sorting?**

**Definition:**

Pagination divides a large result set into smaller pages. Sorting arranges the records based on specified columns.

**Banking example:**

A bank has one million customer records. Instead of retrieving all records, the API retrieves 20 customers per page.

**Code:**

```
Pageable pageable =
    PageRequest.of(
        0,
        20,
        Sort.by("id").ascending()
    );

Page<Customer> customers =
    customerRepository.findAll(pageable);
```

**Production scenario:**

Question: Your API becomes slow when retrieving millions of records. How would you improve it?

Answer: I would implement pagination, retrieve only the required columns using projections where appropriate and consider keyset pagination for deep-page queries.

## **18. What is First-Level Cache?**

**Definition:**

First-level cache is maintained inside the Hibernate persistence context. It is enabled by default and stores managed entities so that repeated retrievals within the same persistence context can avoid additional database queries.

**Banking example:**

If the same Account entity is retrieved twice using the same EntityManager, Hibernate can return the existing managed instance.

**Code:**

```
Account a1 =
    entityManager.find(Account.class, 101L);

Account a2 =
    entityManager.find(Account.class, 101L);
```

**Production scenario:**

Question: Why is the second retrieval not executing another SELECT query?

Answer: Because the entity is already available in the first-level cache of the persistence context.

## **19. What is Second-Level Cache?**

**Definition:**

Second-level cache is an optional Hibernate cache shared across different persistence contexts through the SessionFactory. It helps reduce repeated database reads for frequently accessed data.

**Banking example:**

Country codes or bank branch reference data may be accessed frequently and can be considered for second-level caching.

**Code:**

```
@Entity
@Cacheable
@org.hibernate.annotations.Cache(
    usage = CacheConcurrencyStrategy.READ_ONLY
)
public class BankBranch {

    @Id
    private Long id;
}
```

**Production scenario:**

Question: After enabling second-level caching, memory usage increases. What would you investigate?

Answer: I would check cache regions, eviction policies, entity sizes, cache hit ratios and whether frequently changing entities are unnecessarily cached.

## **20. What is Optimistic Locking?**

**Definition:**

Optimistic locking prevents conflicting updates using version checking. It allows concurrent reads and detects conflicting modifications when transactions attempt to update the same record.

**Banking example:**

Two users attempt to update the same account details. The version number helps identify whether another transaction has already modified the record.

**Code:**

```
@Version
private Long version;
```

**Production scenario:**

Question: Two users update the same record simultaneously. How would you prevent lost updates?

Answer: I would use optimistic locking with `@Version`. Hibernate checks the version during the update and detects conflicting modifications.

## **21. What is Pessimistic Locking?**

**Definition:**

Pessimistic locking uses database-level locks to prevent conflicting transactions from modifying a record simultaneously. It is useful when concurrent updates are frequent and data consistency is critical.

**Banking example:**

During a highly contended account operation, I may lock the account record while processing the transaction.

**Code:**

```
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT a FROM Account a WHERE a.id = :id")
Optional<Account> findByIdForUpdate(
    @Param("id") Long id);
```

**Production scenario:**

Question: Multiple transactions frequently update the same account. What locking approach would you consider?

Answer: I would evaluate pessimistic locking to prevent concurrent modifications. I would also keep transactions short and monitor lock waits and deadlocks.

## **22. What is CascadeType?**

**Definition:**

CascadeType propagates persistence operations from a parent entity to its associated child entities. It helps manage related entities without manually performing every operation.

**Banking example:**

When registering a customer with associated onboarding documents, saving the customer may also persist the associated documents if the relationship is configured with CascadeType.PERSIST.

**Code:**

```
@OneToMany(
    mappedBy = "customer",
    cascade = CascadeType.PERSIST
)
private List<Document> documents;
```

**Production scenario:**

Question: Deleting a customer unexpectedly deletes associated records. How would you investigate?

Answer: I would inspect the cascade configuration, especially CascadeType.REMOVE and CascadeType.ALL, and verify whether deletion of associated records is actually required by the business rules.

## **23. What is orphanRemoval?**

**Definition:**

orphanRemoval automatically deletes a child entity when it is removed from its parent's relationship. It is useful when the child entity's lifecycle depends on the parent.

**Banking example:**

If a customer onboarding application allows removal of an unsubmitted temporary document, orphanRemoval may be appropriate.

**Code:**

```
@OneToMany(
    mappedBy = "customer",
    cascade = CascadeType.ALL,
    orphanRemoval = true
)
private List<Document> documents;
```

**Production scenario:**

Question: A child record remains in the database after removing it from the parent's collection. How would you fix it?

Answer: I would check the relationship ownership, synchronization of both sides and orphanRemoval configuration.

## **24. What is EntityGraph?**

**Definition:**

EntityGraph is a JPA feature that defines which associated entities should be fetched for a particular query. It allows developers to control fetching without changing the default relationship mapping.

**Banking example:**

The account details API needs both account and customer information, but other APIs need only account information.

**Code:**

```
@EntityGraph(attributePaths = {"customer"})
Optional<Account> findWithCustomerById(Long id);
```

**Production scenario:**

Question: One API requires customer details, but you don't want every API to load customer information eagerly. What would you do?

Answer: I would keep the relationship LAZY and use EntityGraph for the specific API that requires customer information.

## **25. What is DTO Projection?**

**Definition:**

DTO projection retrieves only the required fields instead of loading the complete entity and its relationships. It helps reduce unnecessary data retrieval and entity mapping overhead.

**Banking example:**

The account summary screen needs only account number, balance and status, not the complete customer and transaction details.

**Code:**

```
public record AccountSummary(
    String accountNumber,
    BigDecimal balance,
    String status
) {}
```

```
@Query("""
    SELECT new com.example.dto.AccountSummary(
        a.accountNumber, a.balance, a.status
    )
    FROM Account a
    """)
List<AccountSummary> findAccountSummaries();
```

**Production scenario:**

Question: Your API retrieves large entity objects but uses only three columns. How would you optimize it?

Answer: I would use DTO projections to fetch only the required columns and reduce unnecessary database data transfer and entity hydration.

## **26. What is OSIV?**

**Definition:**

OSIV stands for Open Session in View. It keeps the persistence context open during the web request, allowing lazy associations to be loaded even after the service transaction has completed.

**Banking example:**

An account API returns an Account entity, and the controller accesses its lazy Customer relationship after the service method has completed.

**Code:**

```
spring.jpa.open-in-view=false
```

**Production scenario:**

Question: Why is OSIV considered risky?

Answer: OSIV can cause unexpected database queries during response serialization, extend database resource usage and hide poor fetching strategies. I prefer fetching required data inside the service layer and returning DTOs.

## **27. What is HikariCP?**

**Definition:**

HikariCP is a lightweight JDBC connection pool commonly used in Spring Boot applications. It manages reusable database connections and reduces the overhead of creating new connections for every request.

**Banking example:**

Multiple banking API requests need database access simultaneously. HikariCP manages a pool of database connections for these requests.

**Code:**

```
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=30000
```

**Production scenario:**

Question: Your application reports connection pool exhaustion. How would you resolve it?

Answer: I would check active and idle connections, pending requests, connection leaks and long-running transactions. I would optimize queries and tune the pool size according to database capacity.

## **28. What is Batch Processing in Hibernate?**

**Definition:**

Batch processing groups multiple database operations into batches instead of executing each operation separately. It reduces database round trips and improves performance for large data operations.

**Banking example:**

A bank needs to update the status of 10,000 accounts during a scheduled processing job.

**Code:**

```
for (int i = 0; i < accounts.size(); i++) {

    entityManager.persist(accounts.get(i));

    if (i % 50 == 0) {
        entityManager.flush();
        entityManager.clear();
    }
}
```

Configuration:

```
spring.jpa.properties.hibernate.jdbc.batch_size=50
```

**Production scenario:**

Question: Your application consumes too much memory while processing one million records. What would you do?

Answer: I would process records in controlled batches, periodically flush and clear the persistence context, and avoid keeping all entities in memory.

## **29. What is the difference between save() and saveAndFlush()?**

**Definition:**

`save()` persists or merges an entity through the Spring Data JPA repository, but SQL execution may be delayed until flush. `saveAndFlush()` saves the entity and immediately synchronizes pending persistence-context changes with the database.

**Banking example:**

During customer registration, save() is generally sufficient. If the next operation requires the database to have received the pending changes immediately, saveAndFlush() may be useful.

**Code:**

```
customerRepository.save(customer);

customerRepository.saveAndFlush(customer);
```

**Production scenario:**

Question: You saved an entity, but the INSERT query has not executed yet. Why?

Answer: Hibernate may delay SQL execution until flush or transaction commit. If immediate synchronization is required, I can use saveAndFlush().

## **30. How do you debug a slow Hibernate application?**

**Definition:**

Hibernate performance debugging involves analyzing generated SQL, query execution time, database execution plans, fetching strategies and connection usage.

**Banking example:**

The account statement API takes 10 seconds to return customer transaction details.

**Code:**

```
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.orm.jdbc.bind=TRACE
```

**Production scenario:**

Question: Your Hibernate-based API suddenly becomes slow in production. What steps will you take?

Answer:

1. Check API response time and database metrics.
2. Identify slow SQL queries.
3. Analyze execution plans and indexes.
4. Check N+1 queries and unnecessary joins.
5. Review transaction duration and connection pool usage.
6. Optimize queries and fetching strategies.
7. Compare performance after the changes.

## **Final revision – Important questions**

| Priority  | Topics                                   |
| --------- | ---------------------------------------- |
| Very high | JPA vs Hibernate vs Spring Data JPA      |
| Very high | Entity lifecycle and Persistence Context |
| Very high | Lazy vs Eager and N+1                    |
| Very high | @Transactional and Dirty Checking        |
| Very high | JPQL vs Native Query                     |
| Very high | Optimistic vs Pessimistic locking        |
| High      | First-level and Second-level cache       |
| High      | EntityGraph and DTO projection           |
| High      | Pagination and Batch Processing          |
| High      | OSIV and HikariCP                        |
