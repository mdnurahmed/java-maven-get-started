# Tutorial 2: Project Structure and Java Classes

## Project Architecture Overview

Our project follows a layered architecture pattern, organizing code by functionality:

```
src/main/java/com/example/jsonreader/
├── Main.java                    # Entry point
├── model/                       # Data models (POJOs)
│   ├── User.java
│   ├── Address.java
│   └── Company.java
├── service/                     # Business logic services
│   ├── ApiService.java
│   └── JsonParser.java
└── util/                        # Utility classes
    └── FileWriter.java
```

### Why This Structure?

This organization provides:
- **Separation of Concerns**: Each layer has a specific responsibility
- **Maintainability**: Easy to find and modify code
- **Testability**: Each component can be tested independently
- **Scalability**: Easy to add new features

## Package Naming Convention

Java uses reverse domain naming:
```
com.example.jsonreader
 └─┬──┘  └──┬──┘  └───┬───┘
   │       │         └─ Project/Application name
   │       └─────────── Company/Organization name
   └─────────────────── Top-level domain
```

## Understanding Each Component

### 1. Model Classes (POJOs)

**POJO** = Plain Old Java Object (a simple class with fields, getters, and setters)

#### User.java (src/main/java/com/example/jsonreader/model/User.java:1)

```java
public class User {
    private int id;
    private String name;
    private String email;
    // ... other fields

    // Default constructor - required by Gson
    public User() {}

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
}
```

**Key Concepts:**

1. **Private Fields**: Encapsulation - hide internal data
2. **Default Constructor**: Required by many libraries (like Gson) for object creation
3. **Getters/Setters**: Controlled access to private fields
4. **toString() Method**: Provides a string representation for debugging

**Why Getters/Setters?**
```java
// Instead of: user.name = "John";  (direct access)
// We use: user.setName("John");     (controlled access)
```

Benefits:
- Add validation logic later without breaking code
- Make fields read-only (only getter, no setter)
- Add logging or other side effects

#### Address.java and Company.java

These are **nested objects** within User. They follow the same POJO pattern.

**Nested Class Example** (Address.java:61):
```java
public static class Geo {
    private String lat;
    private String lng;
    // ...
}
```

The `static` keyword here means Geo can exist independently of Address instances.

### 2. Service Classes

Services contain the business logic and operations.

#### ApiService.java (src/main/java/com/example/jsonreader/service/ApiService.java:1)

This class handles HTTP communication using OkHttp library.

**Key Components:**

```java
private final OkHttpClient client;
```
- **final**: Can't be reassigned after initialization
- **OkHttpClient**: Thread-safe HTTP client from OkHttp library

**Constructor Pattern:**
```java
public ApiService() {
    this.client = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build();
}
```

**Builder Pattern**: A way to construct objects with many optional parameters
```java
new OkHttpClient.Builder()
    .option1(value1)
    .option2(value2)
    .build();
```

**Making HTTP Requests:**
```java
Request request = new Request.Builder()
        .url(url)
        .get()
        .addHeader("Accept", "application/json")
        .build();
```

**Try-with-Resources** (src/main/java/com/example/jsonreader/service/ApiService.java:43):
```java
try (Response response = client.execute(request)) {
    // Use response
}  // Automatically closes response
```

This ensures the Response is closed automatically, preventing resource leaks!

#### JsonParser.java (src/main/java/com/example/jsonreader/service/JsonParser.java:1)

This class handles JSON parsing using Gson library.

**Gson Initialization:**
```java
this.gson = new GsonBuilder()
        .setPrettyPrinting()  // Makes JSON human-readable
        .create();
```

**TypeToken for Generic Types:**
```java
Type userListType = new TypeToken<List<User>>() {}.getType();
return gson.fromJson(jsonString, userListType);
```

**Why TypeToken?**
Due to Java's type erasure, `List<User>` becomes just `List` at runtime. TypeToken preserves the generic type information.

**How Gson Works:**
1. Reads the JSON structure
2. Matches JSON field names to Java field names
3. Creates objects using default constructor
4. Sets values using reflection

Example JSON to Java:
```json
{
  "id": 1,
  "name": "John",
  "email": "john@example.com"
}
```
↓ Gson transforms to ↓
```java
User user = new User();
user.setId(1);
user.setName("John");
user.setEmail("john@example.com");
```

### 3. Utility Classes

#### FileWriter.java (src/main/java/com/example/jsonreader/util/FileWriter.java:1)

Handles all file writing operations.

