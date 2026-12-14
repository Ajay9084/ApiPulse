# API Pulse — API Monitoring & Incident Management Platform

A backend system for monitoring API availability and performance, detecting service failures, and managing incident lifecycles.

API Pulse enables users to organize monitored APIs into projects, configure health checks, track execution results, identify failures, and analyze service reliability through project-level analytics.

Built with Java, Spring Boot and PostgreSQL, the platform focuses on reliable scheduled execution, persistent monitoring history, incident lifecycle management, and secure multi-organization access.

---

## Overview

API Pulse provides a centralized backend for managing and monitoring external HTTP APIs.

The system periodically executes configured health checks and evaluates responses against endpoint-specific expectations. Each execution is persisted with its HTTP status, response time and execution outcome.

When a check fails, the platform creates an incident while preventing duplicate active incidents. When monitoring detects recovery, the corresponding incident can be resolved.

Historical monitoring data is also used to calculate uptime, failure rates, response-time trends and endpoint-level performance metrics.

## Core Capabilities

### API Monitoring
- Register HTTP endpoints under individual projects.
- Configure HTTP methods, headers, request bodies and expected status codes.
- Configure request timeouts and monitoring intervals.
- Execute scheduled health checks.
- Capture HTTP status codes, response times and execution outcomes.
- Persist monitoring results for historical analysis.

### Incident Lifecycle Management
- Detect endpoint failures through monitoring results.
- Automatically create incidents for detected failures.
- Prevent duplicate active incidents for the same monitored failure context.
- Track incident status and lifecycle.
- Resolve incidents when monitoring detects successful recovery.

### Project & Organization Management
- Manage organizations and their members.
- Associate users with organizations and assign roles.
- Create and manage projects within organizations.
- Organize monitored endpoints by project.
- Enforce organization membership checks for project-level analytics.

### Analytics & Performance Insights
- Calculate project uptime and failure rates.
- Aggregate successful and failed monitoring checks.
- Calculate average response times.
- Retrieve historical response-time measurements.
- Compare monitoring performance across individual endpoints.
- Support configurable reporting periods: 24 hours, 7 days and 30 days.

### Authentication & Security
- JWT-based authentication.
- Spring Security integration.
- BCrypt password hashing.
- Protected REST endpoints.
- Organization membership-based authorization for project analytics.

### Alert Rule Management
- Manage alert rules.
- Enable and disable alert rules.
- Maintain configurable alert settings through backend APIs.

---

## Architecture

API Pulse follows a layered architecture that separates HTTP request handling, business logic, persistence and security responsibilities.

```text
                    Client Application
                           |
                           v
                    REST Controllers
                           |
                           v
                      Service Layer
                           |
              +------------+------------+
              |                         |
              v                         v
       Repository Layer          Security Layer
              |
              v
          PostgreSQL
```

**Background monitoring execution**

```text
Monitoring Configuration
          |
          v
   Scheduled Execution
          |
          v
    HTTP Health Check
          |
          v
   Response Evaluation
          |
          v
    Persist Result
          |
          v
   Failure Detection
          |
          v
   Incident Management
```

The monitoring workflow is separated from ordinary API request handling so that scheduled checks can execute independently of user requests.

## Technology Stack

| Category | Technology |
|---|---|
| Language | Java |
| Backend Framework | Spring Boot |
| Security | Spring Security |
| Authentication | JSON Web Tokens (JWT) |
| Password Hashing | BCrypt |
| Persistence | Spring Data JPA |
| ORM | Hibernate |
| Database | PostgreSQL |
| Database Migration | Flyway (if configured in the project) |
| Build Tool | Apache Maven |
| API Architecture | REST |

## Project Structure

The backend is organized into feature-oriented packages.

```text
src/main/java/com/example/ApiPulse/
│
├── auth/
│   └── security/
│
├── config/
│
├── organization/
│
├── project/
│
├── endpoint/
│
├── monitoring/
│
├── incident/
│
├── alert/
│
└── analytics/
```

Each feature module is responsible for its own domain logic, API operations and persistence interactions, following the application's layered design.

*The structure above is a logical overview; see the source tree for the exact implementation.*

---

## Analytics API

API Pulse exposes project-level analytics through the following REST endpoints.

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/v1/analytics/projects/{projectId}/overview` | Aggregated project monitoring metrics |
| GET | `/api/v1/analytics/projects/{projectId}/response-time` | Historical response-time data |
| GET | `/api/v1/analytics/projects/{projectId}/endpoints` | Endpoint-level performance metrics |

### Supported Query Parameters

`period`

| Value | Reporting window |
|---|---|
| `24h` | Last 24 hours |
| `7d` | Last 7 days |
| `30d` | Last 30 days |

Example request:

```http
GET /api/v1/analytics/projects/1/overview?period=24h
Authorization: Bearer <access_token>
```

### Example Response

```json
{
  "totalChecks": 26,
  "successfulChecks": 26,
  "failedChecks": 0,
  "uptimePercentage": 100.0,
  "failureRate": 0.0,
  "averageResponseTime": 1230.58
}
```

The analytics endpoints validate project access through organization membership before returning project-level monitoring data.

---

## Getting Started

### Prerequisites

- JDK 21
- Apache Maven
- PostgreSQL
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/Ajay9084/ApiPulse-Backend.git
cd ApiPulse-Backend
```

### 2. Create the Database

Create a PostgreSQL database:

```sql
CREATE DATABASE apipulse_db;
```

### 3. Configure Environment

Configure the following application properties using your local credentials:

```properties
spring.application.name=ApiPulse

spring.datasource.url=jdbc:postgresql://localhost:5432/apipulse_db
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

Also configure the JWT secret and any other required application properties.

Keep credentials and secrets outside version control.

### 4. Build the Application

```bash
mvn clean install
```

### 5. Run the Application

```bash
mvn spring-boot:run
```

The application runs on port `8080` by default, unless configured otherwise.

Backend base URL:

```text
http://localhost:8080
```

---

## Frontend Integration

The backend exposes REST APIs consumed by the API Pulse frontend built with React and Vite.

During local development:

| Application | URL |
|---|---|
| Frontend | `http://localhost:5173` |
| Backend | `http://localhost:8080` |

JWT authentication is used for protected API requests. Cross-origin access is configured for the local frontend development origin.

---

## Engineering Considerations

The implementation focuses on several backend engineering concerns:

- **Persistent execution history:** Monitoring results are stored for historical analysis rather than relying only on the latest health-check state.
- **Incident deduplication:** Existing active incidents are considered before creating new incidents for repeated failures.
- **Recovery handling:** Successful monitoring results participate in incident resolution.
- **Access control:** Project-level analytics validates organization membership before exposing project data.
- **Configurable monitoring:** Monitoring intervals and endpoint-specific expectations are configurable.
- **Aggregated analytics:** Project and endpoint metrics are calculated from persisted monitoring results.

---

## Roadmap

- Notification delivery through email and external integrations.
- Expanded incident investigation and reporting.
- Additional monitoring analytics and historical comparisons.
- Production deployment and operational observability.
- Further improvements to monitoring execution and scalability.

---

## Author

**Ajay Patidar**

GitHub: [@Ajay9084](https://github.com/Ajay9084)

---

*API Pulse — Reliable API monitoring through persistent health checks, actionable incidents and performance analytics.*
