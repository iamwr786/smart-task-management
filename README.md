# TaskFlow – Smart Task Management System

A full-stack task management application built using **Spring Boot, Spring Security, JWT Authentication, MySQL, and Thymeleaf**.

TaskFlow helps users manage their daily tasks efficiently with secure authentication, task tracking, dashboard statistics, search, filtering, and sorting.

## 🚀 Features

### 1. User Authentication
- User registration and login
- JWT-based authentication
- Password encryption using BCrypt
- User-specific data access
- User profile management

### 2. Task Management
- Create new tasks
- View all personal tasks
- Update existing tasks
- Delete tasks
- Update task status
- Set task priority and due dates

### 3. Dashboard
- Total tasks
- Pending tasks
- In-progress tasks
- Completed tasks
- Overdue tasks

### 4. Search, Filter & Sorting
- Search tasks by title
- Filter tasks by status
- Filter tasks by priority
- Sort tasks by due date

### 5. Workflow Automation
- Scheduled overdue task checks
- Scheduled due-tomorrow task checks
- Console-based task reminders

### 6. Frontend
- Modern purple-themed TaskFlow dashboard
- Responsive user interface
- Login and registration pages
- Task creation and management interface

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Backend programming |
| Spring Boot | Backend framework |
| Spring Security | Application security |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| JWT | Authentication |
| BCrypt | Password encryption |
| MySQL | Database |
| HTML | Frontend structure |
| CSS | Styling |
| JavaScript | Frontend functionality |
| Thymeleaf | Server-side templates |
| Maven | Dependency management |
| Git & GitHub | Version control |

## 📁 Project Structure

```text
smart-task-management/
│
├── src/
│   ├── main/
│   │   ├── java/com/taskmanagement/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── exception/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   └── service/
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/
│   │       │   └── js/
│   │       ├── templates/
│   │       └── application.properties
│   │
│   └── test/
│
├── .gitignore
├── pom.xml
├── mvnw
└── mvnw.cmd
```

## ⚙️ Installation & Setup

### Prerequisites

- Java JDK 17 or later
- MySQL 8
- Git
- VS Code or IntelliJ IDEA

### Step 1: Clone Repository

```bash
git clone https://github.com/iamwr786/smart-task-management.git
```

### Step 2: Open Project

```bash
cd smart-task-management
```

### Step 3: Create MySQL Database

Open MySQL and execute:

```sql
CREATE DATABASE smart_task_db;
```

### Step 4: Configure Environment Variables

The application uses environment variables to protect database credentials and JWT secrets.

**Windows PowerShell:**

```powershell
$env:DB_PASSWORD = Read-Host "Enter MySQL password"
```

Generate a secure JWT secret:

```powershell
$jwtBytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($jwtBytes)
$env:JWT_SECRET = [Convert]::ToBase64String($jwtBytes)
$rng.Dispose()
```

### Step 5: Run Application

```powershell
.\mvnw.cmd spring-boot:run
```

### Step 6: Open Application

```text
http://localhost:8080
```

Registration:

```text
http://localhost:8080/register
```

Login:

```text
http://localhost:8080/login
```

Dashboard:

```text
http://localhost:8080/dashboard
```

## 🔗 REST API Endpoints

### Authentication APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/users/register` | Register user |
| POST | `/api/users/login` | Login user |
| GET | `/api/users/profile` | Get user profile |

### Task APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/tasks` | Create task |
| GET | `/api/tasks` | Get user tasks |
| GET | `/api/tasks/{id}` | Get task by ID |
| PUT | `/api/tasks/{id}` | Update task |
| DELETE | `/api/tasks/{id}` | Delete task |
| GET | `/api/tasks/search?keyword=Java` | Search tasks |
| GET | `/api/tasks/filter/status?status=PENDING` | Filter by status |
| GET | `/api/tasks/filter/priority?priority=HIGH` | Filter by priority |
| GET | `/api/tasks/sort/due-date` | Sort by due date |

### Dashboard API

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/dashboard` | Get dashboard statistics |

**Authentication:** Protected APIs require a JWT token in the Authorization header.

```text
Authorization: Bearer YOUR_JWT_TOKEN
```
## 📸 Application Screenshots

### Dashboard Overview
![TaskFlow Dashboard](screenshots/dashboard-overview.png)

### Task Management
![Task Creation and My Tasks](screenshots/dashboard-tasks.png)

## 🔐 Security

- JWT-based stateless authentication
- BCrypt password hashing
- Protected API endpoints
- User-specific task access
- Backend input validation
- Environment-based secret configuration

## 🗄️ Database

**Database:** MySQL

Main entities:

- User
- Task

Task priorities:

- LOW
- MEDIUM
- HIGH

Task statuses:

- PENDING
- IN_PROGRESS
- COMPLETED

## 🤖 Workflow Automation

TaskFlow uses scheduled jobs to check:

- Overdue tasks daily
- Tasks due tomorrow daily

These reminders are currently logged in the application console.

## 👨‍💻 Author

**Waseem Raza**

GitHub: https://github.com/iamwr786

Project Repository: https://github.com/iamwr786/smart-task-management

## 🏗️ System Architecture

## 🏗️ System Architecture

```mermaid
flowchart TD
    A[User / Browser] --> B[HTML CSS JavaScript]
    B --> C[Spring Boot Controllers]
    C --> D[Spring Security]
    D --> E[JWT Authentication]
    E --> F[Service Layer]
    F --> G[Spring Data JPA Repository]
    G --> H[(MySQL Database)]
    F --> I[Dashboard Statistics]
    J[Task Scheduler] --> F


**Is diagram mein:**
- Browser: User interface
- Controller: API requests handle karta hai
- Spring Security + JWT: Authentication
- Service: Business logic
- Repository: Database operations
- MySQL: Data storage
- Scheduler: Automatic task checks

Save karne ke baad mujhe `ho gaya` likhna. Phir GitHub par push karenge.

---

⭐ If you find this project useful, consider giving it a star!

**Built with Java, Spring Boot, and dedication.**

