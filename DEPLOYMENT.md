# Production Deployment Guide

This guide covers deploying the Project Management API from development to production environments (cloud, on-premise, or Kubernetes).

## Table of Contents

1. [Pre-Deployment Checklist](#pre-deployment-checklist)
2. [Security Configuration](#security-configuration)
3. [Database Setup](#database-setup)
4. [Building for Production](#building-for-production)
5. [Deployment Options](#deployment-options)
6. [Configuration Management](#configuration-management)
7. [Monitoring & Logging](#monitoring--logging)
8. [Performance Optimization](#performance-optimization)
9. [Backup & Recovery](#backup--recovery)
10. [Scaling & High Availability](#scaling--high-availability)

---

## Pre-Deployment Checklist

Before deploying to production, ensure:

### Code & Build
- [ ] All tests passing: `mvn clean test`
- [ ] Build successful: `mvn clean package`
- [ ] No compiler warnings
- [ ] Code reviewed by team
- [ ] Version bumped in `pom.xml`
- [ ] Git tag created: `git tag v1.0.0 && git push origin v1.0.0`

### Security
- [ ] JWT secret changed to strong random string (min 32 chars)
- [ ] Database password changed from default
- [ ] CORS origins set to production frontend URLs only
- [ ] SSL/TLS certificate obtained and configured
- [ ] Security scanning completed (OWASP, Snyk, etc.)
- [ ] Sensitive data not hardcoded (use env vars)

### Infrastructure
- [ ] PostgreSQL 15+ database provisioned
- [ ] Redis 7+ instance available
- [ ] Network security configured (VPC, security groups, firewall)
- [ ] Backups configured for database
- [ ] Load balancer configured (if needed)
- [ ] Domain/DNS configured
- [ ] CDN configured (if needed)

### Documentation
- [ ] Deployment steps documented
- [ ] Rollback procedure documented
- [ ] Monitoring alerts configured
- [ ] On-call rotation established
- [ ] Runbooks created for common issues

### Performance
- [ ] Load testing completed
- [ ] Database query optimization done
- [ ] Indexes created on large tables
- [ ] Caching strategy implemented (Redis configured)
- [ ] Connection pooling tuned

---

## Security Configuration

### 1. JWT Secret Generation

Generate a strong random secret (minimum 32 characters):

```bash
# Linux/Mac
openssl rand -base64 32

# PowerShell (Windows)
[System.Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(32))

# Or use online tool: https://generate-random.org/
```

Update in production configuration (never in code):
```yaml
jwt:
  secret: ${JWT_SECRET}  # Read from environment variable
  expiration: 86400000   # 24 hours
```

### 2. Database Security

```yaml
spring:
  datasource:
    url: jdbc:postgresql://prod-postgres-host:5432/project_management
    username: ${POSTGRES_USER}
    password: ${POSTGRES_PASSWORD}
    hikari:
      maximum-pool-size: 10
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
```

**PostgreSQL Security**:
```sql
-- Create dedicated user (not postgres)
CREATE ROLE app_user WITH LOGIN PASSWORD 'strong-random-password';

-- Grant minimal permissions
GRANT CONNECT ON DATABASE project_management TO app_user;
GRANT USAGE ON SCHEMA public TO app_user;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO app_user;

-- Enable SSL
-- Require SSL in pg_hba.conf: hostssl all all 0.0.0.0/0 md5
```

### 3. HTTPS/TLS Configuration

```yaml
server:
  port: 443
  ssl:
    key-store: ${KEY_STORE_PATH}  # /etc/app/keystore.p12
    key-store-password: ${KEY_STORE_PASSWORD}
    key-store-type: PKCS12
    key-alias: tomcat
```

Or use reverse proxy (nginx, HAProxy):
```nginx
server {
    listen 443 ssl http2;
    server_name api.example.com;
    
    ssl_certificate /etc/ssl/certs/api.crt;
    ssl_certificate_key /etc/ssl/private/api.key;
    ssl_protocols TLSv1.2 TLSv1.3;
    
    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header X-Forwarded-For $remote_addr;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

### 4. CORS for Production

```yaml
spring:
  web:
    cors:
      allowed-origins:
        - https://app.example.com
        - https://www.example.com
      allowed-methods: GET,POST,PATCH,DELETE,OPTIONS
      allowed-headers: Authorization,Content-Type
      max-age: 3600
```

### 5. Security Headers

```java
@Configuration
public class SecurityHeadersConfig implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor((request, response, handler) -> {
            response.setHeader("X-Content-Type-Options", "nosniff");
            response.setHeader("X-Frame-Options", "DENY");
            response.setHeader("X-XSS-Protection", "1; mode=block");
            response.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
            return true;
        });
    }
}
```

---

## Database Setup

### 1. PostgreSQL Production Setup

```bash
# On production PostgreSQL server
# Create database
createdb -U postgres project_management

# Create dedicated user
psql -U postgres -c "CREATE ROLE app_user WITH LOGIN PASSWORD 'your-strong-password';"

# Grant permissions
psql -U postgres -d project_management << EOF
GRANT CONNECT ON DATABASE project_management TO app_user;
GRANT USAGE ON SCHEMA public TO app_user;
GRANT ALL ON ALL TABLES IN SCHEMA public TO app_user;
GRANT ALL ON ALL SEQUENCES IN SCHEMA public TO app_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO app_user;
EOF

# Enable SSL (in postgresql.conf)
ssl = on
ssl_cert_file = '/path/to/server.crt'
ssl_key_file = '/path/to/server.key'
```

### 2. Initialize Database Schema

The application uses Spring Data JPA with DDL auto-generation:

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: validate  # Use 'validate' in production, never 'create' or 'update'
    database-platform: org.hibernate.dialect.PostgreSQL15Dialect
```

On first deployment, use `ddl-auto: create` or manually run:

```bash
# Option 1: Let Hibernate create schema (first deployment only)
# Temporarily set: ddl-auto: create

# Option 2: Manual schema creation (Recommended)
# Export schema from development:
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Dspring.jpa.properties.hibernate.generate_statistics=false"

# Option 3: Use Flyway migrations (Recommended for large teams)
# Add dependency: org.flywaydb:flyway-core
```

### 3. Backup Strategy

```bash
# Daily backup
0 2 * * * /usr/bin/pg_dump -U postgres project_management | gzip > /backups/db_$(date +\%Y\%m\%d).sql.gz

# Weekly full backup to S3
0 3 * * 0 aws s3 cp /backups/db_latest.sql.gz s3://my-backups/postgres/ --sse AES256

# Restore backup
gunzip < /backups/db_20240101.sql.gz | psql -U postgres project_management
```

---

## Building for Production

### 1. Maven Build

```bash
# Build JAR with optimizations
mvn clean package -P production -DskipTests

# Build Docker image
mvn clean package docker:build -P production
```

### 2. JAR Optimization

```bash
# Reduce JAR size
mvn clean package -P prod -DskipTests
# Result: target/project-management-api-1.0.0.jar (smaller than dev build)
```

### 3. Version Management

```bash
# Update version in pom.xml
mvn versions:set -DnewVersion=1.0.1

# Create git tag
git tag v1.0.1
git push origin v1.0.1
```

---

## Deployment Options

### Option 1: Docker Container (Recommended)

#### Create Dockerfile

```dockerfile
# Stage 1: Build
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /app
COPY . .
RUN mvn clean package -P production -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/project-management-api-*.jar app.jar

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD java -cp app.jar org.springframework.boot.loader.JarLauncher && curl -f http://localhost:8080/api/v1/auth/health || exit 1

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

#### Build & Push

```bash
# Build image
docker build -t myregistry.azurecr.io/project-management-api:1.0.0 .

# Push to registry
docker push myregistry.azurecr.io/project-management-api:1.0.0

# Run container
docker run -d \
  -e POSTGRES_URL=jdbc:postgresql://postgres-host:5432/project_management \
  -e POSTGRES_USER=app_user \
  -e POSTGRES_PASSWORD=secret \
  -e JWT_SECRET=your-secret-key \
  -p 8080:8080 \
  myregistry.azurecr.io/project-management-api:1.0.0
```

### Option 2: Docker Compose (Small Scale)

```yaml
version: '3.9'
services:
  postgres:
    image: postgres:15-alpine
    environment:
      POSTGRES_USER: app_user
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD}
      POSTGRES_DB: project_management
    volumes:
      - postgres_data:/var/lib/postgresql/data
    networks:
      - app-network
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U app_user"]

  redis:
    image: redis:7-alpine
    networks:
      - app-network
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]

  api:
    image: myregistry.azurecr.io/project-management-api:1.0.0
    depends_on:
      postgres:
        condition: service_healthy
      redis:
        condition: service_healthy
    environment:
      POSTGRES_URL: jdbc:postgresql://postgres:5432/project_management
      POSTGRES_USER: app_user
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
      REDIS_HOST: redis
    ports:
      - "8080:8080"
    networks:
      - app-network

volumes:
  postgres_data:

networks:
  app-network:
```

Deploy:
```bash
docker-compose -f docker-compose.prod.yml up -d
```

### Option 3: Kubernetes (Large Scale)

#### Create Deployment

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: project-management-api
  namespace: production
spec:
  replicas: 3
  selector:
    matchLabels:
      app: project-management-api
  template:
    metadata:
      labels:
        app: project-management-api
    spec:
      containers:
      - name: api
        image: myregistry.azurecr.io/project-management-api:1.0.0
        ports:
        - containerPort: 8080
        env:
        - name: POSTGRES_URL
          valueFrom:
            configMapKeyRef:
              name: app-config
              key: postgres-url
        - name: POSTGRES_PASSWORD
          valueFrom:
            secretKeyRef:
              name: app-secrets
              key: postgres-password
        - name: JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: app-secrets
              key: jwt-secret
        livenessProbe:
          httpGet:
            path: /api/v1/auth/health
            port: 8080
          initialDelaySeconds: 40
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /api/v1/auth/health
            port: 8080
          initialDelaySeconds: 10
          periodSeconds: 5
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
```

#### Create Service

```yaml
apiVersion: v1
kind: Service
metadata:
  name: project-management-api
  namespace: production
spec:
  type: LoadBalancer
  selector:
    app: project-management-api
  ports:
  - protocol: TCP
    port: 80
    targetPort: 8080
```

Deploy:
```bash
kubectl apply -f deployment.yaml -f service.yaml

# Monitor rollout
kubectl rollout status deployment/project-management-api -n production
```

### Option 4: Cloud Platforms

#### AWS (Elastic Beanstalk)

```bash
# Install EB CLI
pip install awsebcli

# Initialize
eb init -p "Docker running on 64bit Amazon Linux 2" project-management-api

# Deploy
eb create production-env
eb deploy

# Monitor
eb logs
```

#### Azure (App Service)

```bash
# Create resource group
az group create -n myResourceGroup -l eastus

# Create App Service Plan
az appservice plan create -n myAppPlan -g myResourceGroup --sku B2

# Deploy container
az webapp create -n project-management-api \
  -g myResourceGroup \
  -p myAppPlan \
  --deployment-container-image-name myregistry.azurecr.io/project-management-api:1.0.0

# Configure environment
az webapp config appsettings set -n project-management-api \
  -g myResourceGroup \
  --settings POSTGRES_URL="jdbc:postgresql://..." POSTGRES_PASSWORD="..."
```

#### GCP (Cloud Run)

```bash
# Build and push
gcloud builds submit --tag gcr.io/PROJECT_ID/project-management-api:1.0.0

# Deploy
gcloud run deploy project-management-api \
  --image gcr.io/PROJECT_ID/project-management-api:1.0.0 \
  --platform managed \
  --region us-central1 \
  --set-env-vars POSTGRES_URL="jdbc:postgresql://..."
```

---

## Configuration Management

### 1. Environment Variables

**Production variables** (use secrets manager, NOT in code):

```bash
# Database
export POSTGRES_URL=jdbc:postgresql://prod-postgres:5432/project_management
export POSTGRES_USER=app_user
export POSTGRES_PASSWORD=<strong-random-password>

# Redis
export REDIS_HOST=prod-redis
export REDIS_PORT=6379
export REDIS_PASSWORD=<redis-password>

# Security
export JWT_SECRET=<32+-char-random-string>
export JWT_EXPIRATION_MS=86400000

# Server
export SERVER_PORT=8080
export SERVER_SSL_KEY_STORE=/etc/ssl/keystore.p12
export SERVER_SSL_KEY_STORE_PASSWORD=<keystore-password>

# Logging
export LOG_LEVEL=INFO
export LOGGING_FILE=/var/log/app/application.log

# CORS
export CORS_ALLOWED_ORIGINS=https://app.example.com,https://www.example.com
```

### 2. Application Configuration

**application-prod.yml**:

```yaml
spring:
  datasource:
    url: ${POSTGRES_URL}
    username: ${POSTGRES_USER}
    password: ${POSTGRES_PASSWORD}
    hikari:
      maximum-pool-size: 20
      connection-timeout: 30000
      idle-timeout: 600000
      
  redis:
    host: ${REDIS_HOST}
    port: ${REDIS_PORT}
    password: ${REDIS_PASSWORD}
    
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        jdbc:
          batch_size: 20
        order_inserts: true
        order_updates: true

  devtools:
    restart:
      enabled: false

logging:
  level:
    root: INFO
    com.projectmanagement: INFO
  file:
    name: ${LOGGING_FILE}
  logback:
    rollingpolicy:
      max-file-size: 100MB
      max-history: 30

jwt:
  secret: ${JWT_SECRET}
  expiration: ${JWT_EXPIRATION_MS:86400000}

server:
  port: ${SERVER_PORT:8080}
  servlet:
    context-path: /api
  ssl:
    key-store: ${SERVER_SSL_KEY_STORE}
    key-store-password: ${SERVER_SSL_KEY_STORE_PASSWORD}
    key-store-type: PKCS12
```

### 3. Secrets Management

**AWS Secrets Manager**:
```bash
aws secretsmanager create-secret \
  --name project-management/prod \
  --secret-string '{
    "postgres_password": "...",
    "jwt_secret": "...",
    "redis_password": "..."
  }'
```

**HashiCorp Vault**:
```bash
vault write secret/data/project-management/prod \
  postgres_password="..." \
  jwt_secret="..." \
  redis_password="..."
```

---

## Monitoring & Logging

### 1. Health Checks

```java
@RestController
@RequestMapping("/v1")
public class HealthController {
    @GetMapping("/health")
    public ResponseEntity<HealthResponse> health() {
        return ResponseEntity.ok(new HealthResponse("UP", LocalDateTime.now()));
    }
}
```

Kubernetes uses:
```yaml
livenessProbe:
  httpGet:
    path: /api/v1/auth/health
    port: 8080
readinessProbe:
  httpGet:
    path: /api/v1/auth/health
    port: 8080
```

### 2. Logging Strategy

```yaml
logging:
  level:
    root: INFO
    com.projectmanagement: DEBUG
    org.springframework.security: INFO
    org.hibernate: WARN
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
  file:
    name: /var/log/app/application.log
  logback:
    rollingpolicy:
      max-file-size: 100MB
      max-history: 30
      total-size-cap: 5GB
```

### 3. Monitoring Tools

**Prometheus** (metrics):
```xml
<!-- Add to pom.xml -->
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true
```

Access metrics at: `http://localhost:8080/actuator/prometheus`

**Grafana** (visualization):
```yaml
# Configure Prometheus data source pointing to your Prometheus instance
# Create dashboards for:
# - HTTP request rate
# - Error rate
# - Database connection pool
# - JVM heap usage
# - Response times
```

**ELK Stack** (centralized logging):
```xml
<!-- Add to pom.xml -->
<dependency>
    <groupId>co.elastic.logging</groupId>
    <artifactId>logback-ecs-encoder</artifactId>
    <version>1.3.1</version>
</dependency>
```

### 4. Alerting

**CloudWatch Alarms** (AWS):
```bash
aws cloudwatch put-metric-alarm \
  --alarm-name app-error-rate-high \
  --alarm-description "Alert when error rate > 5%" \
  --metric-name ErrorRate \
  --namespace CustomApp \
  --statistic Average \
  --period 300 \
  --threshold 5 \
  --comparison-operator GreaterThanThreshold \
  --evaluation-periods 2
```

---

## Performance Optimization

### 1. JVM Tuning

```bash
# Heap size
java -Xms2g -Xmx4g -jar app.jar

# Garbage collection
java -Xms2g -Xmx4g \
     -XX:+UseG1GC \
     -XX:MaxGCPauseMillis=200 \
     -jar app.jar

# Monitoring
java -Xms2g -Xmx4g \
     -XX:+UnlockDiagnosticVMOptions \
     -XX:+PrintGCDetails \
     -XX:+PrintGCDateStamps \
     -Xloggc:/var/log/gc.log \
     -jar app.jar
```

### 2. Database Optimization

```sql
-- Create indexes on frequently queried columns
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_team_id ON users(team_id);
CREATE INDEX idx_tickets_project_id ON tickets(project_id);
CREATE INDEX idx_tickets_assigned_to ON tickets(assigned_to_id);
CREATE INDEX idx_tickets_status ON tickets(status);
CREATE INDEX idx_comments_ticket_id ON comments(ticket_id);
CREATE INDEX idx_timelogs_ticket_id ON time_logs(ticket_id);
CREATE INDEX idx_timelogs_user_id ON time_logs(user_id);

-- Analyze query performance
EXPLAIN ANALYZE SELECT * FROM tickets WHERE project_id = 'xxx' AND status = 'IN_PROGRESS';

-- Vacuum and analyze
VACUUM ANALYZE;
```

### 3. Connection Pooling

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20          # Connections in pool
      minimum-idle: 5                 # Minimum idle connections
      connection-timeout: 30000       # Wait 30s for connection
      idle-timeout: 600000            # Close idle after 10 min
      max-lifetime: 1800000           # Max connection lifetime 30 min
```

### 4. Caching Strategy

```java
@Service
public class ProjectService {
    @Cacheable(value = "projects", key = "#id")
    public ProjectDTO getProjectById(UUID id) {
        return projectRepository.findById(id)
            .map(entityMapper::projectToDTO)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    }

    @CacheEvict(value = "projects", key = "#id")
    public void updateProject(UUID id, CreateProjectRequest request) {
        // Update logic
    }
}
```

---

## Backup & Recovery

### 1. Automated Backups

```bash
#!/bin/bash
# backup-postgres.sh
BACKUP_DIR="/backups/postgres"
BACKUP_FILE="$BACKUP_DIR/db_$(date +%Y%m%d_%H%M%S).sql.gz"

mkdir -p $BACKUP_DIR

pg_dump -U postgres project_management | gzip > $BACKUP_FILE

# Upload to S3
aws s3 cp $BACKUP_FILE s3://my-backups/postgres/

# Keep only last 7 days
find $BACKUP_DIR -mtime +7 -delete
```

Cron schedule:
```bash
0 2 * * * /usr/local/bin/backup-postgres.sh
```

### 2. Point-in-Time Recovery

```sql
-- PostgreSQL WAL archiving
archive_mode = on
archive_command = 'cp %p /archive/%f'

-- Restore from backup
pg_restore -U postgres -d project_management /backups/postgres/db_20240101_020000.sql.gz

-- Recover to specific time
pg_basebackup -D /var/lib/postgresql/new_cluster -P -U postgres
```

### 3. Data Validation

```bash
#!/bin/bash
# Verify backup integrity
gunzip -t /backups/postgres/db_*.sql.gz

# Test restore
pg_restore -l /backups/postgres/db_latest.sql | head
```

---

## Scaling & High Availability

### 1. Load Balancing

**Nginx**:
```nginx
upstream api_backend {
    least_conn;
    server api1.example.com:8080;
    server api2.example.com:8080;
    server api3.example.com:8080;
}

server {
    listen 443 ssl;
    server_name api.example.com;
    
    location /api {
        proxy_pass http://api_backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # Connection pooling
        proxy_http_version 1.1;
        proxy_set_header Connection "";
    }
}
```

### 2. Horizontal Scaling

**Kubernetes Scale**:
```bash
# Scale to 5 replicas
kubectl scale deployment project-management-api --replicas=5 -n production

# Auto-scaling
kubectl autoscale deployment project-management-api \
  --min=3 --max=10 \
  --cpu-percent=70 \
  -n production
```

### 3. Database Replication

**PostgreSQL Master-Replica**:
```bash
# On master: Enable WAL replication
max_wal_senders = 10
wal_level = replica

# On replica: Connect as standby
standby_mode = 'on'
primary_conninfo = 'host=master-host user=postgres password=...'
```

### 4. Redis Sentinel (High Availability)

```yaml
# sentinel.conf
port 26379
sentinel monitor mymaster 127.0.0.1 6379 2
sentinel down-after-milliseconds mymaster 30000
sentinel parallel-syncs mymaster 1
sentinel failover-timeout mymaster 180000
```

---

## Rollback Procedure

### Quick Rollback

```bash
# If using Docker
docker rollback project-management-api:1.0.0 project-management-api:0.9.9

# If using Kubernetes
kubectl rollout undo deployment/project-management-api -n production
kubectl rollout history deployment/project-management-api -n production
kubectl rollout undo deployment/project-management-api --to-revision=2 -n production

# If using AWS Elastic Beanstalk
eb appversion -e production-env  # See available versions
eb create production-env --version-label app-20240101  # Rollback
```

### Database Rollback

```bash
# Stop application
systemctl stop project-management-api

# Restore from backup
pg_restore -U postgres -d project_management /backups/db_20240101.backup

# Start application
systemctl start project-management-api

# Verify
curl http://localhost:8080/api/v1/auth/health
```

---

## Post-Deployment Verification

```bash
#!/bin/bash
# verify-deployment.sh

# 1. Health check
echo "Checking health..."
curl -f http://api.example.com/api/v1/auth/health || exit 1

# 2. Database connectivity
echo "Checking database..."
curl -f -H "Authorization: Bearer $TEST_TOKEN" \
  http://api.example.com/api/v1/users || exit 1

# 3. Metrics
echo "Checking metrics..."
curl -f http://api.example.com/actuator/health || exit 1

# 4. Error rate
echo "Checking error rate..."
ERROR_RATE=$(curl -s http://prometheus:9090/api/v1/query?query=rate%28http_requests_total%7Bstatus%3D%225xx%22%7D%5B5m%5D%29 | jq -r '.data.result[0].value[1]')
if (( $(echo "$ERROR_RATE > 0.01" | bc -l) )); then
  echo "ERROR: High error rate: $ERROR_RATE"
  exit 1
fi

echo "All checks passed!"
```

---

## Troubleshooting Production Issues

### Common Issues

**Out of Memory**:
```bash
# Increase heap size
java -Xmx8g -jar app.jar

# Check memory usage
jmap -heap $(pgrep -f app.jar)
```

**Database Connection Timeout**:
```yaml
spring:
  datasource:
    hikari:
      connection-timeout: 60000
      maximum-pool-size: 30
```

**High CPU Usage**:
```bash
# Check thread dumps
jstack $(pgrep -f app.jar) > thread-dump.txt

# Profile with JFR
java -XX:StartFlightRecording=duration=60s,filename=recording.jfr -jar app.jar
```

---

## Support & Documentation

- Deployment troubleshooting: See [TROUBLESHOOTING.md](TROUBLESHOOTING.md)
- API reference: See [README.md](README.md)
- Quick start: See [QUICK_START.md](QUICK_START.md)

---

**Version**: 1.0.0  
**Last Updated**: 2024  
**Project**: Project Management API  

