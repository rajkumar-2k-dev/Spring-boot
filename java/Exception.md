# **Java Exception Handling – Complete Notes (Easy English)**

I have corrected the grammar and simplified the English while keeping your original concepts and order. These notes are suitable for learning and interview preparation.

# **1. Exception**

**Definition:**

An exception is an unwanted or unexpected event that interrupts the normal flow of program execution.

**Example:**

```java
int a = 10;
int b = 0;

int result = a / b;
```

Here, dividing a number by zero causes an `ArithmeticException`.

# **2. Purpose of Exception Handling**

The main purpose of exception handling is **graceful termination of the program**.

It helps us handle unexpected situations without terminating the program abnormally.

**Real-time example: Database connection**

1. Open a database connection.
2. Read data from the database.
3. Suddenly, an SQLException occurs.
4. Handle the exception.
5. Close the database connection.

Even if an exception occurs, we should properly close the opened resources.

# **3. Exception Handling**

**Definition:**

Exception handling is the process of providing an alternative way to continue the program normally when an exception occurs.

It helps us prevent abnormal termination and maintain the normal flow of the application wherever possible.

# **4. Runtime Stack Mechanism**

- For every thread, the JVM creates a separate runtime stack.
- Whenever a method is called, a new stack frame is created and added to the stack.
- Each stack frame contains method-related information and local variables.
- Once method execution is completed, its corresponding stack frame is removed.
- When all method calls are completed, the runtime stack becomes empty.
- When a thread terminates, its runtime stack is also removed.

**Example:**

```java
public class Main {

    public static void main(String[] args) {
        method1();
    }

    static void method1() {
        method2();
    }

    static void method2() {
        System.out.println("Hello Java");
    }
}
```

Execution order:

1. `main()` is called.
2. `method1()` is called.
3. `method2()` is called.
4. `method2()` completes.
5. `method1()` completes.
6. `main()` completes.

# **5. Default Exception Handling in Java**

If an exception occurs and there is no matching exception handler, the JVM's default exception handler takes responsibility.

It prints:

- Exception name.
- Exception description.
- Stack trace.

The remaining statements in the affected thread will not execute.

# **6. Exception Hierarchy**

The root class of Java's exception hierarchy is `Throwable`.

It contains two main child classes:

**Throwable**

Root class

**Exception**

Application-level problems

- Checked Exception
- Unchecked Exception

**Error**

Serious system or JVM problems

- OutOfMemoryError
- StackOverflowError

**Exception:** Problems that applications can often handle through programming.

**Error:** Serious problems that applications generally cannot recover from.

# **7. Checked Exception vs Unchecked Exception**

Think about an exam hall ticket.

The exam authority checks whether you have your hall ticket before allowing you to write the exam. Similarly, the Java compiler checks certain exceptions during compilation.

## **Checked Exception**

**Definition:**

The exceptions that are checked by the compiler at compile time are called checked exceptions.

The programmer must either handle them using `try-catch` or declare them using `throws`.

Examples:

- IOException
- SQLException
- ClassNotFoundException
- InterruptedException

```java
import java.io.*;

public class Main {
    public static void main(String[] args) {

        try {
            FileReader fr = new FileReader("test.txt");
        } catch (IOException e) {
            System.out.println("File not found");
        }
    }
}
```

## **Unchecked Exception**

**Definition:**

The exceptions that are not checked by the compiler at compile time are called unchecked exceptions.

Handling them is not compulsory.

Examples:

- ArithmeticException
- NullPointerException
- ArrayIndexOutOfBoundsException
- NumberFormatException

```java
public class Main {
    public static void main(String[] args) {

        int a = 10;
        int b = 0;

        System.out.println(a / b);
    }
}
```

## **Difference**

| Checked Exception                                                            | Unchecked Exception               |
| ---------------------------------------------------------------------------- | --------------------------------- |
| Checked at compile time                                                      | Not checked at compile time       |
| Handling or declaring is mandatory                                           | Handling or declaring is optional |
| Usually extends Exception directly or indirectly, excluding RuntimeException | Extends RuntimeException          |
| Example: IOException                                                         | Example: NullPointerException     |

# **8. Fully Checked vs Partially Checked Exception**

**Fully Checked Exception:**

An exception class is fully checked when all its child classes are also checked exceptions.

Examples:

- IOException
- SQLException

**Partially Checked Exception:**

An exception class is partially checked when some of its child classes are checked and some are unchecked.

Examples:

- Exception
- Throwable

Reason:

