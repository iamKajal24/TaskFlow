# TaskFlow

TaskFlow is a task management web application built with Spring Boot. I created this project to get practical experience with backend development and to understand how Redis caching works in a real application.

Users can create and manage tasks, set priorities and due dates, track task status, and view task statistics through a dashboard.

A major part of this project was implementing Redis caching and handling situations where Redis becomes unavailable.

## Screenshots

### Dashboard

![Dashboard](screenshots/dashboard.png)

### Dashboard - Additional View

![Dashboard Additional View](screenshots/dashboard-2.png)

### Task List

![Task List](screenshots/task-list.png)

### Task List - Additional View

![Task List Additional View](screenshots/task-list-2.png)

### Dark Mode

![Dark Mode](screenshots/dark-mode.png)

Screenshots will be added to the `screenshots` folder.

## Features

- Create, view, update, and delete tasks
- Set task status and priority
- Add due dates to tasks
- Search tasks
- Filter tasks by status
- Sort tasks using different options
- Paginated task listing
- Dashboard with task statistics
- Form validation
- Responsive interface
- Dark mode
- Redis caching with a configured TTL
- Cache eviction when task data changes
- Redis availability monitoring and recovery handling

## Tech Stack

**Backend**

- Java 21
- Spring Boot
- Spring MVC
- Spring Data JPA
- Spring Data Redis
- Spring Cache
- Hibernate

**Database and Caching**

- MySQL
- Redis

**Frontend**

- Thymeleaf
- Tailwind CSS

**Build Tool**

- Maven

## Project Structure

```text
Taskflow/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── in/kajalCoder/taskflow/
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── dto/
│   │   │       ├── entity/
│   │   │       ├── enums/
│   │   │       ├── exception/
│   │   │       ├── repository/
│   │   │       └── service/
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       ├── application.properties
│   │       └── application-prod.properties
│   └── test/
├── screenshots/
├── pom.xml
└── README.md
```

## Redis Implementation

Redis is used as a caching layer to reduce repeated database queries for selected task and dashboard operations.

### Cache Configuration

| Setting            | Value                             |
| ------------------ | --------------------------------- |
| Cache names        | `tasks`, `dashboard`              |
| Default TTL        | 10 minutes                        |
| Null value caching | Disabled                          |
| Key serializer     | StringRedisSerializer             |
| Value serializer   | GenericJacksonJsonRedisSerializer |

### Cached Operations

| Method                      | Cache     | Cache key             |
| --------------------------- | --------- | --------------------- |
| `getAllTasks()`             | tasks     | `all`                 |
| `getTotalTasksCount()`      | tasks     | `totalTasks`          |
| `getTasksCountByStatus()`   | dashboard | `status-{status}`     |
| `getTasksCountByPriority()` | dashboard | `priority-{priority}` |
| `getOverdueTasksCount()`    | dashboard | `overdueTasks`        |
| `getRecentTasks()`          | dashboard | `recentTasks`         |

### Cache Invalidation

When task data changes, the relevant cached entries are evicted:

- Creating a task clears the task and dashboard caches.
- Updating a task evicts its individual cache entry, the task list cache, and dashboard entries.
- Deleting a task evicts its individual entry, task list, total task count, and dashboard entries.

### Redis Failure Handling

I also implemented failure handling so the application does not rely entirely on Redis.

- A custom `CacheErrorHandler` handles Redis cache operation errors.
- `FailSafeRedisCache` allows cache operations to fall back to the underlying data loader when Redis is unavailable.
- `RedisAvailabilityService` tracks Redis availability.
- `RedisRecoveryMonitor` periodically checks the Redis connection.
- When Redis recovers, application caches are cleared to avoid reusing potentially stale cached data.

MySQL remains the primary database. Redis is only used for caching.

## Environment Variables

The production profile uses environment variables for database and Redis configuration.

| Variable      | Purpose                           |
| ------------- | --------------------------------- |
| `DB_URL`      | MySQL connection URL              |
| `DB_USERNAME` | MySQL username                    |
| `DB_PASSWORD` | MySQL password                    |
| `REDIS_HOST`  | Redis server hostname             |
| `REDIS_PORT`  | Redis server port (default: 6379) |

Do not commit actual database credentials or passwords to GitHub.

## Getting Started

### Prerequisites

Make sure you have these installed:

- Java 21
- MySQL
- Redis
- Maven

### Database Setup

Create a MySQL database:

```sql
CREATE DATABASE taskflow_db;
```

For the development configuration, set:

- `DB_USERNAME`
- `DB_PASSWORD`

The default development database URL is:

```text
jdbc:mysql://localhost:3306/taskflow_db
```

### Redis Setup

Make sure your Redis server is running on port `6379`.

Check the connection using:

```bash
redis-cli ping
```

A successful connection should return:

```text
PONG
```

### Run the Application

Clone the repository:

```bash
git clone <repository-url>
```

Go to the project directory:

```bash
cd Taskflow
```

Run the application:

```bash
mvn spring-boot:run
```

Open the application in your browser:

```text
http://localhost:8080
```

### Production Profile

For production configuration, activate the `prod` profile:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

Make sure all production environment variables are configured before starting the application.

## Running Tests

To run the project tests:

```bash
mvn clean test
```

## What I Learned

While building TaskFlow, I got practical experience with Spring Boot, database operations, caching, and application error handling.

Working with Redis helped me understand cache hits and misses, TTL, cache eviction, and how an application can continue working when its caching layer becomes unavailable.

This project is part of my backend development learning journey, and I plan to improve it as I learn more.
