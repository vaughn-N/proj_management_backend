# Quick Start Guide - Project Management API

This guide walks you through setting up and running the Spring Boot Project Management API.

## Prerequisites

- Java 21 JDK or later
- Maven 3.8+ (or Maven Wrapper included)
- PostgreSQL 15+ 
- Redis 7+
- Git
- Postman (optional, for API testing)

## Installation Steps

### 1. Install Java 21

Download and install Java 21 JDK from [oracle.com](https://www.oracle.com/java/technologies/downloads/#java21) or use [OpenJDK](https://jdk.java.net/21/).

Verify installation:
```bash
java -version
javac -version
```

### 2. Install Maven

Download Maven 3.8+ from [maven.apache.org](https://maven.apache.org/download.cgi).

Extract and add to PATH. Verify installation:
```bash
mvn -version
```

**Alternative**: Use Maven Wrapper (if included):
```bash
./mvnw -version    # On Unix/Mac
mvnw -version      # On Windows
```

### 3. Start PostgreSQL and Redis

**Option A: Using Docker Compose** (Recommended for development)

From the project root directory:
```bash
docker-compose up -d
```

This starts:
- PostgreSQL 15 on `localhost:5432` (user: postgres, password: postgres)
- Redis 7 on `localhost:6379`

**Option B: Install locally**

- PostgreSQL: https://www.postgresql.org/download/
- Redis: https://redis.io/download/

### 4. Create Database

Connect to PostgreSQL and create the database:
```bash
psql -U postgres -h localhost
```

Then in psql:
```sql
CREATE DATABASE project_management;
```

Or using command line:
```bash
createdb -U postgres -h localhost project_management
```

### 5. Initialize Roles

Download the [init-roles.sql](src/main/resources/init-roles.sql) file and execute it:
```bash
psql -U postgres -h localhost -d project_management -f init-roles.sql
```

This creates the default USER, ADMIN, TEAM_LEAD, and PROJECT_MANAGER roles required by the application.

### 6. Build the Application

From the project root directory:
```bash
mvn clean install
```

This will:
- Download all dependencies
- Compile all Java code
- Run tests (if any)
- Package the application

Expected output: `BUILD SUCCESS`

### 7. Run the Application

```bash
mvn spring-boot:run
```

Or run the JAR directly:
```bash
java -jar target/project-management-api-1.0.0.jar
```

The application will start on `http://localhost:8080`

Expected console output:
```
Project Management API started on port 8080
Started ProjectManagementApiApplication in XX.XXX seconds
```

## Testing the API

### Using Postman

1. Import [Project_Management_API.postman_collection.json](Project_Management_API.postman_collection.json) into Postman
2. Set the `token` variable after login
3. Execute requests from the collection

### Using cURL

#### Health Check
```bash
curl -X GET http://localhost:8080/api/v1/auth/health
```

#### Register User
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "name": "John Doe",
    "password": "securePassword123"
  }'
```

Response:
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "access_token": "eyJhbGciOiJIUzI1NiJ9...",
    "refresh_token": "eyJhbGciOiJIUzI1NiJ9...",
    "user": {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "email": "user@example.com",
      "name": "John Doe"
    }
  }
}
```

#### Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "securePassword123"
  }'
```

#### Create Team
```bash
curl -X POST http://localhost:8080/api/v1/teams \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <YOUR_TOKEN>" \
  -d '{
    "name": "Backend Team",
    "description": "Backend development team"
  }'
```

#### Create Project
```bash
curl -X POST http://localhost:8080/api/v1/projects \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <YOUR_TOKEN>" \
  -d '{
    "name": "Mobile App",
    "description": "iOS and Android app",
    "key": "MOBILE"
  }'
```

#### Create Ticket
```bash
curl -X POST http://localhost:8080/api/v1/projects/<PROJECT_ID>/tickets \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <YOUR_TOKEN>" \
  -d '{
    "title": "Setup authentication",
    "description": "Implement JWT authentication",
    "priority": "HIGH",
    "storyPoints": 5
  }'
```

## Configuration

Edit [src/main/resources/application.yml](src/main/resources/application.yml) to customize:

### Database
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/project_management
    username: postgres
    password: postgres
```

