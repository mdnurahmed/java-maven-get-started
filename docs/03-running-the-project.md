# Tutorial 3: Running and Testing the Project

## Prerequisites

Before running the project, ensure you have:
1. **Java Development Kit (JDK) 11 or higher** installed
2. **Maven 3.6+** installed
3. **Internet connection** (to download dependencies and fetch API data)

### Verify Installations

```bash
# Check Java version
java -version
# Should show: java version "11" or higher

# Check Maven version
mvn -version
# Should show: Apache Maven 3.6.x or higher
```

## Step-by-Step: Running Your First Build

### Step 1: Navigate to Project Directory

```bash
cd /home/nur/Documents/java-start
```

### Step 2: Download Dependencies

Maven needs to download the dependencies (OkHttp, Gson) first:

```bash
mvn dependency:resolve
```

What happens:
1. Maven reads `pom.xml`
2. Downloads each dependency from Maven Central
3. Stores them in `~/.m2/repository/`
4. Creates a local cache for faster future builds

### Step 3: Compile the Project

```bash
mvn compile
```

What happens:
1. Maven compiles all `.java` files in `src/main/java/`
2. Creates `.class` files in `target/classes/`
3. Checks for compilation errors

Expected output:
```
[INFO] Compiling 7 source files to target/classes
[INFO] BUILD SUCCESS
```

### Step 4: Run the Application

**Method 1: Using Maven Exec Plugin** (Recommended for development)

```bash
mvn exec:java
```

This uses the configuration in pom.xml:
```xml
<plugin>
    <groupId>org.codehaus.mojo</groupId>
    <artifactId>exec-maven-plugin</artifactId>
    <configuration>
        <mainClass>com.example.jsonreader.Main</mainClass>
    </configuration>
</plugin>
```

**Method 2: Build and Run JAR**

```bash
# Build the JAR with dependencies
mvn clean package

# Run the JAR
java -jar target/json-reader-1.0-SNAPSHOT.jar
```

**Method 3: Run with Java Command** (For learning)

```bash
# Compile first
mvn compile

# Run with classpath
java -cp target/classes:~/.m2/repository/com/squareup/okhttp3/okhttp/4.12.0/okhttp-4.12.0.jar:~/.m2/repository/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar:... com.example.jsonreader.Main
```