**Constructor Initialization:**
```java
public FileWriter(String outputDirectory) {
    this.outputDirectory = outputDirectory;
    createDirectoryIfNotExists();
}
```

The constructor ensures the output directory exists before any writes.

**Timestamp Generation:**
```java
String timestamp = LocalDateTime.now()
    .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
```
Creates filenames like: `users_20240115_143022.json`

**NIO.2 File API** (Modern Java file operations):
```java
Path filePath = Paths.get(outputDirectory, filename);

try (BufferedWriter writer = Files.newBufferedWriter(
        filePath,
        StandardCharsets.UTF_8,
        StandardOpenOption.CREATE,
        StandardOpenOption.TRUNCATE_EXISTING)) {
    writer.write(content);
}
```

**Key Concepts:**
- **Path**: Modern way to represent file paths
- **BufferedWriter**: Efficient writing by buffering data
- **StandardCharsets.UTF_8**: Ensures proper encoding
- **StandardOpenOption**: Flags for file operations
  - `CREATE`: Create file if doesn't exist
  - `TRUNCATE_EXISTING`: Overwrite if exists
  - `APPEND`: Add to end of file

### 4. Main Class

#### Main.java (src/main/java/com/example/jsonreader/Main.java:1)

The entry point that orchestrates everything.

**The main Method:**
```java
public static void main(String[] args) {
    // Entry point
}
```
- **static**: Can be called without creating an instance
- **void**: Doesn't return anything
- **String[] args**: Command-line arguments

**Application Flow:**

```java
// 1. Initialize
ApiService apiService = new ApiService();
JsonParser jsonParser = new JsonParser();
FileWriter fileWriter = new FileWriter("output");

try {
    // 2. Fetch data
    String jsonResponse = apiService.fetchUsers();

    // 3. Parse data
    List<User> users = jsonParser.parseUsers(jsonResponse);

    // 4. Write to file
    String filePath = fileWriter.writeWithTimestamp(...);

} catch (IOException e) {
    // Handle errors
} finally {
    // Clean up
    apiService.close();
}
```

**Exception Handling:**

```java
try {
    // Code that might throw an exception
} catch (IOException e) {
    // Handle the exception
    System.err.println("Error: " + e.getMessage());
} finally {
    // Always runs (cleanup code)
}
```

**Types of Exceptions:**
- **Checked Exceptions** (IOException): Must be caught or declared
- **Unchecked Exceptions** (RuntimeException): Don't need to be caught

## Java Concepts Demonstrated

### 1. Encapsulation
Private fields with public getters/setters protect internal state.

### 2. Object-Oriented Design
- Models represent data
- Services contain logic
- Utilities provide helper functions

### 3. Dependency Management
Classes depend on interfaces/abstractions, not concrete implementations.

### 4. Resource Management
Using try-with-resources and finally blocks to clean up.

### 5. Type Safety
Strong typing catches errors at compile time:
```java
List<User> users = ...  // Type-safe collection
```

### 6. Package Organization
Logical grouping of related classes.

## Best Practices Demonstrated

1. **Single Responsibility**: Each class has one clear purpose
2. **DRY (Don't Repeat Yourself)**: Reusable utility methods
3. **Error Handling**: Proper exception handling
4. **Resource Cleanup**: Closing connections and files
5. **Readable Code**: Clear naming and comments
6. **Separation of Concerns**: UI, business logic, and data access separated

## Common Java Patterns Used

### 1. Service Layer Pattern
Business logic separated into service classes.

### 2. POJO/Bean Pattern
Simple data objects with getters/setters.

### 3. Builder Pattern
Used by OkHttpClient and Gson for flexible object construction.

### 4. Factory Method Pattern
Service constructors set up dependencies.

## Key Java Features

### Packages
```java
package com.example.jsonreader.model;
```
Organizes classes into namespaces.

### Imports
```java
import java.io.IOException;
import com.example.jsonreader.model.User;
```
Makes classes from other packages available.

### Access Modifiers
- **public**: Accessible everywhere
- **private**: Only within the class
- **protected**: Within package and subclasses
- **(default)**: Within package only

### Method Signatures
```java
public String fetchUsers() throws IOException
 │      │         │           │
 │      │         │           └─ Declares checked exception
 │      │         └───────────── Method name
 │      └─────────────────────── Return type
 └────────────────────────────── Access modifier
```

## Next Steps

Now that you understand the code structure and Java concepts, proceed to the next tutorial to learn how to run and test the project!