- `Exception` has `RuntimeException` as a child, which is unchecked.
- `Throwable` has `Error` as a child, which is unchecked in the compiler's checked-exception classification.

# **9. How to Resolve Exceptions?**

We can handle exceptions using:

- try
- catch
- finally

## **try block**

The try block contains the code that may cause an exception.

It is also called risky code.

```java
try {
    int result = 10 / 0;
}
```

## **catch block**

The catch block contains the code used to handle an exception.

```java
try {
    int result = 10 / 0;
} catch (ArithmeticException e) {
    System.out.println("Cannot divide by zero");
}
```

## **Exception Printing Methods**

Java provides three important methods to print exception information.

| Method                | Description                                                 |
| --------------------- | ----------------------------------------------------------- |
| `e.printStackTrace()` | Prints exception name, description and complete stack trace |
| `e.toString()`        | Prints exception name and description                       |
| `e.getMessage()`      | Prints only exception description                           |

Example:

```java
try {
    int result = 10 / 0;
} catch (ArithmeticException e) {

    e.printStackTrace();

    System.out.println(e.toString());

    System.out.println(e.getMessage());
}
```

# **10. finally Block**

**Definition:**

The finally block is used to maintain cleanup code.

It normally executes whether an exception occurs or not, and whether the exception is handled or not.

Example:

```java
try {
    int result = 10 / 2;
    System.out.println(result);
} catch (Exception e) {
    System.out.println("Exception occurred");
} finally {
    System.out.println("Cleanup code");
}
```

Output:

```plaintext
5
Cleanup code
```

**Important points:**

1. Finally block is mainly used to close resources such as database connections and file connections.
2. It executes whether an exception occurs or not in normal execution.
3. It executes even when a matching catch block is not available, before the exception propagates further.
4. There are exceptional situations where finally might not execute, such as JVM termination.

# **11. finally Return Statement**

**Concept:**

When both the try/catch block and finally block contain return statements, the finally block's return value takes precedence.

Example:

```java
public class Main {

    static int method() {
        try {
            return 10;
        } finally {
            return 20;
        }
    }

    public static void main(String[] args) {
        System.out.println(method());
    }
}
```

Output:

```plaintext
20
```

**Important:** Avoid writing return statements inside finally blocks because they can override earlier return values and even suppress exceptions.

# **12. Control Flow of try-catch-finally**

There are three important cases.

**Case 1: No exception occurs**

```java
try {
    statement1;
    statement2;
    statement3;
} catch (Exception e) {
    // Handling code
} finally {
    // Cleanup code
}
```

Execution order:

`statement1 → statement2 → statement3 → finally`

**Case 2: Exception occurs at statement2 and matching catch block is available**

Execution order:

`statement1 → statement2 → catch → finally`

Remaining statements inside the try block will not execute.

**Case 3: Exception occurs at statement2 and matching catch block is not available**

Execution order:

`statement1 → statement2 → finally → exception propagates to caller`

# **13. throw Keyword**

**Definition:**

The throw keyword is used to manually throw an exception object to the JVM.

It is mainly used when we want to create an exception condition based on our business requirements.

Example:

```java
public class Main {

    public static void main(String[] args) {

        int age = 15;

        if (age < 18) {
            throw new ArithmeticException("Not eligible to vote");
        }

        System.out.println("Eligible to vote");
    }
}
```

Here, we manually create and throw an exception.

# **14. throws Keyword**

**Definition:**

The throws keyword is used to delegate the responsibility of exception handling to the caller method.

The caller may handle the exception or further delegate it to another caller.

Example:

```java
import java.io.*;

public class Main {

    static void readFile() throws IOException {
        FileReader fr = new FileReader("test.txt");
    }

    public static void main(String[] args) {

        try {
            readFile();
        } catch (IOException e) {
            System.out.println("File handling exception");
        }
    }
}
```

**Important points:**

1. The throws keyword is mainly used with checked exceptions to satisfy compiler requirements.
2. It can also be used with unchecked exceptions, but it is not mandatory.
3. It does not handle the exception by itself.
4. If nobody handles the exception, abnormal termination may occur.

# **15. Exception Handling Keywords**

| Keyword   | Purpose                                                   |
| --------- | --------------------------------------------------------- |
| `try`     | Maintains risky code                                      |
| `catch`   | Maintains exception handling code                         |
| `finally` | Maintains cleanup code                                    |
| `throw`   | Manually throws an exception object                       |
| `throws`  | Delegates exception handling responsibility to the caller |

# **16. final vs finally vs finalize**

## **final**

`final` is a keyword used as a modifier.

