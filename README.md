# Java Maven JSON Reader - Learning Project

A comprehensive Maven project designed for learning Java, demonstrating:
- HTTP requests with OkHttp
- JSON parsing with Gson
- File I/O operations
- Multi-class project structure
- Maven dependency management

## What This Project Does

1. Makes an HTTPS GET request to JSONPlaceholder API
2. Fetches user data in JSON format
3. Parses the JSON into Java objects
4. Writes the data to files (JSON and text summary)

## Project Structure

```
java-start/
├── pom.xml                          # Maven configuration
├── README.md                        # This file
├── docs/                            # Tutorial documentation
│   ├── 01-maven-and-pom.md         # Maven basics
│   ├── 02-project-structure-and-code.md  # Code explanation
│   └── 03-running-the-project.md   # How to run
├── src/
│   └── main/
│       └── java/
│           └── com/example/jsonreader/
│               ├── Main.java        # Application entry point
│               ├── model/           # Data models
│               │   ├── User.java
│               │   ├── Address.java
│               │   └── Company.java
│               ├── service/         # Business logic
│               │   ├── ApiService.java
│               │   └── JsonParser.java
│               └── util/            # Utilities
│                   └── FileWriter.java
└── output/                          # Generated files (created on run)
```

## Quick Start

### Prerequisites

- Java 11 or higher
- Maven 3.6 or higher
- Internet connection

### Run the Project

```bash
# Download dependencies and compile
mvn compile

# Run the application
mvn exec:java
```

### Build Executable JAR

```bash
# Build with all dependencies
mvn clean package

# Run the JAR
java -jar target/json-reader-1.0-SNAPSHOT.jar
```

## Learning Path

Follow these tutorials in order:

1. **[Maven Basics and pom.xml](docs/01-maven-and-pom.md)**
   - What is Maven?
   - Understanding pom.xml
   - Dependencies and plugins
   - Maven commands and lifecycle

2. **[Project Structure and Java Classes](docs/02-project-structure-and-code.md)**
   - Package organization
   - Model classes (POJOs)
   - Service layer
   - Utility classes
   - Java concepts and patterns

3. **[Running and Testing the Project](docs/03-running-the-project.md)**
   - How to run the application
   - Understanding output
   - Debugging and troubleshooting
   - Modifying and experimenting

## Technologies Used

| Technology | Purpose | Version |
|------------|---------|---------|
| Java | Programming language | 11+ |
| Maven | Build tool & dependency management | 3.6+ |
| OkHttp | HTTP client library | 4.12.0 |
| Gson | JSON parsing library | 2.10.1 |
| JSONPlaceholder | Fake REST API for testing | - |

## Key Concepts Demonstrated

### Java Concepts
- Object-Oriented Programming (OOP)
- Packages and imports
- Exception handling (try-catch-finally)
- Resource management (try-with-resources)
- Collections (List)
- Generics (List\<User\>)
- Access modifiers
- Encapsulation

### Maven Concepts
- Project structure
- Dependency management
- Build lifecycle
- Plugins
- Creating executable JARs

### Design Patterns
- Service Layer Pattern
- POJO/Bean Pattern
- Builder Pattern (OkHttp, Gson)
- Separation of Concerns

## API Endpoint

The project uses [JSONPlaceholder](https://jsonplaceholder.typicode.com/), a free fake REST API:

- **Endpoint**: `https://jsonplaceholder.typicode.com/users`
- **Method**: GET
- **Returns**: Array of 10 user objects with nested data

## Output Files

When you run the application, it creates files in the `output/` directory:

1. **users_YYYYMMDD_HHMMSS.json** - Full JSON data with formatting
2. **users_summary.txt** - Human-readable summary of users

## Customization Ideas

### Easy Modifications
- Change the API endpoint to fetch different data (posts, comments, etc.)
- Add more fields to display in the summary
- Change the output format (CSV, XML, etc.)
- Modify the timestamp format

### Intermediate Challenges
- Add command-line arguments for configuration
- Read API URL from a properties file
- Add filtering (e.g., users from a specific city)
- Sort users by different criteria

### Advanced Projects
- Add a database to store fetched data
- Create a REST API to serve the data
- Add scheduled data fetching
- Implement caching
- Add unit tests with JUnit
- Add logging with SLF4J/Logback

## Common Commands Reference

```bash
# Clean previous builds
mvn clean

# Compile the code
mvn compile

# Package into JAR
mvn package

# Run the application
mvn exec:java

# Clean and package
mvn clean package

# Show dependency tree
mvn dependency:tree

# Check for updates
mvn versions:display-dependency-updates

# Run with debug output
mvn -X exec:java
```

## Troubleshooting

### Build Failures
- Ensure Java and Maven are installed correctly
- Check `JAVA_HOME` environment variable
- Try `mvn clean compile` to rebuild from scratch

### Runtime Errors
- Check internet connection for API requests
- Verify API endpoint is accessible
- Check write permissions for output directory

### Dependency Issues
- Delete `~/.m2/repository/` cache and rebuild
- Check Maven Central is accessible
- Verify dependency versions in pom.xml

## Learning Resources

### Java
- [Official Java Tutorials](https://docs.oracle.com/javase/tutorial/)
- [Java Documentation](https://docs.oracle.com/en/java/)

### Maven
- [Maven Getting Started](https://maven.apache.org/guides/getting-started/)
- [Maven in 5 Minutes](https://maven.apache.org/guides/getting-started/maven-in-five-minutes.html)

### Libraries
- [OkHttp Documentation](https://square.github.io/okhttp/)
- [Gson User Guide](https://github.com/google/gson/blob/master/UserGuide.md)

## Project Goals

This project is designed to teach:
1. How to set up and use Maven
2. How to structure a Java project with multiple classes
3. How to use third-party libraries
4. How to make HTTP requests
5. How to parse JSON data
6. How to perform file I/O
7. How to handle exceptions
8. How to organize code with packages

## Next Steps

After completing this project, you can:
1. Modify it to fetch different data
2. Add database integration (JDBC, JPA)
3. Create a web application (Spring Boot)
4. Add a user interface (JavaFX, Swing)
5. Build a REST API service
6. Learn about testing (JUnit, Mockito)
7. Explore other Java frameworks

## License

This is a learning project - feel free to use, modify, and distribute as needed.

## Acknowledgments

- [JSONPlaceholder](https://jsonplaceholder.typicode.com/) for providing a free API
- [Square's OkHttp](https://square.github.io/okhttp/) for the HTTP client
- [Google's Gson](https://github.com/google/gson) for JSON parsing
