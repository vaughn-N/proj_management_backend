# Development Setup Checklist

Use this checklist to verify your development environment is properly configured before starting work on the Project Management API.

## Pre-Setup (Before Installation)

- [ ] Have administrator access to your computer
- [ ] Have stable internet connection (for downloading dependencies)
- [ ] Have at least 5GB free disk space
- [ ] Have a code editor (VS Code, IntelliJ IDEA, Eclipse) installed

## Java Installation

- [ ] Java 21 JDK downloaded and installed
  - [ ] From: https://www.oracle.com/java/technologies/downloads/#java21
  - [ ] Or OpenJDK: https://jdk.java.net/21/
- [ ] Java added to system PATH
- [ ] `java -version` returns Java 21
- [ ] `javac -version` returns Java 21

**Command to verify**:
```bash
java -version
javac -version
```

## Maven Installation

- [ ] Maven 3.8+ downloaded and installed
  - [ ] From: https://maven.apache.org/download.cgi
- [ ] Maven added to system PATH
- [ ] `mvn -version` returns 3.8.x or later

**Command to verify**:
```bash
mvn -version
```

**Alternative**: Maven Wrapper included with project
```bash
./mvnw -version    # Unix/Mac
mvnw -version      # Windows
```

## Git Installation (Optional but Recommended)

- [ ] Git installed
  - [ ] From: https://git-scm.com/downloads
- [ ] Git added to system PATH
- [ ] `git --version` returns a version number
- [ ] Git user configured:
  ```bash
  git config --global user.name "Your Name"
  git config --global user.email "your.email@example.com"
  ```

**Command to verify**:
```bash
git --version
git config --global user.name
```

## Docker Installation (Recommended)

- [ ] Docker installed
  - [ ] From: https://www.docker.com/products/docker-desktop
- [ ] Docker added to system PATH
- [ ] `docker --version` returns a version number
- [ ] Docker daemon is running
- [ ] `docker ps` executes without errors
- [ ] Docker Compose installed (comes with Docker Desktop)
- [ ] `docker-compose --version` returns a version number

**Commands to verify**:
```bash
docker --version
docker ps
docker-compose --version
```

## Database - PostgreSQL

Choose **ONE** option:

### Option A: Using Docker Compose (Recommended)

- [ ] Docker and Docker Compose installed and running (see Docker Installation above)
- [ ] `docker-compose` file is in project root
- [ ] Run: `docker-compose up -d postgres`
- [ ] Verify: `docker-compose ps` shows postgres as "Up"
- [ ] Test connection: `docker-compose exec postgres psql -U postgres -c "SELECT 1"`

### Option B: Local PostgreSQL Installation

- [ ] PostgreSQL 15+ installed
  - [ ] From: https://www.postgresql.org/download/
- [ ] PostgreSQL added to system PATH
- [ ] PostgreSQL service is running
- [ ] `psql --version` returns version 15 or later
- [ ] Can connect: `psql -U postgres -h localhost -c "SELECT 1"`

**Command to verify**:
```bash
psql --version
psql -U postgres -h localhost -c "SELECT 1"
```

## Database Setup

- [ ] Database `project_management` created
  ```bash
  createdb -U postgres -h localhost project_management
  ```
  OR in psql:
  ```sql
  CREATE DATABASE project_management;
  ```

- [ ] Verify database exists:
  ```bash
  psql -U postgres -h localhost -d project_management -c "SELECT 1"
  ```

- [ ] Role seeding script executed:
  ```bash
  psql -U postgres -h localhost -d project_management -f src/main/resources/init-roles.sql
  ```

- [ ] Verify roles were created:
  ```bash
  psql -U postgres -h localhost -d project_management -c "SELECT name FROM roles;"
  ```
  Expected output: USER, ADMIN, TEAM_LEAD, PROJECT_MANAGER

## Redis (For Caching)

Choose **ONE** option:

### Option A: Using Docker Compose (Recommended)

- [ ] Docker and Docker Compose installed and running
- [ ] Run: `docker-compose up -d redis`
- [ ] Verify: `docker-compose ps` shows redis as "Up"
- [ ] Test connection: `docker-compose exec redis redis-cli ping`
  Expected: PONG

### Option B: Local Redis Installation

- [ ] Redis 7+ installed
  - [ ] Windows: https://github.com/microsoftarchive/redis/releases
  - [ ] Mac: `brew install redis`
  - [ ] Linux: `sudo apt-get install redis-server`
- [ ] Redis service is running
- [ ] Can connect: `redis-cli ping`
  Expected: PONG

**Command to verify**:
```bash
redis-cli ping
# Should return: PONG
```

## Project Setup

- [ ] Project cloned or downloaded to workspace
  ```bash
  git clone <repo-url> project_management_backend
  cd project_management_backend
  ```

- [ ] Project structure verified:
  ```
  ├── src/
  │   ├── main/java/com/projectmanagement/
  │   ├── main/resources/
  │   │   ├── application.yml
  │   │   └── init-roles.sql
  │   └── test/
  ├── pom.xml
  ├── docker-compose.yml
  ├── README.md
  ├── QUICK_START.md
  └── TROUBLESHOOTING.md
  ```

- [ ] `pom.xml` exists and is valid XML

- [ ] `application.yml` configured with correct values:
  ```yaml
  spring:
    datasource:
      url: jdbc:postgresql://localhost:5432/project_management
      username: postgres
      password: postgres  # Change if different
    redis:
      host: localhost
      port: 6379
  jwt:
    secret: your-secret-key-here  # Change this in production
    expiration: 86400000
  ```

## Maven Dependencies

- [ ] All dependencies download successfully:
  ```bash
  mvn clean install
  ```

- [ ] Build completes with "BUILD SUCCESS"

- [ ] No compilation errors reported