It is applicable to classes, methods and variables.

| Usage          | Purpose              |
| -------------- | -------------------- |
| final class    | Cannot be inherited  |
| final method   | Cannot be overridden |
| final variable | Cannot be reassigned |

Example:

```java
final int age = 25;

// age = 30; // Compilation error
```

## **finally**

`finally` is a block associated with try-catch.

It is mainly used to maintain cleanup code.

Example:

```java
try {
    System.out.println("Try block");
} finally {
    System.out.println("Cleanup code");
}
```

## **finalize()**

`finalize()` was a method associated with the garbage collection mechanism.

Historically, the garbage collector could invoke this method before reclaiming an object.

Example:

```java
@Override
protected void finalize() throws Throwable {
    System.out.println("Object cleanup");
}
```

**Important note:** `finalize()` is deprecated since Java 9 and should not be used in modern Java applications. Its execution is not guaranteed.

### **Difference**

| final                                        | finally                | finalize()                      |
| -------------------------------------------- | ---------------------- | ------------------------------- |
| Keyword                                      | Block                  | Method                          |
| Used with class, method, variable            | Used with try-catch    | Historically associated with GC |
| Prevents modification/inheritance/overriding | Maintains cleanup code | Legacy object cleanup mechanism |

# **17. Customized or User-Defined Exception**

**Definition:**

The exceptions created explicitly by programmers to meet their application or business requirements are called user-defined or customized exceptions.

Example:

```java
class InvalidAgeException extends Exception {

    InvalidAgeException(String message) {
        super(message);
    }
}

public class Main {

    public static void main(String[] args) {

        int age = 15;

        try {
            if (age < 18) {
                throw new InvalidAgeException(
                    "Age must be 18 or above"
                );
            }
        } catch (InvalidAgeException e) {
            System.out.println(e.getMessage());
        }
    }
}
```

Here, `InvalidAgeException` is our own customized exception.

# **18. Try With Resources**

Before Java 7, whenever we opened a resource, we had to close it explicitly using finally.

From Java 7 onwards, Java introduced **Try With Resources**.

It automatically closes resources after the try block completes.

## **Before Java 7**

```java
FileReader fr = null;

try {
    fr = new FileReader("test.txt");
} catch (IOException e) {
    e.printStackTrace();
} finally {
    try {
        if (fr != null) {
            fr.close();
        }
    } catch (IOException e) {
        e.printStackTrace();
    }
}
```

## **Java 7 onwards**

```java
try (FileReader fr = new FileReader("test.txt")) {

    System.out.println("Reading file");

} catch (IOException e) {
    e.printStackTrace();
}
```

**Advantages:**

1. No need to close resources explicitly.
2. Reduces the length of the code.
3. Improves code readability.
4. Prevents resource leaks.

## **Important Conclusions**

**Conclusion 1:** We can create any number of resources inside try-with-resources. Each resource must be separated by a semicolon (`;`).

```java
try (
    FileReader fr = new FileReader("input.txt");
    FileWriter fw = new FileWriter("output.txt")
) {
    // Business logic
}
```

**Conclusion 2: AutoCloseable interface**

Resources used in try-with-resources must implement the `AutoCloseable` interface (or its subinterface `Closeable`).

The AutoCloseable interface contains one method:

```java
void close() throws Exception;
```

Java automatically calls the close method when the try block completes.

**Conclusion 3: Java 9 improvement**

Before Java 9, we generally had to declare resources inside the try parentheses.

From Java 9 onwards, we can use already-declared final or effectively final resources.

Example:

```java
FileReader fr = new FileReader("test.txt");

try (fr) {
    System.out.println("Reading file");
} catch (IOException e) {
    e.printStackTrace();
}
```

## **Quick Interview Revision**

| Topic                  | Remember this point                          |
| ---------------------- | -------------------------------------------- |
| Exception              | Unexpected event that interrupts normal flow |
| Purpose                | Graceful termination                         |
| Runtime Stack          | Separate stack for every thread              |
| Throwable              | Root class                                   |
| Checked Exception      | Compiler checks it                           |
| Unchecked Exception    | Compiler does not check it                   |
| try                    | Risky code                                   |
| catch                  | Exception handling code                      |
| finally                | Cleanup code                                 |
| throw                  | Manually throw an exception                  |
| throws                 | Delegate responsibility                      |
| final                  | Modifier                                     |
| finally                | Block                                        |
| finalize()             | Deprecated method                            |
| User-defined Exception | Programmer-created exception                 |
| Try With Resources     | Automatically closes resources               |