### Redis
```yaml
  redis:
    host: localhost
    port: 6379
```

### JWT Secret
```yaml
jwt:
  secret: your-secret-key-change-this-in-production
  expiration: 86400000  # 24 hours in milliseconds
```

### Server Port
```yaml
server:
  port: 8080
  servlet:
    context-path: /api
```

## Troubleshooting

### "Connection refused" to PostgreSQL
- Ensure PostgreSQL is running: `docker-compose ps` or check local installation
- Verify connection string in `application.yml`
- Default: `localhost:5432`, user: `postgres`, password: `postgres`

### "Connection refused" to Redis
- Ensure Redis is running: `docker-compose ps` or check local installation
- Verify connection in `application.yml`
- Default: `localhost:6379`

### Maven "command not found"
- Add Maven to PATH environment variable
- Or use Maven Wrapper: `./mvnw clean install` (Unix/Mac) or `mvnw clean install` (Windows)

### "User role not found" on registration
- Execute [init-roles.sql](src/main/resources/init-roles.sql) to seed default roles
- Run: `psql -U postgres -h localhost -d project_management -f src/main/resources/init-roles.sql`

### "Invalid JWT token"
- Token may have expired (24 hours by default)
- Login again to get a new token
- Token format: `Authorization: Bearer <token>`

### Port 8080 already in use
- Change port in `application.yml`: `server.port: 8081`
- Or kill process using port: `lsof -ti:8080 | xargs kill -9` (Unix/Mac)

## Project Structure

```
project_management_backend/
├── src/
│   ├── main/
│   │   ├── java/com/projectmanagement/
│   │   │   ├── entity/           # JPA entities
│   │   │   ├── dto/              # Data Transfer Objects
│   │   │   ├── controller/       # REST controllers
│   │   │   ├── service/          # Business logic
│   │   │   ├── repository/       # Database access
│   │   │   ├── security/         # JWT and auth
│   │   │   ├── config/           # Spring configuration
│   │   │   └── exception/        # Custom exceptions
│   │   └── resources/
│   │       ├── application.yml   # Application configuration
│   │       └── init-roles.sql    # Role seeding script
│   └── test/
├── pom.xml                        # Maven dependencies
├── docker-compose.yml             # Docker services
├── README.md                       # Full documentation
└── QUICK_START.md                 # This file
```

## Key Endpoints

| Method | Endpoint | Auth | Purpose |
|--------|----------|------|---------|
| POST | `/v1/auth/register` | No | Register new user |
| POST | `/v1/auth/login` | No | Login and get JWT token |
| GET | `/v1/auth/health` | No | Health check |
| GET | `/v1/users` | Yes | List users (paginated) |
| POST | `/v1/teams` | Yes | Create team |
| GET | `/v1/teams` | Yes | List teams (paginated) |
| POST | `/v1/projects` | Yes | Create project |
| GET | `/v1/projects` | Yes | List projects (paginated) |
| POST | `/v1/projects/{id}/tickets` | Yes | Create ticket |
| GET | `/v1/projects/{id}/tickets` | Yes | List project tickets |
| POST | `/v1/projects/{id}/tickets/{id}/time-logs` | Yes | Log work time |
| POST | `/v1/projects/{id}/tickets/{id}/comments` | Yes | Add comment |

## Security Notes

- **JWT Tokens**: Change the `jwt.secret` in production to a secure random string
- **CORS**: Currently allows `localhost:3000` and `localhost:3001` for frontend development
- **Passwords**: Hashed using BCrypt with strength 10
- **HTTPS**: Deploy with HTTPS in production
- **Database**: Use strong credentials and enable SSL for PostgreSQL in production

## Next Steps

1. ✅ Application is running
2. Test endpoints using Postman collection or cURL commands
3. Create teams and projects
4. Assign users to teams
5. Create tickets and log work time
6. Add comments and collaborate
7. Monitor logs at `logs/` directory (if configured)

## Support

For issues or questions:
1. Check the [README.md](README.md) for detailed API documentation
2. Review logs in console output
3. Verify database connection and role seeding
4. Check JWT token expiration (24 hours)

---

**Version**: 1.0.0  
**Last Updated**: 2024  
**Status**: Ready for development
