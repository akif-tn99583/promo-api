# Promotion Service

A comprehensive promotion management system designed for ride-sharing applications. This service handles promotional campaigns, discount rules, user segmentation, and provides a robust, scalable architecture for managing promotional activities.

## Table of Contents
- [Overview](#overview)
- [Features](#features)
- [API Endpoints](#api-endpoints)
- [Promotion Workflow](#promotion-workflow)
- [Technical Architecture](#technical-architecture)
- [Configuration](#configuration)
- [Getting Started](#getting-started)
- [Deployment](#deployment)
- [Dependencies](#dependencies)
- [Contributing](#contributing)

## Overview

The Promotion Service is a microservice-based application built with Spring Boot that provides a complete solution for managing promotional campaigns in ride-sharing platforms. It integrates with PostgreSQL for data persistence, Redis for caching, Kafka for event-driven messaging, and supports multiple storage backends for file management.

### Key Capabilities
- Campaign and promo code management
- User segmentation and targeting
- Discount rule engine
- Real-time usage tracking and analytics
- Blacklist management for fraud prevention
- Event-driven architecture with Kafka integration
- Distributed caching with Redis cluster
- JWT-based security

## Features

### 1. Promotion Management

#### Promo Campaigns
- **Create and Manage Campaigns**: Design promotional campaigns with specific objectives and targets
- **Duration Control**: Set campaign validity periods with start and end dates
- **Campaign Targeting**: Associate campaigns with specific user segments
- **Performance Tracking**: Monitor campaign metrics and success rates
- **Multi-Campaign Support**: Run multiple concurrent campaigns with different rules
- **Campaign States**: Manage campaign lifecycle (draft, active, paused, completed, cancelled)
- **Budget Management**: Set and track campaign budgets and spending limits

#### Promo Codes
- **Unique Code Generation**: Generate cryptographically secure, unique promotional codes
- **Code Validation**: Real-time validation of promo codes with comprehensive checks
- **Redemption Tracking**: Complete history of code usage and redemptions
- **Multiple Code Formats**: Support for various code patterns and formats
- **Expiration Management**: Automatic expiration handling with configurable timeframes
- **Bulk Generation**: Generate thousands of codes in a single operation
- **Code Status**: Track code lifecycle (active, inactive, expired, exhausted)
- **Usage Limits**: Configure per-user and total usage limits

#### Promo Usage Tracking
- **Real-time Monitoring**: Track promo code usage as it happens
- **Redemption Analytics**: Analyze usage patterns and user behavior
- **Historical Data**: Maintain complete audit trail of all redemptions
- **Usage Enforcement**: Prevent duplicate usage and enforce redemption limits
- **Fraud Detection**: Identify suspicious usage patterns
- **Reporting**: Generate comprehensive usage reports and statistics
- **User History**: Track individual user's promotion history

#### Discount Rules Engine
- **Flexible Rule System**: Create complex discount rules with multiple conditions
- **Discount Types**:
  - Percentage-based discounts (e.g., 20% off)
  - Fixed amount discounts (e.g., $10 off)
  - Tiered discounts (e.g., $5 off for rides over $20)
  - Buy-one-get-one offers
  - Maximum discount caps
- **Rule Priority**: Set priorities when multiple rules apply
- **Conditional Application**: Rules based on:
  - Time of day/week
  - Geographic location
  - User segment membership
  - Ride distance/duration
  - Minimum order value
- **Stackable Rules**: Configure whether rules can be combined
- **Dynamic Rules**: Update rules without redeployment

### 2. User Management Features

#### User Segmentation
- **Segment Creation**: Define user segments based on multiple criteria
- **Dynamic Segmentation**: Automatically assign users to segments based on behavior
- **Criteria Types**:
  - Demographic information
  - Usage patterns (frequency, spending)
  - Geographic location
  - Registration date
  - User status (new, active, inactive, churned)
- **Multi-Segment Membership**: Users can belong to multiple segments
- **Segment Analytics**: Track segment sizes and characteristics
- **Targeted Promotions**: Direct campaigns to specific segments

#### Blacklist Management
- **Fraud Prevention**: Block users from participating in promotions
- **Flexible Criteria**: Add users to blacklist based on various factors
- **Temporary Blacklisting**: Set duration for blacklist entries
- **Automated Updates**: System can automatically blacklist based on rules
- **Appeal Process**: Support for manual review and removal
- **Blacklist Reasons**: Track why users were blacklisted
- **Audit Trail**: Complete history of blacklist changes

#### Users Management
- **Profile Management**: Store and manage user information
- **Activity Tracking**: Monitor user interactions with promotions
- **Preference Settings**: Allow users to set promotion preferences
- **Permission Management**: Control access to promotional features
- **User History**: Complete history of user's promotional activities
- **Eligibility Checking**: Verify user eligibility for specific promotions

### 3. Metadata Management
- **System Parameters**: Configure application-wide settings
- **Reference Data**: Manage lookup tables and reference values
- **Dynamic Configuration**: Change settings without redeployment
- **Audit Trail**: Track all configuration changes
- **Feature Toggles**: Enable/disable features dynamically
- **Version Control**: Track configuration versions

### 4. Database Management
- **PostgreSQL Integration**: Robust relational database for data persistence
- **Automated Schema Management**: Hibernate DDL auto-update capability
- **Flyway Migrations**: Optional structured database versioning
- **Dedicated Schema**: Separate 'promo' schema for clean organization
- **Transaction Management**: ACID compliance for data integrity
- **Connection Pooling**: Optimized database connections

### 5. Distributed Caching
- **Redis Cluster**: High-availability caching solution
- **Multi-Node Setup**: Three-node cluster for redundancy
- **Session Management**: Store user sessions across instances
- **Cache Invalidation**: Automatic cache refresh strategies
- **Performance Optimization**: Reduce database load with intelligent caching
- **Distributed Locking**: Coordinate operations across instances

### 6. Message Processing
- **Kafka Integration**: Event-driven architecture for scalability
- **Consumer Groups**: Parallel message processing
- **Event Types**:
  - User creation events
  - Promotion redemption events
  - Campaign status changes
  - Segment updates
- **Reliable Delivery**: At-least-once message delivery
- **Event Sourcing**: Complete event history

### 7. File Storage
- **Multi-Provider Support**:
  - MinIO object storage
  - AWS S3 compatibility
- **Secure Access**: Key-based authentication
- **File Management**:
  - Upload campaign materials
  - Store promotional images
  - Export reports
- **Size Limits**: Configurable file size restrictions (default: 5MB)
- **Bucket Organization**: Organized file structure

### 8. Security
- **JWT Authentication**: Stateless authentication mechanism
- **Token Types**:
  - Access tokens (default: 7 days)
  - Refresh tokens (default: 30 days)
- **Secure Configuration**: Environment-based secret management
- **Role-Based Access**: Control access to different features
- **API Security**: Protected endpoints with authentication
- **Password Encryption**: Secure credential storage

## API Endpoints

### Promotion APIs

#### Campaign Management
```
http
POST    /api/v1/campaigns                    # Create new campaign
GET     /api/v1/campaigns                    # List all campaigns
GET     /api/v1/campaigns/{id}               # Get campaign details
PUT     /api/v1/campaigns/{id}               # Update campaign
DELETE  /api/v1/campaigns/{id}               # Delete campaign
GET     /api/v1/campaigns/active             # Get active campaigns
POST    /api/v1/campaigns/{id}/activate      # Activate campaign
POST    /api/v1/campaigns/{id}/deactivate    # Deactivate campaign
GET     /api/v1/campaigns/{id}/statistics    # Get campaign statistics
```
**Request Example - Create Campaign:**
```
json
{
"name": "Summer Ride Campaign",
"description": "20% off all rides in June",
"startDate": "2024-06-01T00:00:00",
"endDate": "2024-06-30T23:59:59",
"budget": 10000.00,
"targetSegmentIds": [1, 2, 3],
"status": "DRAFT"
}
```
#### Promo Codes
```
http
POST    /api/v1/promo-codes                  # Generate promo code
GET     /api/v1/promo-codes                  # List promo codes
POST    /api/v1/promo-codes/validate         # Validate promo code
GET     /api/v1/promo-codes/{code}           # Get code details
POST    /api/v1/promo-codes/bulk             # Bulk generate codes
PUT     /api/v1/promo-codes/{code}/status    # Update code status
DELETE  /api/v1/promo-codes/{code}           # Delete promo code
GET     /api/v1/promo-codes/campaign/{id}    # Get codes by campaign
```
**Request Example - Generate Promo Code:**
```
json
{
"campaignId": 1,
"code": "SUMMER20",
"discountType": "PERCENTAGE",
"discountValue": 20.0,
"maxUsageCount": 1000,
"maxUsagePerUser": 1,
"expirationDate": "2024-06-30T23:59:59"
}
```
**Request Example - Validate Promo Code:**
```
json
{
"code": "SUMMER20",
"userId": "user123",
"rideAmount": 25.00
}
```
#### Usage Tracking
```
http
POST    /api/v1/usage/redeem                 # Redeem promo code
GET     /api/v1/usage/history                # Get usage history
GET     /api/v1/usage/statistics             # Get usage statistics
GET     /api/v1/usage/user/{userId}          # Get user usage history
GET     /api/v1/usage/campaign/{campaignId}  # Get campaign usage stats
GET     /api/v1/usage/code/{code}            # Get code usage details
```
**Request Example - Redeem Code:**
```
json
{
"code": "SUMMER20",
"userId": "user123",
"rideId": "ride456",
"originalAmount": 25.00,
"discountedAmount": 20.00
}
```
### User Management APIs

#### User Segments
```
http
POST    /api/v1/segments                     # Create user segment
GET     /api/v1/segments                     # List segments
GET     /api/v1/segments/{id}                # Get segment details
PUT     /api/v1/segments/{id}                # Update segment
DELETE  /api/v1/segments/{id}                # Delete segment
POST    /api/v1/segments/{id}/users          # Add users to segment
DELETE  /api/v1/segments/{id}/users          # Remove users from segment
GET     /api/v1/segments/{id}/users          # List users in segment
```
**Request Example - Create Segment:**
```
json
{
"name": "Frequent Riders",
"description": "Users who take more than 10 rides per month",
"criteria": {
"minRidesPerMonth": 10,
"userStatus": "ACTIVE"
}
}
```
#### Blacklist Management
```
http
POST    /api/v1/blacklist                    # Add user to blacklist
GET     /api/v1/blacklist                    # Get blacklisted users
DELETE  /api/v1/blacklist/{userId}           # Remove from blacklist
GET     /api/v1/blacklist/check/{userId}     # Check blacklist status
PUT     /api/v1/blacklist/{userId}           # Update blacklist entry
```
**Request Example - Add to Blacklist:**
```
json
{
"userId": "user123",
"reason": "FRAUDULENT_ACTIVITY",
"duration": "PERMANENT",
"notes": "Multiple fake accounts detected"
}
```
#### Users Management
```
http
POST    /api/v1/users                        # Create user
GET     /api/v1/users                        # List users
GET     /api/v1/users/{id}                   # Get user details
PUT     /api/v1/users/{id}                   # Update user
DELETE  /api/v1/users/{id}                   # Delete user
GET     /api/v1/users/{id}/promotions        # Get user's promotions
GET     /api/v1/users/{id}/eligibility       # Check promotion eligibility
```
### Configuration APIs

#### Discount Rules
```
http
POST    /api/v1/rules                        # Create discount rule
GET     /api/v1/rules                        # List all rules
GET     /api/v1/rules/{id}                   # Get rule details
PUT     /api/v1/rules/{id}                   # Update rule
DELETE  /api/v1/rules/{id}                   # Delete rule
GET     /api/v1/rules/active                 # Get active rules
POST    /api/v1/rules/{id}/activate          # Activate rule
POST    /api/v1/rules/{id}/deactivate        # Deactivate rule
```
**Request Example - Create Discount Rule:**
```
json
{
"name": "Weekend Discount",
"ruleType": "PERCENTAGE",
"discountValue": 15.0,
"priority": 1,
"conditions": {
"daysOfWeek": ["SATURDAY", "SUNDAY"],
"minRideAmount": 15.00,
"applicableSegments": [1, 2]
}
}
```
#### Metadata
```
http
GET     /api/v1/metadata                     # Get system metadata
PUT     /api/v1/metadata                     # Update metadata
GET     /api/v1/metadata/{key}               # Get specific metadata
POST    /api/v1/metadata                     # Create metadata entry
DELETE  /api/v1/metadata/{key}               # Delete metadata
```
## Promotion Workflow

### 1. Campaign Setup Phase
1. **Create Campaign**
   - Define campaign objectives and budget
   - Set start and end dates
   - Configure campaign parameters

2. **Define Target Segments**
   - Identify user segments for targeting
   - Set segment criteria
   - Validate segment sizes

3. **Configure Discount Rules**
   - Create discount rules
   - Set rule conditions and priorities
   - Define discount amounts/percentages

4. **Generate Promo Codes**
   - Generate unique codes
   - Associate codes with campaign
   - Set usage limits and expiration

### 2. User Targeting Phase
1. **Segment Assignment**
   - System assigns users to segments
   - Updates segment membership dynamically
   - Tracks segment changes

2. **Eligibility Verification**
   - Check user blacklist status
   - Verify segment membership
   - Validate user account status

3. **Code Distribution**
   - Send codes to eligible users
   - Track code distribution
   - Log distribution events

### 3. Promotion Application Phase
1. **Code Submission**
   - User enters promo code at checkout
   - System receives validation request

2. **Validation Process**
   - Verify code exists and is active
   - Check code expiration
   - Validate user eligibility
   - Check usage limits
   - Verify blacklist status

3. **Discount Calculation**
   - Apply discount rules
   - Calculate final amount
   - Check maximum discount caps
   - Handle rule conflicts

4. **Code Redemption**
   - Record code usage
   - Update usage counters
   - Apply discount to transaction
   - Send confirmation

### 4. Monitoring and Analytics Phase
1. **Real-time Tracking**
   - Monitor redemption rates
   - Track budget consumption
   - Alert on anomalies

2. **Performance Analysis**
   - Calculate campaign ROI
   - Analyze user behavior
   - Generate usage reports
   - Identify trends

3. **Optimization**
   - Adjust campaigns based on data
   - Update segment criteria
   - Modify discount rules
   - Extend or terminate campaigns

## Technical Architecture

### Application Stack
- **Framework**: Spring Boot 3.x
- **Language**: Java 21
- **Build Tool**: Gradle
- **ORM**: Spring Data JPA with Hibernate
- **API Style**: RESTful APIs
- **Documentation**: Swagger/OpenAPI

### Database Layer
- **Database**: PostgreSQL 13+
- **Connection Pooling**: HikariCP
- **Schema Management**: 
  - Hibernate DDL (development)
  - Flyway migrations (production)
- **Schema**: Dedicated 'promo' schema
- **Features**:
  - ACID transactions
  - Foreign key constraints
  - Indexes for performance
  - Audit columns

### Caching Architecture
- **Technology**: Redis Cluster 6+
- **Client**: Lettuce
- **Configuration**:
  - Three-node cluster setup
  - Master-slave replication
  - Automatic failover
  - 3-second timeout
  - Password protection
- **Cache Strategy**:
  - Cache-aside pattern
  - TTL-based expiration
  - Distributed locks
  - Session storage

### Message Queue Architecture
- **Platform**: Apache Kafka 2.8+
- **Consumer Configuration**:
  - Group ID: `promo-service-group`
  - Auto-offset reset: earliest
  - String deserializers
- **Producer Configuration**:
  - String serializers
  - Acknowledgment: all
- **Topics**:
  - `user.created`: New user events
  - `promo.redeemed`: Code redemption events
  - `campaign.updated`: Campaign changes
- **Features**:
  - Guaranteed message delivery
  - Event replay capability
  - Consumer group management

### Storage Service
- **Supported Providers**:
  - MinIO (default)
  - AWS S3
- **Configuration**:
  - Bucket: `ride-share`
  - Max file size: 5MB
  - Secure key authentication
- **Use Cases**:
  - Campaign images
  - Report exports
  - User documents

### Security Layer
- **Authentication**: JWT-based
- **Token Management**:
  - Access tokens: 7 days (configurable)
  - Refresh tokens: 30 days (configurable)
  - HS512 algorithm
- **Security Features**:
  - Stateless authentication
  - Role-based access control (RBAC)
  - API endpoint protection
  - Request validation
  - SQL injection prevention
  - XSS protection

### Logging and Monitoring
- **Logging**: SLF4J with Logback
- **Monitoring**: Spring Boot Actuator
- **Metrics**: Micrometer
- **Health Checks**:
  - Database connectivity
  - Redis availability
  - Kafka connectivity
  - Storage service

## Configuration

### Database Configuration
```
yaml
spring:
datasource:
url: jdbc:postgresql://${SPRING_POSTGRES_HOST:192.168.61.152}:${SPRING_POSTGRES_PORT:5000}/${SPRING_POSTGRES_DB:promoservice}
username: ${SPRING_POSTGRES_USERNAME:pgdbadmin}
password: ${SPRING_POSTGRES_PASSWORD:*****}
jpa:
hibernate:
ddl-auto: update
```
**Environment Variables:**
- `SPRING_POSTGRES_HOST`: Database host (default: 192.168.61.152)
- `SPRING_POSTGRES_PORT`: Database port (default: 5000)
- `SPRING_POSTGRES_DB`: Database name (default: promoservice)
- `SPRING_POSTGRES_USERNAME`: Database username
- `SPRING_POSTGRES_PASSWORD`: Database password

### Redis Configuration
```
yaml
spring:
data:
redis:
password: ${SPRING_REDIS_PASSWORD:password}
timeout: 3s
client-type: lettuce
cluster:
nodes:
- ${SPRING_REDIS_NODE_A:10.0.0.11:7000}
- ${SPRING_REDIS_NODE_B:10.0.0.12:7000}
- ${SPRING_REDIS_NODE_C:10.0.0.13:7000}
```
**Environment Variables:**
- `SPRING_REDIS_PASSWORD`: Redis password
- `SPRING_REDIS_NODE_A/B/C`: Redis cluster node addresses

### Kafka Configuration
```
yaml
spring:
kafka:
bootstrap-servers: ${SPRING_KAFKA_HOST:localhost}:${SPRING_KAFKA_PORT:9092}
consumer:
group-id: ${SPRING_KAFKA_CONSUMER_GROUP_ID:promo-service-group}
auto-offset-reset: earliest
topics:
userCreated: ${USER_CREATED_TOPIC:user.created}
```
**Environment Variables:**
- `SPRING_KAFKA_HOST`: Kafka broker host
- `SPRING_KAFKA_PORT`: Kafka broker port
- `SPRING_KAFKA_CONSUMER_GROUP_ID`: Consumer group ID
- `USER_CREATED_TOPIC`: User creation topic name

### Storage Configuration
```
yaml
storage:
config:
url: ${STORAGE_URL:http://192.168.61.65:9000/}
access-key: ${STORAGE_ACCESS_KEY:*****}
secret-key: ${STORAGE_SECRET_KEY:*****}
bucket-name: ${STORAGE_BUCKET_NAME:ride-share}
service-name: ${STORAGE_SERVICE_NAME:MINIO}
max-file-size: ${STORAGE_MAX_FILE_SIZE:5242880}
```
**Environment Variables:**
- `STORAGE_URL`: Storage service URL
- `STORAGE_ACCESS_KEY`: Access key for authentication
- `STORAGE_SECRET_KEY`: Secret key for authentication
- `STORAGE_BUCKET_NAME`: Bucket name
- `STORAGE_SERVICE_NAME`: Service type (MINIO or AWS_S3)
- `STORAGE_MAX_FILE_SIZE`: Maximum file size in bytes

### Security Configuration
```
yaml
jwt:
secret-key: ${JWT_SECRET_KEY:*****}
access-token-expiration: ${JWT_ACCESS_TOKEN_EXP:604800000}
refresh-token-expiration: ${JWT_REFRESH_TOKEN_EXP:2592000000}
```
**Environment Variables:**
- `JWT_SECRET_KEY`: Secret key for JWT signing
- `JWT_ACCESS_TOKEN_EXP`: Access token expiration (ms)
- `JWT_REFRESH_TOKEN_EXP`: Refresh token expiration (ms)

### Flyway Configuration
```
yaml
spring:
flyway:
enabled: false
create-schemas: true
default-schema: promo
schemas: promo
baseline-on-migrate: true
```
## Getting Started

### Prerequisites
- **Java**: JDK 21 or higher
- **PostgreSQL**: Version 13 or higher
- **Redis**: Version 6 or higher (cluster setup)
- **Apache Kafka**: Version 2.8 or higher
- **MinIO** or **AWS S3**: For file storage
- **Gradle**: 7.x or higher

### Installation Steps

1. **Clone the Repository**
```
bash
git clone <repository-url>
cd promo_engine
```
2. **Configure Environment Variables**
```
bash
# Create .env file or export variables
export SPRING_POSTGRES_HOST=localhost
export SPRING_POSTGRES_PORT=5432
export SPRING_POSTGRES_DB=promoservice
export SPRING_POSTGRES_USERNAME=postgres
export SPRING_POSTGRES_PASSWORD=your_password

export SPRING_REDIS_PASSWORD=your_redis_password
export SPRING_REDIS_NODE_A=localhost:7000
export SPRING_REDIS_NODE_B=localhost:7001
export SPRING_REDIS_NODE_C=localhost:7002

export SPRING_KAFKA_HOST=localhost
export SPRING_KAFKA_PORT=9092

export STORAGE_URL=http://localhost:9000
export STORAGE_ACCESS_KEY=your_access_key
export STORAGE_SECRET_KEY=your_secret_key

export JWT_SECRET_KEY=your_jwt_secret_key
```
3. **Build the Application**
```
bash
# Using Gradle wrapper
./gradlew clean build

# Skip tests
./gradlew clean build -x test
```
4. **Run Database Migrations** (if Flyway is enabled)
```
bash
./gradlew flywayMigrate
```
5. **Run the Application**
```
bash
# Using Gradle
./gradlew bootRun

# Using JAR
java -jar build/libs/promo_engine-1.0.0.jar
```
6. **Verify Installation**
```
bash
# Check health endpoint
curl http://localhost:8080/actuator/health

# Access Swagger UI
open http://localhost:8080/swagger-ui.html
```
### Docker Setup

1. **Build Docker Image**
```
bash
docker build -t promotion-service:latest .
```
2. **Run with Docker Compose**
```
bash
docker-compose up -d
```
**docker-compose.yml example:**
```
yaml
version: '3.8'

services:
postgres:
image: postgres:13
environment:
POSTGRES_DB: promoservice
POSTGRES_USER: postgres
POSTGRES_PASSWORD: password
ports:
- "5432:5432"

redis:
image: redis:6-alpine
command: redis-server --requirepass password
ports:
- "6379:6379"

kafka:
image: confluentinc/cp-kafka:latest
environment:
KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
ports:
- "9092:9092"

promo-service:
image: promotion-service:latest
environment:
SPRING_POSTGRES_HOST: postgres
SPRING_REDIS_NODE_A: redis:6379
SPRING_KAFKA_HOST: kafka
ports:
- "8080:8080"
depends_on:
- postgres
- redis
- kafka
```
## Deployment

### Production Deployment

#### Kubernetes Deployment

**deployment.yaml:**
```
yaml
apiVersion: apps/v1
kind: Deployment
metadata:
name: promotion-service
spec:
replicas: 3
selector:
matchLabels:
app: promotion-service
template:
metadata:
labels:
app: promotion-service
spec:
containers:
- name: promotion-service
image: promotion-service:1.0.0
ports:
- containerPort: 8080
env:
- name: SPRING_POSTGRES_HOST
valueFrom:
configMapKeyRef:
name: promo-config
key: postgres-host
- name: SPRING_POSTGRES_PASSWORD
valueFrom:
secretKeyRef:
name: promo-secrets
key: postgres-password
```
#### Health Checks
The application provides health endpoints for monitoring:
```
http
GET /actuator/health              # Overall health status
GET /actuator/health/liveness     # Liveness probe
GET /actuator/health/readiness    # Readiness probe
GET /actuator/health/db           # Database health
GET /actuator/health/redis        # Redis health
GET /actuator/health/kafka        # Kafka health
```
#### Monitoring
- **Metrics Endpoint**: `/actuator/metrics`
- **Prometheus**: `/actuator/prometheus`
- **Application Info**: `/actuator/info`

### Performance Tuning

#### JVM Options
```
bash
java -Xms2g -Xmx4g \
-XX:+UseG1GC \
-XX:MaxGCPauseMillis=200 \
-jar build/libs/promo_engine-1.0.0.jar
```
#### Connection Pool
```
yaml
spring:
datasource:
hikari:
maximum-pool-size: 20
minimum-idle: 5
connection-timeout: 30000
```
## Dependencies

### Core Dependencies
- **Spring Boot Starter Web**: RESTful web services
- **Spring Boot Starter Data JPA**: Database access
- **Spring Boot Starter Data Redis**: Redis caching
- **Spring Kafka**: Kafka integration
- **Spring Boot Starter Security**: Security features
- **Spring Boot Starter Validation**: Request validation

### Database
- **PostgreSQL Driver**: JDBC driver
- **Flyway Core**: Database migrations
- **HikariCP**: Connection pooling

### Caching
- **Lettuce**: Redis client
- **Spring Data Redis**: Redis integration

### Messaging
- **Spring Kafka**: Kafka client
- **Jackson**: JSON serialization

### Storage
- **MinIO Client**: MinIO SDK
- **AWS S3 SDK**: S3 compatibility

### Security
- **JJWT**: JWT token handling
- **Spring Security**: Authentication/authorization

### Utilities
- **Lombok**: Boilerplate code reduction
- **MapStruct**: Object mapping
- **Apache Commons**: Utility functions

### Testing
- **JUnit 5**: Unit testing
- **Mockito**: Mocking framework
- **TestContainers**: Integration testing
- **REST Assured**: API testing

### Development
- **Spring Boot DevTools**: Development utilities
- **SpringDoc OpenAPI**: API documentation

## Contributing

### Development Workflow

1. **Fork the Repository**
```
bash
git clone <your-fork-url>
cd promo_engine
```
2. **Create Feature Branch**
```
bash
git checkout -b feature/your-feature-name
```
3. **Make Changes**
- Write clean, maintainable code
- Follow coding standards
- Add unit tests
- Update documentation

4. **Run Tests**
```
bash
./gradlew test
./gradlew integrationTest
```
5. **Commit Changes**
```
bash
git add .
git commit -m "feat: add new feature description"
```
6. **Push to Fork**
```
bash
git push origin feature/your-feature-name
```
7. **Create Pull Request**
- Provide clear description
- Reference related issues
- Ensure CI passes

### Coding Standards
- Follow Java naming conventions
- Use meaningful variable names
- Write comprehensive JavaDoc
- Keep methods small and focused
- Use design patterns appropriately
- Handle exceptions properly

### Code Review Process
- All code requires review
- At least one approval needed
- CI must pass
- Code coverage maintained

### Testing Guidelines
- Write unit tests for all logic
- Add integration tests for APIs
- Maintain 80%+ code coverage
- Use meaningful test names
- Mock external dependencies

## Support and Documentation

### API Documentation
Access interactive API documentation at:
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI Spec**: `http://localhost:8080/v3/api-docs`

### Logging
Logs are available in:
- **Console**: Standard output
- **File**: `logs/promotion-service.log`
- **Level**: Configurable via `logging.level.*`

### Troubleshooting

#### Common Issues

**Database Connection Failed**
```
bash
# Check database is running
psql -h localhost -U postgres -d promoservice

# Verify credentials
echo $SPRING_POSTGRES_PASSWORD
```
**Redis Connection Failed**
```
bash
# Test Redis connection
redis-cli -h localhost -p 6379 -a password ping

# Check cluster status
redis-cli -c -h localhost -p 7000 cluster info
```
**Kafka Connection Failed**
```
bash
# List Kafka topics
kafka-topics.sh --list --bootstrap-server localhost:9092

# Check consumer groups
kafka-consumer-groups.sh --bootstrap-server localhost:9092 --list
```
### Contact
For support and questions:
- **Email**: akhlaq.rifat@technonext.com

## License

Proprietary - All rights reserved

---

**Version**: 1.0.0  
**Last Updated**: 2025-11-01
**Maintained By**: Promotion Service Team

---