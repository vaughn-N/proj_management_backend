# Troubleshooting Guide - Project Management API

This guide covers common issues and their solutions.

## Table of Contents

1. [Installation Issues](#installation-issues)
2. [Database Issues](#database-issues)
3. [Build Issues](#build-issues)
4. [Runtime Issues](#runtime-issues)
5. [API Request Issues](#api-request-issues)
6. [Security/Authentication Issues](#securityauthentication-issues)
7. [Performance Issues](#performance-issues)
8. [Docker Issues](#docker-issues)

---

## Installation Issues

### Issue: Java command not found

**Error**: `java: command not found` or `'java' is not recognized as an internal or external command`

**Cause**: Java is not installed or not in PATH

**Solution**:
1. Download Java 21 JDK from https://www.oracle.com/java/technologies/downloads/#java21
2. Install following the installer instructions
3. Add Java to PATH:
   - **Windows**: Add `C:\Program Files\Java\jdk-21\bin` to System PATH
   - **Unix/Mac**: Add `export PATH="/Library/Java/JavaVirtualMachines/jdk-21.jdk/Contents/Home/bin:$PATH"` to `.bashrc` or `.zshrc`
4. Restart terminal and verify: `java -version`

**Verification**:
```bash
java -version
javac -version
```

---

### Issue: Maven command not found

**Error**: `mvn: command not found` or `'mvn' is not recognized as an internal or external command`

**Cause**: Maven is not installed or not in PATH

**Solution**:
1. Download Maven 3.8+ from https://maven.apache.org/download.cgi
2. Extract to a directory (e.g., `C:\maven` or `/opt/maven`)
3. Add to PATH:
   - **Windows**: Add `C:\maven\bin` to System PATH
   - **Unix/Mac**: Add `export PATH="/opt/maven/bin:$PATH"` to `.bashrc` or `.zshrc`
4. Restart terminal and verify: `mvn -version`

**Alternative - Use Maven Wrapper**:
```bash
# Unix/Mac
./mvnw -version
./mvnw clean install

# Windows
mvnw -version
mvnw clean install
```

**Verification**:
```bash
mvn -version
# Or
./mvnw -version
```

---

## Database Issues

### Issue: PostgreSQL connection refused

**Error**: 
```
org.postgresql.util.PSQLException: Connection to localhost:5432 refused
org.springframework.boot.autoconfigure.jdbc.DataSourceProperties$DataSourceBeanCreationException: Failed to determine a suitable driver class
```

**Cause**: PostgreSQL is not running or connection details are wrong

**Solution**:

**Option 1: Start PostgreSQL with Docker Compose**
```bash
docker-compose up -d postgres
```

Verify:
```bash
docker-compose ps
# postgres should show as "Up"
```

**Option 2: Start local PostgreSQL**

- **Windows**: Start PostgreSQL service or run from `Program Files\PostgreSQL\15\bin\pg_ctl`
- **Mac**: `brew services start postgresql` or use PostgreSQL.app
- **Linux**: `sudo systemctl start postgresql`

Verify connection:
```bash
psql -U postgres -h localhost -c "SELECT 1"
```

**Option 3: Check connection string in `application.yml`**
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/project_management
    username: postgres
    password: postgres
```

Verify values match your PostgreSQL installation.

---

### Issue: Database doesn't exist

**Error**: 
```
ERROR: database "project_management" does not exist
FATAL: database "project_management" does not exist
```

**Cause**: Database was not created

**Solution**:

**Using psql**:
```bash
psql -U postgres -h localhost
```

Then in psql:
```sql
CREATE DATABASE project_management;
\l  -- List databases to verify
\q  -- Quit
```

**Using createdb command**:
```bash
createdb -U postgres -h localhost project_management
```

**Verify**:
```bash
psql -U postgres -h localhost -d project_management -c "SELECT 1"
```

---

### Issue: Roles table is empty / "USER role not found"

**Error**:
```
java.lang.RuntimeException: Role not found: USER
org.springframework.dao.EmptyResultDataAccessException: Incorrect result size
```

**Cause**: Default roles were not seeded in database

**Solution**:

Execute the role initialization script:
```bash
psql -U postgres -h localhost -d project_management -f src/main/resources/init-roles.sql
```

**Verify**:
```bash
psql -U postgres -h localhost -d project_management -c "SELECT * FROM roles"
```

Expected output:
```
                  id                  |    name     | description | is_active
--------------------------------------+-------------+-------------+-----------
 12345678-1234-5678-1234-567812345678 | USER        | ...         | t
 87654321-8765-4321-8765-432187654321 | ADMIN       | ...         | t
```

---

### Issue: Redis connection refused

**Error**:
```
org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory - Unable to connect to Redis
io.lettuce.core.RedisConnectionException: Unable to connect to Redis
```

**Cause**: Redis is not running or connection details are wrong

**Solution**:

**Option 1: Start Redis with Docker Compose**
```bash
docker-compose up -d redis
```

Verify:
```bash
docker-compose ps
# redis should show as "Up"
```

**Option 2: Start local Redis**

- **Windows**: Download from https://github.com/microsoftarchive/redis/releases
- **Mac**: `brew install redis` then `brew services start redis`
- **Linux**: `sudo apt-get install redis-server` then `sudo systemctl start redis-server`

Verify:
```bash
redis-cli ping
# Should return "PONG"
```

**Option 3: Check connection string in `application.yml`**
```yaml
spring:
  redis:
    host: localhost
    port: 6379
```

---

## Build Issues

### Issue: Maven compilation fails

**Error**: 
```
[ERROR] BUILD FAILURE
[ERROR] The following artifacts could not be resolved: ...
[ERROR] Failed to execute goal on project project-management-api
```

**Cause**: Missing dependencies, proxy issues, or corrupted local repository

**Solution**:

1. **Clear Maven cache and retry**:
```bash
mvn clean install
```

2. **Force update dependencies**:
```bash
mvn clean install -U
```

3. **Check network/proxy settings**:

   Edit `~/.m2/settings.xml`:
   ```xml
   <proxy>
     <id>httpProxy</id>
     <active>true</active>
     <protocol>http</protocol>
     <host>proxy.example.com</host>
     <port>8080</port>
   </proxy>
   ```

4. **Use different Maven repository**:

   Edit `pom.xml` to add repository:
   ```xml
   <repositories>
     <repository>
       <id>central</id>
       <url>https://repo1.maven.org/maven2</url>
     </repository>
   </repositories>
   ```

5. **Check Java version**:
```bash
java -version
# Should be Java 21
```

---

### Issue: Package org.springframework does not exist

**Error**:
```
[ERROR] package org.springframework.boot does not exist
[ERROR] cannot find symbol class SpringBootApplication
```

**Cause**: Spring Boot dependencies not downloaded

**Solution**:

1. Verify Maven downloaded dependencies:
```bash
mvn dependency:tree | grep spring-boot
```

2. Force download all dependencies:
```bash
mvn dependency:resolve
mvn clean install -DdownloadSources=true -DdownloadJavadocs=true
```

3. Clear IDE cache:
   - **IntelliJ**: File → Invalidate Caches → Restart
   - **VS Code**: Delete `.vscode` folder
   - **Eclipse**: Project → Clean

---

## Runtime Issues

### Issue: Application fails to start

**Error**:
```
Application failed to start with exception:
org.springframework.beans.factory.BeanCreationException
org.springframework.beans.factory.CannotLoadBeanClassException
```

**Cause**: Missing configuration, bean creation failure, or initialization error

**Solution**:

1. **Check application.yml is valid**:
```bash
# Ensure no syntax errors (YAML is whitespace-sensitive)
cat src/main/resources/application.yml
```

2. **Check logs for specific error**:
```
Look for "Caused by:" messages in console output
Scroll up to find the root cause
```

3. **Verify all required beans are configured**:
```
Check for @Bean annotations in @Configuration classes
Ensure JwtTokenProvider, EntityMapper, and SecurityConfig are created
```

4. **Common solutions**:
   - Ensure `jwt.secret` is set in `application.yml`
   - Ensure `spring.datasource.url` points to valid database
   - Ensure `spring.redis.host` points to running Redis instance

---

### Issue: "No qualifying bean of type X"

**Error**:
```
No qualifying bean of type 'com.projectmanagement.mapper.EntityMapper' available
NoSuchBeanDefinitionException: No qualifying bean of type
```

**Cause**: Spring didn't create the bean, likely due to missing @Mapper or configuration

**Solution**:

1. **Verify EntityMapper has @Mapper annotation**:
```java
@Mapper(componentModel = "spring")
public interface EntityMapper { ... }
```

2. **Verify configuration has @Bean method** (if using not using @Mapper):
```java
@Configuration
public class MapperConfig {
    @Bean
    public EntityMapper entityMapper() {
        return Mappers.getMapper(EntityMapper.class);
    }
}
```

3. **Rebuild project**:
```bash
mvn clean compile
mvn clean install
```

---

### Issue: Port already in use

**Error**:
```
Caused by: java.net.BindException: Address already in use
Failed to start ContextHandler
Web server failed to start. Port 8080 was already in use.
```

**Cause**: Another application is using port 8080

**Solution**:

**Option 1: Change port in application.yml**
```yaml
server:
  port: 8081  # Change to available port
```

**Option 2: Kill process using port**

- **Windows**:
```powershell
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

- **Unix/Mac**:
```bash
lsof -ti:8080 | xargs kill -9
```

**Option 3: Find and stop other services**
```bash
# Check what's running
docker-compose ps
docker ps

# Stop conflicting containers
docker stop <container-name>
```

---

## API Request Issues

### Issue: 404 Not Found on valid endpoint

**Error**: 
```
HTTP 404
{"timestamp": "...", "status": 404, "error": "Not Found", "path": "/api/v1/teams"}
```

**Cause**: Endpoint doesn't exist, wrong path, or server not started

**Solution**:

1. **Verify server is running**:
```bash
curl http://localhost:8080/api/v1/auth/health
# Should return: {"success": true, "message": "OK"}
```

2. **Check endpoint path in URL**:
   - Ensure it matches controller mapping
   - Check for typos (case-sensitive)
   - Include `/api` prefix (context path)
   - Correct format: `/api/v1/resources`

3. **Verify controller exists and is compiled**:
```bash
# Check if class file exists
find . -name "*Controller.class" | grep -i team

# Rebuild if missing
mvn clean compile
```

4. **Check controller mapping**:
```java
@RestController
@RequestMapping("/v1/teams")  // Must match your URL
public class TeamController { ... }
```

---

### Issue: 401 Unauthorized on authenticated endpoints

**Error**:
```
HTTP 401 Unauthorized
{"success": false, "message": "Unauthorized", "errors": ["Missing or invalid JWT token"]}
```

**Cause**: JWT token missing, invalid, or expired

**Solution**:

1. **Include Authorization header**:
```bash
curl -H "Authorization: Bearer <YOUR_TOKEN>" \
     http://localhost:8080/api/v1/teams
```

2. **Get valid token from login**:
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "user@example.com", "password": "password"}'
```

3. **Check token format**: Must be `Bearer <token>` with space

4. **Check token expiration**:
   - Default: 24 hours
   - After 24 hours, login again to get new token

5. **Verify JWT secret in application.yml**:
```yaml
jwt:
  secret: your-secret-key  # Must be same for both generation and validation
  expiration: 86400000
```

---

### Issue: 400 Bad Request

**Error**:
```
HTTP 400 Bad Request
{"success": false, "message": "Bad Request", "errors": ["...validation error..."]}
```

**Cause**: Invalid request body, missing required fields, or validation failure

**Solution**:

1. **Check request body format** (must be valid JSON):
```bash
# Bad: Missing quotes on keys
{"name": "Team"}

# Good: Proper JSON
{"name": "Team"}
```

2. **Verify required fields**:
   - Check DTO @NotNull/@NotBlank annotations
   - Provide all required fields

3. **Check data types** (strings as strings, numbers as numbers):
```json
{
  "name": "Team A",         // string
  "storyPoints": 5,         // number (not "5")
  "isActive": true,         // boolean (not "true")
  "dueDate": "2024-12-31"  // ISO format string for dates
}
```

4. **Check field names match DTO**:
```java
@JsonProperty("team_id")  // API uses snake_case
private UUID teamId;      // Java uses camelCase
```

---

### Issue: 409 Conflict / Duplicate Resource

**Error**:
```
HTTP 409 Conflict
{"success": false, "message": "Email already exists", "errors": ["Duplicate resource"]}
```

**Cause**: Trying to create resource with duplicate unique field

**Solution**:

1. **For email duplicates**: Use different email address
2. **For project key duplicates**: Use unique project key
3. **For team name duplicates**: Use unique team name

Check what's unique in entity:
```java
@Column(unique = true)
private String email;

@Column(unique = true) 
private String key;

@Column(unique = true)
private String name;
```

---

## Security/Authentication Issues

### Issue: JWT token is invalid or expired

**Error**:
```
Invalid JWT signature
JWT expired
jwt malformed
```

**Cause**: Token corrupted, secret changed, or expired

**Solution**:

1. **Get fresh token**:
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "user@example.com", "password": "password"}'
```

2. **Check token hasn't been modified**:
   - Use token exactly as returned from login
   - Don't edit the token string

3. **Check JWT secret matches**:
   - Same secret for token creation and validation
   - If changed, all existing tokens become invalid

4. **Check server time**:
   - Token expiration is based on server time
   - Ensure server has correct system time

---

### Issue: Cannot login / Incorrect credentials

**Error**:
```
HTTP 401 Unauthorized
{"success": false, "message": "Invalid email or password"}
```

**Cause**: Wrong email/password or user doesn't exist

**Solution**:

1. **Verify user exists**:
```bash
# Register if needed
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "name": "Test User",
    "password": "Password123"
  }'
```

2. **Check email and password exactly**:
   - Email is case-insensitive but verify it matches registered email
   - Password is case-sensitive

3. **Verify user is active**:
```bash
# In database
SELECT email, is_active FROM users WHERE email = 'test@example.com';
# Should show is_active = true
```

---

## Performance Issues

### Issue: Slow response times

**Cause**: Database queries inefficient, missing indexes, or resource constraints

**Solution**:

1. **Check database performance**:
```sql
-- In PostgreSQL
EXPLAIN ANALYZE SELECT * FROM tickets WHERE project_id = 'xxx';
-- Look for sequential scans that should use indexes
```

2. **Create missing indexes**:
```sql
CREATE INDEX idx_tickets_project_id ON tickets(project_id);
CREATE INDEX idx_tickets_assigned_to ON tickets(assigned_to_id);
CREATE INDEX idx_users_email ON users(email);
```

3. **Enable query logging**:
```yaml
spring:
  jpa:
    properties:
      hibernate:
        generate_statistics: true
    show-sql: true
    format_sql: true
```

4. **Check resource usage**:
```bash
# CPU and memory
top  # Unix/Mac
tasklist  # Windows
docker stats  # For Docker containers
```

---

### Issue: Memory errors / OutOfMemoryError

**Error**:
```
java.lang.OutOfMemoryError: Java heap space
```

**Cause**: Application needs more memory

**Solution**:

1. **Increase JVM heap size**:
```bash
# When running with Maven
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xmx2g"

# When running JAR
java -Xmx2g -Xms1g -jar target/project-management-api-1.0.0.jar
```

2. **Optimize queries** (see Performance Issues above)

3. **Check for memory leaks**:
```bash
# Enable heap dump on error
java -XX:+HeapDumpOnOutOfMemoryError \
     -XX:HeapDumpPath=/tmp/heapdump.hprof \
     -jar target/project-management-api-1.0.0.jar
```

---

## Docker Issues

### Issue: Docker Compose fails to start

**Error**:
```
ERROR: error executing external program
ERROR: Unable to start service postgres
error response from daemon
```

**Solution**:

1. **Verify Docker is running**:
```bash
docker --version
docker ps
```

2. **Check port conflicts**:
```bash
# PostgreSQL uses 5432
# Redis uses 6379
lsof -ti:5432
lsof -ti:6379
```

3. **Remove old containers** (if they exist):
```bash
docker-compose down
docker-compose rm
```

4. **Rebuild containers**:
```bash
docker-compose up --build -d
```

5. **Check logs**:
```bash
docker-compose logs postgres
docker-compose logs redis
```

---

### Issue: Docker database data not persisting

**Solution**:

1. **Check volumes in docker-compose.yml**:
```yaml
services:
  postgres:
    volumes:
      - postgres_data:/var/lib/postgresql/data

volumes:
  postgres_data:
```

2. **Check volume exists**:
```bash
docker volume ls | grep postgres_data
```

3. **Recreate volumes** (WARNING: deletes data):
```bash
docker-compose down -v  # -v removes volumes
docker-compose up -d
```

---

## Getting Help

If you're still having issues:

1. **Check logs in detail**:
   - Full error stack trace
   - "Caused by:" messages
   - Timestamps

2. **Verify prerequisites**:
   - Java 21 installed: `java -version`
   - Maven installed: `mvn -version`
   - PostgreSQL running: `psql -U postgres -c "SELECT 1"`
   - Redis running: `redis-cli ping`

3. **Test basic connectivity**:
```bash
# Health check
curl http://localhost:8080/api/v1/auth/health

# Database connection
psql -U postgres -h localhost -d project_management -c "SELECT 1"

# Redis connection
redis-cli ping
```

4. **Isolate the issue**:
   - Can you start the application?
   - Can you connect to database?
   - Can you authenticate?
   - Is the specific endpoint the issue?

5. **Common quick fixes**:
   - Restart the application
   - Clear Maven cache: `mvn clean`
   - Clear IDE cache
   - Restart Docker: `docker-compose restart`
   - Check that all ports are available
   - Verify all configuration values

---

**Last Updated**: 2024  
**Version**: 1.0.0  