(This is tedious - that's why we use Maven!)

## Understanding the Output

When you run the application, you should see:

```
=== JSON Reader Application ===
Starting application...

[1/4] Fetching data from API...
Successfully fetched data from: https://jsonplaceholder.typicode.com/users
Response size: 5645 characters

[2/4] Parsing JSON data...
Successfully parsed 10 users

[3/4] Sample data from first user:
  - Name: Leanne Graham
  - Email: Sincere@april.biz
  - City: Gwenborough
  - Company: Romaguera-Crona

[4/4] Writing data to file...
Successfully wrote data to: /home/nur/Documents/java-start/output/users_20240115_143022.json
Created summary file: /home/nur/Documents/java-start/output/users_summary.txt

=== Application completed successfully! ===
```

## Examining the Output Files

### 1. JSON Output File

Location: `output/users_YYYYMMDD_HHMMSS.json`

This file contains the formatted JSON data from the API:

```json
[
  {
    "id": 1,
    "name": "Leanne Graham",
    "username": "Bret",
    "email": "Sincere@april.biz",
    "address": {
      "street": "Kulas Light",
      "suite": "Apt. 556",
      "city": "Gwenborough",
      "zipcode": "92998-3874",
      "geo": {
        "lat": "-37.3159",
        "lng": "81.1496"
      }
    },
    ...
  },
  ...
]
```

### 2. Summary Text File

Location: `output/users_summary.txt`

Human-readable summary:

```
USER SUMMARY REPORT
===================

Total Users: 10

1. Leanne Graham
   Email: Sincere@april.biz
   Phone: 1-770-736-8031 x56442
   City: Gwenborough
   Company: Romaguera-Crona

...
```

## Maven Build Lifecycle Deep Dive

### Clean Lifecycle

```bash
mvn clean
```
Deletes the `target/` directory (removes all build artifacts).

### Default Lifecycle

Commands execute all previous phases automatically:

```bash
mvn validate   # Validates project structure
mvn compile    # validate + compile
mvn test       # validate + compile + test
mvn package    # ... + package
mvn verify     # ... + verify
mvn install    # ... + install to local repo
mvn deploy     # ... + deploy to remote repo
```

### Common Combinations

```bash
# Clean build
mvn clean compile

# Clean and package
mvn clean package

# Clean, package, and skip tests
mvn clean package -DskipTests

# Run with specific profile
mvn clean install -P production
```

## Debugging and Troubleshooting

### Enable Debug Output

```bash
mvn -X exec:java
```

Shows detailed information about:
- Dependency resolution
- Plugin execution
- Classpath construction

### Verbose Output

```bash
mvn -e exec:java
```

Shows full stack traces for errors.

### Check Dependency Tree

```bash
mvn dependency:tree
```

Output:
```
[INFO] com.example:json-reader:jar:1.0-SNAPSHOT
[INFO] +- com.squareup.okhttp3:okhttp:jar:4.12.0:compile
[INFO] |  +- com.squareup.okio:okio:jar:3.6.0:compile
[INFO] |  |  \- org.jetbrains.kotlin:kotlin-stdlib:jar:1.9.10:compile
[INFO] +- com.google.code.gson:gson:jar:2.10.1:compile
```

This shows all dependencies and their transitive dependencies.

### Common Issues and Solutions

#### 1. "JAVA_HOME not set"

```bash
# Linux/Mac
export JAVA_HOME=/path/to/jdk
export PATH=$JAVA_HOME/bin:$PATH

# Windows
set JAVA_HOME=C:\Program Files\Java\jdk-11
set PATH=%JAVA_HOME%\bin;%PATH%
```

#### 2. "Failed to execute goal" - Compilation Error

Check the error message for:
- Syntax errors in Java code
- Missing imports
- Type mismatches

Fix the code and run `mvn compile` again.

#### 3. "Connection refused" or "UnknownHostException"

- Check internet connection
- Verify the API URL is correct
- Check firewall settings

#### 4. "ClassNotFoundException"

The main class path might be wrong. Verify in pom.xml:
```xml
<mainClass>com.example.jsonreader.Main</mainClass>
```

#### 5. Dependency Download Failures

```bash
# Clear local repository cache
rm -rf ~/.m2/repository/com/squareup/okhttp3
rm -rf ~/.m2/repository/com/google/code/gson

# Re-download
mvn dependency:resolve
```

## Modifying and Experimenting

### Change the API Endpoint

In `ApiService.java`, modify:

```java
private static final String BASE_URL = "https://jsonplaceholder.typicode.com";

public String fetchPosts() throws IOException {
    String url = BASE_URL + "/posts";  // Different endpoint
    return makeGetRequest(url);
}
```

Try different endpoints:
- `/posts` - Blog posts
- `/comments` - Comments
- `/albums` - Photo albums
- `/photos` - Photos
- `/todos` - Todo items

### Add More User Information

Modify `Main.java` to display more fields:

```java
System.out.println("  - Website: " + firstUser.getWebsite());
System.out.println("  - Phone: " + firstUser.getPhone());
System.out.println("  - Company Catchphrase: " +
    firstUser.getCompany().getCatchPhrase());
```

### Write to Different File Formats

Add a method to write CSV:

```java
private static String createCsvFile(List<User> users, FileWriter fileWriter)
        throws IOException {
    StringBuilder csv = new StringBuilder();
    csv.append("ID,Name,Email,City,Company\n");

    for (User user : users) {
        csv.append(user.getId()).append(",")
           .append(user.getName()).append(",")
           .append(user.getEmail()).append(",")
           .append(user.getAddress().getCity()).append(",")
           .append(user.getCompany().getName()).append("\n");
    }

    return fileWriter.writeToFile(csv.toString(), "users.csv");
}
```

## Performance Profiling

### Measure Execution Time

Add timing code:

```java
long startTime = System.currentTimeMillis();

// Your code here

long endTime = System.currentTimeMillis();
System.out.println("Execution time: " + (endTime - startTime) + " ms");
```

### Memory Usage

```java
Runtime runtime = Runtime.getRuntime();
long memoryBefore = runtime.totalMemory() - runtime.freeMemory();

// Your code here

long memoryAfter = runtime.totalMemory() - runtime.freeMemory();
System.out.println("Memory used: " +
    (memoryAfter - memoryBefore) / 1024 + " KB");
```

## Testing the Application

### Manual Testing Checklist

- [ ] Application starts without errors
- [ ] Connects to API successfully
- [ ] Downloads JSON data
- [ ] Parses JSON correctly
- [ ] Creates output directory
- [ ] Writes JSON file with timestamp
- [ ] Writes summary text file
- [ ] Files contain correct data
- [ ] Application closes cleanly

### What to Test When Making Changes

1. **After modifying models**: Check JSON parsing still works
2. **After changing API endpoint**: Verify new data structure matches models
3. **After file operations**: Check files are created with correct content
4. **After adding dependencies**: Run `mvn clean compile`

## Building for Distribution

### Create Executable JAR

```bash
mvn clean package
```

This creates: `target/json-reader-1.0-SNAPSHOT.jar`

### Running the JAR Anywhere

```bash
# Copy JAR to any location
cp target/json-reader-1.0-SNAPSHOT.jar ~/

# Run from anywhere
cd ~
java -jar json-reader-1.0-SNAPSHOT.jar
```

The output files will be created relative to where you run the JAR.

## Next Steps for Learning

### 1. Add Error Handling
- Handle network timeouts gracefully
- Validate JSON structure before parsing
- Provide user-friendly error messages

### 2. Add Configuration
- Read API URL from properties file
- Make output directory configurable
- Add command-line arguments

### 3. Add Logging
- Replace `System.out.println` with proper logging (SLF4J, Logback)
- Log to files
- Different log levels (DEBUG, INFO, ERROR)

### 4. Add Unit Tests
- Test JSON parsing with sample data
- Mock API responses
- Test file writing

### 5. Add More Features
- Fetch multiple endpoints
- Filter and transform data
- Schedule periodic data fetching
- Add a REST API to serve the data

## Useful Maven Commands Reference

```bash
# Display project information
mvn help:describe -Dplugin=compiler

# List all plugins
mvn help:describe -Dplugin=help

# Show effective POM (with all inherited settings)
mvn help:effective-pom

# Show active profiles
mvn help:active-profiles

# Check for plugin updates
mvn versions:display-plugin-updates

# Check for dependency updates
mvn versions:display-dependency-updates

# Generate project site documentation
mvn site

# Run a specific main class
mvn exec:java -Dexec.mainClass="com.example.OtherClass"
```

## Conclusion

Congratulations! You now know how to:
- Build a Maven project
- Manage dependencies
- Run Java applications
- Debug and troubleshoot
- Examine output and results

Keep experimenting and building! Maven makes it easy to add new libraries and features to your projects.
