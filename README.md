# TaskFlow

TaskFlow is a task management application built with Spring Boot, MySQL, and Redis. It provides a simple interface to manage tasks, track their progress, and organize work based on status, priority, and due dates.

The main focus of this project is implementing Redis caching with Spring Boot and handling Redis failures without making the application completely dependent on the cache.

## Screenshots

### Dashboard

![Dashboard](screenshots/dashboard.png)

![Dashboard Additional View](screenshots/dashboard-2.png)

### Task List

![Task List](screenshots/task-list.png)

![Task List Additional View](screenshots/task-list-2.png)

### Dark Mode

![Dark Mode](screenshots/dark-mode.png)

## Features

- Create, view, update, and delete tasks.
- Set task priorities: Low, Medium, and High.
- Track task status: To Do, In Progress, and Completed.
- Search tasks.
- Filter tasks by status.
- Sort tasks using different sorting options.
- Paginated task listing.
- Dashboard with task statistics.
- Overdue and recently created task information.
- Form validation and error handling.
- Responsive UI for desktop and mobile.
- Dark mode support.
- Redis caching for frequently accessed data.
- Cache invalidation when task data changes.
- Fallback to MySQL when Redis is unavailable.

## Tech Stack

| Technology        | Purpose                         |
| ----------------- | ------------------------------- |
| Java 21           | Programming language            |
| Spring Boot 4.1.1 | Backend framework               |
| Spring Data JPA   | Database operations             |
| Spring Data Redis | Redis integration               |
| Spring Cache      | Caching abstraction             |
| MySQL             | Primary database                |
| Redis             | In-memory cache                 |
| Thymeleaf         | Server-side rendering           |
| Tailwind CSS      | UI styling                      |
| JavaScript        | Frontend interactions           |
| Maven             | Build and dependency management |

## Redis Implementation

Redis is used as a cache layer to reduce repeated database queries for frequently accessed task and dashboard information.

MySQL remains the primary data store. Redis only stores cached results, so the application can continue fetching data from MySQL when Redis is unavailable.

### Cache Configuration

- Cache expiration: 10 minutes.
- Null values are not cached.
- Redis keys use String serialization.
- Cached values use JSON serialization.
- Cache operations are configured through Spring Cache.
- Redis connection and command timeouts are configured.
- Redis availability is monitored periodically.

### Cached Operations

| Method                      | Cache Name | Cache Key           |
| --------------------------- | ---------- | ------------------- |
| `getAllTasks()`             | tasks      | all                 |
| `getTotalTasksCount()`      | tasks      | totalTasks          |
| `getTasksCountByStatus()`   | dashboard  | status-{status}     |
| `getTasksCountByPriority()` | dashboard  | priority-{priority} |
| `getOverdueTasksCount()`    | dashboard  | overdueTasks        |
| `getRecentTasks()`          | dashboard  | recentTasks         |

### Cache Invalidation

Cached data must be refreshed when the underlying task data changes.

TaskFlow handles cache invalidation after create, update, and delete operations.

- **Create:** Clears task and dashboard caches.
- **Update:** Evicts the updated task, the all-tasks cache, and dashboard caches.
- **Delete:** Evicts the deleted task, all-tasks cache, total task count, and dashboard caches.

This prevents the application from displaying outdated cached information after task changes.

### Redis Failure Handling

Redis is an additional performance layer, not the primary database.

The project includes:

- `RedisAvailabilityService` to track Redis availability.
- `FailSafeRedisCache` to fall back to the underlying data loader when Redis is unavailable.
- `FailSafeRedisCacheManager` to provide fail-safe cache handling.
- `CacheErrorHandler` to handle and log cache operation failures.
- `RedisRecoveryMonitor` to periodically check Redis connectivity.

When Redis becomes unavailable, the application can continue retrieving data from MySQL. When Redis becomes available again, the recovery monitor clears application caches so fresh data can be loaded.

## Project Structure

```text
Taskflow/
│
├── src/
│   ├── main/
│   │   ├── java/in/kajalCoder/taskflow/
│   │   │   ├── config/
│   │   │   │   ├── FailSafeRedisCache.java
│   │   │   │   ├── FailSafeRedisCacheManager.java
│   │   │   │   ├── RedisAvailabilityService.java
│   │   │   │   ├── RedisConfig.java
│   │   │   │   └── RedisRecoveryMonitor.java
│   │   │   │
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── enums/
│   │   │   ├── exception/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   │       └── implementation/
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/
│   │       │   └── js/
│   │       ├── templates/
│   │       ├── application.properties
│   │       └── application-prod.properties
│   │
│   └── test/
│
├── screenshots/
├── package.json
├── package-lock.json
├── pom.xml
└── README.md
```

## Getting Started

### Prerequisites

Make sure you have the following installed:

- Java 21
- Maven (or use the included Maven Wrapper)
- MySQL
- Redis
- Node.js and npm (for frontend asset development)

### 1. Clone the Repository

```bash
git clone https://github.com/iamKajal24/TaskFlow.git
cd TaskFlow
```

### 2. Create the MySQL Database

Open MySQL and execute:

```sql
CREATE DATABASE taskflow_db;
```

### 3. Configure Environment Variables

The application reads database credentials from environment variables.

Set these variables before starting the application.

For Windows PowerShell:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
```

Replace the values with your own MySQL credentials.

### 4. Start Redis

Make sure Redis is running on `localhost:6379`.

For Ubuntu/WSL:

```bash
sudo service redis-server start
```

Check the Redis connection:

```bash
redis-cli ping
```

Expected output:

```text
PONG
```

### 5. Run the Application

From the project root:

```powershell
.\mvnw.cmd spring-boot:run
```

Open the application:

```text
http://localhost:8080
```

## Production Configuration

The project also includes `application-prod.properties` for production-oriented configuration.

It uses environment variables for database and Redis connection details.

Required environment variables:

| Variable      | Description                   |
| ------------- | ----------------------------- |
| `DB_URL`      | MySQL JDBC connection URL     |
| `DB_USERNAME` | MySQL username                |
| `DB_PASSWORD` | MySQL password                |
| `REDIS_HOST`  | Redis hostname                |
| `REDIS_PORT`  | Redis port (defaults to 6379) |

To run with the production profile:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

The production profile uses Hibernate's `validate` mode, so the database schema must already exist and match the application entities.

## Build

To compile the project:

```bash
mvn clean compile
```

To package the application:

```bash
mvn clean package
```

## What I Learned

While building TaskFlow, I worked on:

- Integrating Redis with Spring Boot.
- Using Spring Cache annotations.
- Configuring Redis serialization and TTL.
- Designing cache keys and cache invalidation.
- Handling cache failures without relying entirely on Redis.
- Monitoring Redis availability and recovery.
- Managing database operations with Spring Data JPA.
- Building server-rendered pages using Thymeleaf.
- Implementing validation, pagination, filtering, and sorting.

## Author

**Kajal Pandit**

GitHub: [iamKajal24](https://github.com/iamKajal24)
