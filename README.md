# Project Management API - Spring Boot Backend

A comprehensive REST API for project management built with Spring Boot 3.2, Java 21, PostgreSQL, and Redis.

## Overview

This is a Jira-like project management system that enables teams to:
- Manage multiple projects across different teams
- Track tickets/issues with story points and time logging
- Collaborate through comments and attachments
- Assign work to team members
- Track team composition and roles

## Tech Stack

- **Java 21** - Latest LTS version
- **Spring Boot 3.2.1** - REST API framework
- **Spring Security 6.x** - Authentication & Authorization
- **Spring Data JPA** - ORM layer
- **PostgreSQL 15+** - Primary database
- **Redis** - Caching layer
- **JWT (jjwt)** - Token-based authentication
- **MapStruct** - Object mapping
- **Lombok** - Code generation
- **Maven 3.8+** - Build tool

## Project Structure

```
src/
├── main/
│   ├── java/com/projectmanagement/
│   │   ├── config/              # Configuration classes (Security, Web, Redis)
│   │   ├── controller/          # REST endpoints
│   │   ├── dto/                 # Data Transfer Objects
│   │   │   ├── request/         # Request DTOs
│   │   │   └── response/        # Response DTOs
│   │   ├── entity/              # JPA entities
│   │   ├── exception/           # Custom exceptions & global error handler
│   │   ├── mapper/              # MapStruct mappers
│   │   ├── repository/          # Spring Data JPA repositories
│   │   ├── security/            # JWT & security filters
│   │   └── service/             # Business logic layer
│   └── resources/
│       └── application.yml      # Configuration properties
└── test/                        # Unit tests
```

## Getting Started

### Prerequisites

