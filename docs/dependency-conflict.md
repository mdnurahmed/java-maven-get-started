# Dependency Conflicts in Maven

## What Are Dependency Conflicts?

A dependency conflict occurs when your project includes multiple versions of the same library (artifact) through different dependency paths. This can cause:

- **Runtime errors**: ClassNotFoundException, NoSuchMethodError, NoClassDefFoundError
- **Compilation issues**: Incompatible method signatures
- **Unexpected behavior**: Different library versions have different implementations
- **Build warnings**: Maven alerts you to potential issues

## Understanding Transitive Dependencies

When you add a dependency to your pom.xml, Maven automatically downloads that dependency's dependencies (and their dependencies, and so on). This is called **transitive dependency resolution**.

### Example from Our Project

```
Our Project
└── okhttp:4.12.0 (we added this)
    ├── okio:3.6.0 (okhttp needs this)
    │   └── kotlin-stdlib-common:1.9.10 (okio needs this)
    └── kotlin-stdlib-jdk8:1.8.21 (okhttp needs this)
        └── kotlin-stdlib:1.8.21
```

**The Conflict**: We have two different Kotlin versions:
- Version 1.9.10 (from Okio)
- Version 1.8.21 (from OkHttp)

## Why This Happens

### 1. **Libraries Update at Different Rates**
- OkHttp 4.12.0 was built with Kotlin 1.8.21
- Okio 3.6.0 (a newer dependency) uses Kotlin 1.9.10
- They weren't updated simultaneously

### 2. **Different Development Teams**
- Even within the same organization (Square), libraries may use different Kotlin versions
- Each library has its own release cycle

### 3. **Backward Compatibility Assumptions**
- Library authors assume newer versions are backward compatible
- Usually true, but not always guaranteed

## How Maven Resolves Conflicts (Without Intervention)

Maven uses a "nearest wins" strategy:

### Version 1: Nearest Dependency Wins
```
A → B → C → library:2.0
A → library:1.0
```
Result: **library:1.0** (it's closer to A)

### Version 2: First Declaration Wins (same depth)
```
A → B → library:1.0
A → C → library:2.0
```
Result: Whichever dependency is declared first in pom.xml

**Problem**: This is non-deterministic and can lead to unexpected results!

## Identifying Conflicts in Our Project

### Command 1: View Dependency Tree
```bash
mvn dependency:tree
```

Output shows the conflict:
```
[INFO] com.example:json-reader:jar:1.0-SNAPSHOT
[INFO] +- com.squareup.okhttp3:okhttp:jar:4.12.0:compile
[INFO] |  +- com.squareup.okio:okio:jar:3.6.0:compile
[INFO] |  |  \- com.squareup.okio:okio-jvm:jar:3.6.0:compile
[INFO] |  |     \- org.jetbrains.kotlin:kotlin-stdlib-common:jar:1.9.10:compile
[INFO] |  \- org.jetbrains.kotlin:kotlin-stdlib-jdk8:jar:1.8.21:compile
[INFO] |     +- org.jetbrains.kotlin:kotlin-stdlib:jar:1.8.21:compile
```

### Command 2: Analyze Dependencies
```bash
mvn dependency:analyze
```

### Command 3: Check for Convergence Issues
```bash
mvn enforcer:enforce
```
(After adding the enforcer plugin - see solution below)

## The Solution: Dependency Management

We use Maven's `<dependencyManagement>` section to explicitly control versions.

### Step 1: Add Dependency Management

Add this to your pom.xml (before the `<dependencies>` section):

```xml
<dependencyManagement>
    <dependencies>
        <!-- Force Kotlin version to be consistent -->
        <dependency>
            <groupId>org.jetbrains.kotlin</groupId>
            <artifactId>kotlin-stdlib</artifactId>
            <version>1.9.10</version>
        </dependency>
        <dependency>
            <groupId>org.jetbrains.kotlin</groupId>
            <artifactId>kotlin-stdlib-common</artifactId>
            <version>1.9.10</version>
        </dependency>
        <dependency>
            <groupId>org.jetbrains.kotlin</groupId>
            <artifactId>kotlin-stdlib-jdk8</artifactId>
            <version>1.9.10</version>
        </dependency>
        <dependency>
            <groupId>org.jetbrains.kotlin</groupId>
            <artifactId>kotlin-stdlib-jdk7</artifactId>
            <version>1.9.10</version>
        </dependency>
    </dependencies>
</dependencyManagement>
```

### How Dependency Management Works

1. **Doesn't add dependencies** - just declares preferred versions
2. **Overrides transitive versions** - when multiple versions exist, this wins
3. **Centralized control** - one place to manage versions
4. **Inheritance** - child modules inherit these settings

### Why We Chose 1.9.10

- **Newest version wins**: Generally safer to use the newer version
- **Backward compatibility**: Kotlin maintains backward compatibility
- **Security and bug fixes**: Newer versions have more fixes
- **Already in use**: Okio already uses it successfully

## Advanced: Using Bill of Materials (BOM)

For large projects with many related dependencies, use a BOM:

```xml
<dependencyManagement>
    <dependencies>
        <!-- Import all OkHttp-related versions at once -->
        <dependency>
            <groupId>com.squareup.okhttp3</groupId>
            <artifactId>okhttp-bom</artifactId>
            <version>4.12.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

Benefits:
- All related library versions are consistent
- Maintained by library authors
- One version number to update

## Preventing Future Conflicts

### 1. Use the Enforcer Plugin

Add to your `<build><plugins>` section:

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-enforcer-plugin</artifactId>
    <version>3.4.1</version>
    <executions>
        <execution>
            <id>enforce</id>
            <goals>
                <goal>enforce</goal>
            </goals>
            <configuration>
                <rules>
                    <dependencyConvergence/>
                </rules>
            </configuration>
        </execution>
    </executions>
</plugin>
```

This will **fail the build** if there are version conflicts!

### 2. Regular Dependency Updates

Check for updates regularly:
```bash
mvn versions:display-dependency-updates
```

### 3. Exclude Unwanted Transitive Dependencies

If a specific version is problematic, exclude it:

```xml
<dependency>
    <groupId>com.squareup.okhttp3</groupId>
    <artifactId>okhttp</artifactId>
    <version>4.12.0</version>
    <exclusions>
        <exclusion>
            <groupId>org.jetbrains.kotlin</groupId>
            <artifactId>kotlin-stdlib-jdk8</artifactId>
        </exclusion>
    </exclusions>
</dependency>
```

Then add the correct version explicitly in `<dependencies>`.

## Verifying the Fix

After updating pom.xml:

```bash
# Clean and rebuild
mvn clean compile

# View dependency tree - should show consistent versions
mvn dependency:tree

# Look for kotlin in the output
mvn dependency:tree | grep kotlin
```

Expected output (all Kotlin 1.9.10):
```
[INFO] |  |  |  \- org.jetbrains.kotlin:kotlin-stdlib-common:jar:1.9.10:compile
[INFO] |  \- org.jetbrains.kotlin:kotlin-stdlib-jdk8:jar:1.9.10:compile
[INFO] |     +- org.jetbrains.kotlin:kotlin-stdlib:jar:1.9.10:compile
[INFO] |     \- org.jetbrains.kotlin:kotlin-stdlib-jdk7:jar:1.9.10:compile
```

## Common Dependency Conflict Scenarios

### Scenario 1: Logging Frameworks
```
Project uses both:
- slf4j-log4j12:1.7.x (Log4j 1.x)
- log4j-core:2.x.x (Log4j 2.x)
```
**Solution**: Choose one logging implementation, exclude others

### Scenario 2: JSON Libraries
```
Project uses:
- jackson-databind:2.13.0
- Another library that uses jackson-databind:2.15.0
```
**Solution**: Use dependencyManagement to enforce one version

### Scenario 3: Servlet API
```
- javax.servlet-api:3.1.0 (from one library)
- javax.servlet-api:4.0.0 (from another)
```
**Solution**: Use `<scope>provided</scope>` since container provides it

## Best Practices Summary

1. **Always use dependencyManagement** for multi-module projects
2. **Prefer newer versions** when resolving conflicts (unless there's a breaking change)
3. **Use BOMs** when available from library authors
4. **Add enforcer plugin** to catch conflicts early
5. **Document** why you chose specific versions
6. **Test thoroughly** after resolving conflicts
7. **Check dependency tree** regularly: `mvn dependency:tree`
8. **Update dependencies** in controlled manner, not all at once

## Troubleshooting

### Issue: ClassNotFoundException at Runtime

**Cause**: Wrong version was selected by Maven

**Solution**:
```bash
# Find which version is actually being used
mvn dependency:tree -Dverbose

# Look for conflicts
mvn dependency:tree -Dverbose | grep -A 5 "omitted for conflict"
```

### Issue: NoSuchMethodError at Runtime

**Cause**: Code compiled against one version, runs with another

**Solution**:
1. Check dependency tree
2. Add explicit version in dependencyManagement
3. Rebuild: `mvn clean compile`

### Issue: Multiple SLF4J Bindings Warning

**Cause**: Multiple logging implementations on classpath

**Solution**:
```xml
<exclusions>
    <exclusion>
        <groupId>org.slf4j</groupId>
        <artifactId>slf4j-log4j12</artifactId>
    </exclusion>
</exclusions>
```

## Resources

- [Maven Dependency Mechanism](https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism.html)
- [Maven Dependency Management](https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism.html#dependency-management)
- [Maven Enforcer Plugin](https://maven.apache.org/enforcer/maven-enforcer-plugin/)
- [Understanding Transitive Dependencies](https://maven.apache.org/guides/introduction/introduction-to-optional-and-excludes-dependencies.html)

## Conclusion

Dependency conflicts are common in Maven projects but are manageable with:
- Understanding of how Maven resolves dependencies
- Proper use of `<dependencyManagement>`
- Regular monitoring with `mvn dependency:tree`
- Automated checks with enforcer plugin

The key is to be **explicit** rather than relying on Maven's automatic resolution!