- [ ] JAR file created:
  ```bash
  # Should exist: target/project-management-api-1.0.0.jar
  ls target/project-management-api-1.0.0.jar
  ```

## Application Runtime

- [ ] Application starts successfully:
  ```bash
  mvn spring-boot:run
  ```

- [ ] Console shows no errors
- [ ] Console shows "Application started successfully"
- [ ] Server listens on port 8080

- [ ] Health check passes:
  ```bash
  curl http://localhost:8080/api/v1/auth/health
  # Should return: {"success": true, "message": "OK"}
  ```

## API Testing

- [ ] Postman installed (optional)
  - [ ] From: https://www.postman.com/downloads/

- [ ] Postman collection imported:
  - [ ] File: `Project_Management_API.postman_collection.json`

- [ ] Can register new user:
  ```bash
  curl -X POST http://localhost:8080/api/v1/auth/register \
    -H "Content-Type: application/json" \
    -d '{
      "email": "test@example.com",
      "name": "Test User",
      "password": "TestPassword123"
    }'
  ```
  Expected: 201 Created with JWT token

- [ ] Can login:
  ```bash
  curl -X POST http://localhost:8080/api/v1/auth/login \
    -H "Content-Type: application/json" \
    -d '{
      "email": "test@example.com",
      "password": "TestPassword123"
    }'
  ```
  Expected: 200 OK with JWT token

- [ ] Can create team with token:
  ```bash
  curl -X POST http://localhost:8080/api/v1/teams \
    -H "Content-Type: application/json" \
    -H "Authorization: Bearer <TOKEN_HERE>" \
    -d '{
      "name": "Test Team",
      "description": "A test team"
    }'
  ```
  Expected: 201 Created with team data

## Development Tools

### IDE Setup

**IntelliJ IDEA**:
- [ ] Installed
- [ ] JDK 21 configured in Project Settings
- [ ] Maven configured in settings
- [ ] Project opened and indexed

**VS Code**:
- [ ] Installed
- [ ] Java Extension Pack installed
- [ ] Spring Boot Extension Pack installed
- [ ] Debugger installed (Debugger for Java)

**Eclipse**:
- [ ] Installed
- [ ] JDK 21 configured in Eclipse
- [ ] Maven plugin installed

### Command Line Tools

- [ ] Terminal/PowerShell accessible
- [ ] Can navigate to project directory
- [ ] Maven and Java commands work from terminal

## Configuration Files

- [ ] `.env.example` reviewed for environment variables
- [ ] `.gitignore` configured properly
- [ ] `.gitignore` includes: target/, .idea/, .vscode/, *.class, *.log
- [ ] `application.yml` configured for development
- [ ] `docker-compose.yml` verified (if using Docker)

## Documentation

- [ ] [README.md](README.md) read
- [ ] [QUICK_START.md](QUICK_START.md) read
- [ ] [TROUBLESHOOTING.md](TROUBLESHOOTING.md) bookmarked
- [ ] API specification understood
- [ ] Project structure understood

## Optional: IDE Extensions

### For IntelliJ IDEA
- [ ] Spring Boot plugins installed
- [ ] Lombok plugin installed
- [ ] MapStruct Support plugin installed

### For VS Code
- [ ] Extension Pack for Java
- [ ] Spring Boot Extension Pack
- [ ] REST Client (for API testing)
- [ ] Postman (or Thunder Client)

### For Eclipse
- [ ] Spring Tools 4 for Eclipse
- [ ] Lombok plugin

## Final Verification

Run this complete check to ensure everything is working:

```bash
# 1. Check Java
java -version

# 2. Check Maven
mvn -version

# 3. Check PostgreSQL
psql -U postgres -h localhost -d project_management -c "SELECT COUNT(*) FROM roles;"
# Should return: count = 4

# 4. Check Redis
redis-cli ping
# Should return: PONG

# 5. Build project
mvn clean install

# 6. Start application
mvn spring-boot:run

# 7. In another terminal, test health
curl http://localhost:8080/api/v1/auth/health
# Should return: {"success": true, "message": "OK"}
```

## Cleanup Checklist

When starting fresh or resetting environment:

- [ ] Stop running applications (`Ctrl+C` in terminals)
- [ ] Stop Docker containers: `docker-compose down`
- [ ] Remove Maven cache if needed: `mvn clean`
- [ ] Clear IDE cache (if having issues)
  - IntelliJ: File → Invalidate Caches → Restart
  - VS Code: Delete `.vscode` folder
- [ ] Delete database and recreate (if fresh install):
  ```bash
  dropdb -U postgres -h localhost project_management
  createdb -U postgres -h localhost project_management
  psql -U postgres -h localhost -d project_management -f src/main/resources/init-roles.sql
  ```

## Troubleshooting Quick Links

If any step fails:

1. **Java/Maven issues**: See [TROUBLESHOOTING.md](TROUBLESHOOTING.md#installation-issues)
2. **Database issues**: See [TROUBLESHOOTING.md](TROUBLESHOOTING.md#database-issues)
3. **Build issues**: See [TROUBLESHOOTING.md](TROUBLESHOOTING.md#build-issues)
4. **Runtime issues**: See [TROUBLESHOOTING.md](TROUBLESHOOTING.md#runtime-issues)
5. **API issues**: See [TROUBLESHOOTING.md](TROUBLESHOOTING.md#api-request-issues)

## Environment Ready!

Once all checkboxes are ✓, your development environment is ready.

**Next steps**:
1. Open project in your IDE
2. Explore the codebase
3. Read through the API endpoints in [README.md](README.md)
4. Try creating a sample team/project/ticket using the API
5. Start developing!

---

**Checklist Version**: 1.0.0  
**Last Updated**: 2024  
**Project**: Project Management API  