1. **Java 21** - [Download](https://www.oracle.com/java/technologies/downloads/)
2. **Maven 3.8+** - [Download](https://maven.apache.org/download.cgi)
3. **PostgreSQL 15+** - [Download](https://www.postgresql.org/download/)
4. **Redis** - [Download](https://redis.io/download) or use Docker

### Installation & Setup

#### 1. Clone and Navigate
```bash
cd project_management_backend
```

#### 2. Create PostgreSQL Database
```sql
CREATE DATABASE project_management;
```

#### 3. Update Configuration
Edit `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/project_management
    username: postgres
    password: your_password
  redis:
    host: localhost
    port: 6379

app:
  jwt:
    secret: your-secret-key-min-32-characters-long
```

#### 4. Build the Project
```bash
mvn clean install
```

#### 5. Run the Application
```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080/api`

## API Endpoints

### Authentication
- `POST /api/v1/auth/register` - Register new user
- `POST /api/v1/auth/login` - User login
- `GET /api/v1/auth/health` - API health check

### Users
- `GET /api/v1/users` - List all users (paginated)
- `GET /api/v1/users/{userId}` - Get user details
- `PATCH /api/v1/users/{userId}/team` - Assign user to team

### Teams
- `POST /api/v1/teams` - Create team
- `GET /api/v1/teams` - List teams (paginated)
- `GET /api/v1/teams/{teamId}` - Get team details
- `PATCH /api/v1/teams/{teamId}` - Update team
- `DELETE /api/v1/teams/{teamId}` - Delete team
- `POST /api/v1/teams/{teamId}/members` - Add team member
- `DELETE /api/v1/teams/{teamId}/members/{userId}` - Remove team member
- `PATCH /api/v1/teams/{teamId}/members/{userId}` - Update member position

### Projects
- `POST /api/v1/projects` - Create project
- `GET /api/v1/projects` - List projects (paginated)
- `GET /api/v1/projects/{projectId}` - Get project details
- `PATCH /api/v1/projects/{projectId}` - Update project
- `DELETE /api/v1/projects/{projectId}` - Delete project
- `POST /api/v1/projects/{projectId}/members` - Add project member
- `DELETE /api/v1/projects/{projectId}/members/{userId}` - Remove project member

### Tickets
- `POST /api/v1/projects/{projectId}/tickets` - Create ticket
- `GET /api/v1/projects/{projectId}/tickets` - List project tickets (paginated)
- `GET /api/v1/projects/{projectId}/tickets/{ticketId}` - Get ticket details
- `PATCH /api/v1/projects/{projectId}/tickets/{ticketId}` - Update ticket
- `DELETE /api/v1/projects/{projectId}/tickets/{ticketId}` - Delete ticket

### Time Logs
- `POST /api/v1/projects/{projectId}/tickets/{ticketId}/time-logs` - Log time
- `GET /api/v1/projects/{projectId}/tickets/{ticketId}/time-logs` - Get ticket time logs
- `GET /api/v1/projects/{projectId}/tickets/{ticketId}/time-logs/{timeLogId}` - Get specific time log
- `DELETE /api/v1/projects/{projectId}/tickets/{ticketId}/time-logs/{timeLogId}` - Delete time log

### Comments
- `POST /api/v1/projects/{projectId}/tickets/{ticketId}/comments` - Add comment
- `GET /api/v1/projects/{projectId}/tickets/{ticketId}/comments` - Get ticket comments
- `GET /api/v1/projects/{projectId}/tickets/{ticketId}/comments/{commentId}` - Get comment
- `DELETE /api/v1/projects/{projectId}/tickets/{ticketId}/comments/{commentId}` - Delete comment
- `POST /api/v1/projects/{projectId}/tickets/{ticketId}/comments/{commentId}/replies` - Add reply to comment

### Roles
- `POST /api/v1/roles` - Create role (Admin only)
- `GET /api/v1/roles` - List roles (paginated)
- `GET /api/v1/roles/{roleId}` - Get role details
- `PATCH /api/v1/roles/{roleId}` - Update role (Admin only)
- `DELETE /api/v1/roles/{roleId}` - Delete role (Admin only)
- `GET /api/v1/roles/{roleId}/permissions` - Get role permissions

## Authentication

The API uses JWT (JSON Web Tokens) for authentication. Include the token in the Authorization header:

```
Authorization: Bearer <your_jwt_token>
```

## Data Models

### User
- `id`: UUID
- `email`: String (unique)
- `name`: String
- `password`: String (hashed)
- `avatar_url`: String (optional)
- `role_id`: UUID (foreign key)
- `team_id`: UUID (foreign key, optional)
- `position`: String (optional)
- `created_at`: Timestamp
- `updated_at`: Timestamp

### Team
- `id`: UUID
- `name`: String (unique)
- `description`: String (optional)
- `owner_id`: UUID (foreign key)
- `members`: Set<User>
- `created_at`: Timestamp
- `updated_at`: Timestamp

### Role
- `id`: UUID
- `name`: String (unique)
- `description`: String (optional)
- `permissions`: Set<String>
- `is_active`: Boolean
- `created_at`: Timestamp
- `updated_at`: Timestamp

### Project
- `id`: UUID
- `name`: String
- `description`: String (optional)
- `key`: String (unique)
- `owner_id`: UUID
- `members`: Set<User>
- `created_at`: Timestamp
- `updated_at`: Timestamp

### Ticket
- `id`: UUID
- `project_id`: UUID (foreign key)
- `key`: String (PROJECT-123)
- `title`: String
- `description`: String (optional)
- `status`: BACKLOG|TODO|IN_PROGRESS|IN_REVIEW|DONE
- `priority`: LOW|MEDIUM|HIGH|CRITICAL
- `story_points`: Integer (optional)
- `assigned_to`: UUID (foreign key, optional)
- `created_by`: UUID (foreign key)
- `due_date`: Date (optional)
- `labels`: Set<String>
- `created_at`: Timestamp
- `updated_at`: Timestamp

### TimeLog
- `id`: UUID
- `ticket_id`: UUID (foreign key)
- `user_id`: UUID (foreign key)
- `minutes_logged`: Integer
- `description`: String (optional)
- `logged_date`: Date
- `created_at`: Timestamp

### Comment
- `id`: UUID
- `ticket_id`: UUID (foreign key)
- `user_id`: UUID (foreign key)
- `content`: String
- `parent_comment_id`: UUID (optional, for nested replies)
- `replies`: Set<Comment>
- `created_at`: Timestamp
- `updated_at`: Timestamp

## Error Handling

The API returns standardized error responses:

```json
{
  "success": false,
  "message": "Error description",
  "errors": {}
}
```

HTTP Status Codes:
- `200 OK` - Successful request
- `201 Created` - Resource created
- `204 No Content` - Successful deletion
- `400 Bad Request` - Validation errors
- `401 Unauthorized` - Missing or invalid authentication
- `404 Not Found` - Resource not found
- `409 Conflict` - Duplicate resource
- `500 Internal Server Error` - Server error

## Development

### Running Tests
```bash
mvn test
```

### Building JAR
```bash
mvn clean package
```

### Docker Setup (Optional)

Create `Dockerfile`:
```dockerfile
FROM openjdk:21-slim
COPY target/project-management-api-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

Build and run:
```bash
docker build -t project-management-api .
docker run -p 8080:8080 project-management-api
```

## Default Roles & Permissions

The system comes with default roles:
- **ADMIN** - Full system access
- **PROJECT_MANAGER** - Manage projects and tickets
- **DEVELOPER** - View and work on assigned tickets
- **VIEWER** - Read-only access

## Security Notes

1. Change JWT secret in `application.yml` before production
2. Use HTTPS in production
3. Enable CORS only for trusted origins
4. Implement rate limiting for production
5. Regularly update dependencies
6. Use environment variables for sensitive config

## Contributing

Follow the existing code structure and:
1. Use meaningful commit messages
2. Add unit tests for new features
3. Run `mvn clean verify` before pushing
4. Follow the coding standards in the project

## License

This project is provided as-is for demonstration purposes.

## Support

For issues or questions, refer to the API specification document or create an issue in the repository.
