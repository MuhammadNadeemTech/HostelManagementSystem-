# 🏠 Hostel Management System (Spring Boot · Thymeleaf · SQL Server)

A database-driven **web application** to manage a university hostel:
**students, rooms, employees and fee records**.

Built as a **Database Systems** semester project (May 2024) with
**Java 21, Spring Boot 3, Spring Data JPA, Spring Security, Thymeleaf** and **Microsoft SQL Server**.

---

## ✨ Features

### 🔐 Login and Roles (Spring Security)
- Login page with **BCrypt**-hashed passwords
- **Role-based access**: **Admin** can do everything; a **Warden** cannot open the Employees pages
- Logout, and an "Access Denied" page for blocked pages

### 📊 Dashboard
- Summary cards: students, rooms, available beds, employees, unpaid fees, pending amount
  (all from **one stored procedure** call)
- Table of **overdue fees** with days late

### 🎓 Students (CRUD)
- Add, view, edit, delete and search students
- **Room allocation**: only rooms with a free bed in the student's gender block are shown
- Validation: roll number (`22L-6501`), CNIC (`35202-1234567-1`), phone (`0300-1234567`), email

### 🛏️ Rooms (CRUD)
- Add, view, edit, delete rooms (Single / Double / Triple)
- Live occupancy from a **SQL view**: occupied beds, free beds, status (Empty / Partially Filled / Full)
- Filters: all, available, full, empty

### 👷 Employees (CRUD, Admin only)
- Add, view, edit, delete staff, filter by designation, total monthly salary

### 💰 Fees (CRUD)
- Add, view, edit, delete monthly fee records
- **Generate fees for a whole month** in one click (stored procedure)
- **Mark as paid** in one click (stored procedure)
- Overdue rows in **red**, paid rows in **green**; filters for paid, unpaid and overdue

---

## 🧱 Architecture

```
Browser (Thymeleaf pages + Bootstrap)
        │
        ▼
Controller   →  handles URLs, form validation (@Valid), messages
        │
        ▼
Service      →  business rules (room full? gender matches? duplicate CNIC?)
        │
        ▼
Repository   →  Spring Data JPA (entities)  +  JdbcTemplate (stored procedures)
        │
        ▼
SQL Server   →  tables, constraints, views, stored procedures, trigger
```

- **DTOs** (`StudentForm`, `RoomForm`, ...) receive form data, so entities are never bound directly to user input.
- Business rules are checked **twice**: in the **service layer** (friendly message) and in the **database**
  (CHECK constraints + trigger) as a safety net.

---

## 🗄️ Database Design

### ER Diagram (Chen notation)
![ER Diagram](docs/ER_Diagram.png)

### Relational Schema
![Relational Schema](docs/Relational_Schema.png)

### Relationships
| Relationship | Type | Rule |
|---|---|---|
| Block → Rooms | 1 : N | Every room belongs to one block |
| Block → Employees | 1 : N | Every employee works in one block |
| Room → Students | 1 : N | A student lives in **at most one** room (RoomID can be NULL). Deleting a room sets RoomID to NULL (`ON DELETE SET NULL`) |
| Student → Fees | 1 : N | One fee per student per month (`UNIQUE (StudentID, FeeMonth)`). Deleting a student deletes his fees (`ON DELETE CASCADE`) |

The schema is in **Third Normal Form (3NF)**. For example, room rent is stored once in `Rooms`,
not copied into every student row.

### Database Objects
| Type | Name | Used in the app for |
|---|---|---|
| **Constraints** | PK, FK, UNIQUE, CHECK, DEFAULT | Valid data (e.g. `Capacity BETWEEN 1 AND 3`, a paid fee must have a paid date) |
| **View** | `vw_RoomOccupancy` | Rooms page + room dropdown (mapped as a read-only `@Immutable` JPA entity) |
| **Views** | `vw_StudentDetails`, `vw_EmployeeDetails`, `vw_FeeDetails` | Reports / queries in SSMS |
| **Stored Procedure** | `sp_GetDashboardStats` | Dashboard cards |
| **Stored Procedure** | `sp_GenerateMonthlyFees` | "Generate" button on the Fees page |
| **Stored Procedure** | `sp_MarkFeePaid` | "Mark as paid" button |
| **Trigger** | `trg_Students_CheckRoom` | Blocks a full room or wrong-gender block, even outside the app |
| **Indexes** | on foreign keys and `Fees.Status` | Faster JOINs and filters |

---

## 🛠️ Technologies

| Part | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.2 (Web, Data JPA, Security, Validation) |
| Views | Thymeleaf + Bootstrap 5 |
| Database | Microsoft SQL Server, `mssql-jdbc` driver |
| ORM | Hibernate (JPA) + JdbcTemplate for stored procedures |
| Build | Maven |
| Tests | JUnit 5 |

---

## 📁 Project Structure

```
HostelManagementSystem/
├── Database/
│   ├── 01_CreateTables.sql              # database, tables, constraints, indexes
│   ├── 02_ViewsProceduresTriggers.sql   # views, stored procedures, trigger
│   ├── 03_SampleData.sql                # test data + login users
│   └── 04_CreateAppLogin.sql            # SQL login used by the app
├── docs/
│   ├── ER_Diagram.png
│   └── Relational_Schema.png
├── src/main/java/com/hostel/
│   ├── HostelManagementApplication.java
│   ├── config/        # SecurityConfig, AppConstants, GlobalModelAttributes
│   ├── controller/    # HomeController, StudentController, RoomController, EmployeeController, FeeController
│   ├── dto/           # StudentForm, RoomForm, EmployeeForm, FeeForm (with validation)
│   ├── entity/        # Block, Room, Student, Employee, Fee, AppUser, RoomOccupancy (view)
│   ├── exception/     # BusinessException, DbErrorHelper
│   ├── repository/    # Spring Data JPA repositories
│   └── service/       # business rules + CustomUserDetailsService
├── src/main/resources/
│   ├── application.properties
│   ├── static/css/style.css
│   └── templates/     # login, dashboard, students/, rooms/, employees/, fees/, fragments/
├── src/test/java/com/hostel/FeeTest.java
├── pom.xml
├── .gitignore
├── LICENSE
└── README.md
```

---

## ▶️ How to Run

### Requirements
- **JDK 21**
- **Maven** (or use IntelliJ IDEA, which has Maven built in)
- **SQL Server** (Express is fine) + **SSMS**, SQL Server 2016 SP1 or newer

### Step 1: Prepare SQL Server
1. In **SSMS**: right-click the server → **Properties** → **Security** →
   select **SQL Server and Windows Authentication mode** → OK → restart SQL Server.
2. Open **SQL Server Configuration Manager** → *SQL Server Network Configuration* →
   *Protocols* → enable **TCP/IP**. Under *IP Addresses → IPAll*, set **TCP Port = 1433**.
   Restart SQL Server.

### Step 2: Create the database
In SSMS, run these files **in order**:
1. `Database/01_CreateTables.sql`
2. `Database/02_ViewsProceduresTriggers.sql`
3. `Database/03_SampleData.sql`
4. `Database/04_CreateAppLogin.sql` (creates the login `hostel_app`)

### Step 3: Check the connection settings
`src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=HostelDB;encrypt=true;trustServerCertificate=true
spring.datasource.username=${DB_USERNAME:hostel_app}
spring.datasource.password=${DB_PASSWORD:Hostel@12345}
```
If you changed the password in `04_CreateAppLogin.sql`, change it here too
(or set the `DB_PASSWORD` environment variable).

### Step 4: Run
```bash
mvn spring-boot:run
```
Or in IntelliJ: open the folder → run `HostelManagementApplication`.

Then open **http://localhost:8080**.

### Demo Logins
| Role | Username | Password |
|---|---|---|
| Admin (full access) | `admin` | `admin123` |
| Warden (no employee pages) | `warden` | `warden123` |

### Run the tests
```bash
mvn test
```

---

## 🔒 Good Practices Used
- **No SQL injection**: JPA queries and JdbcTemplate use parameters, never string joining
- **BCrypt** password hashing with Spring Security, **CSRF protection** on every form
- App connects with its own **least-privilege SQL login**, not `sa`
- Password can come from an **environment variable** instead of the file
- **Validation in three places**: browser (HTML input types), server (`@Valid` + service rules) and database (constraints + trigger)
- **Layered architecture**: Controller → Service → Repository, with DTOs for forms

---

## 📸 Screenshots

> Run the app, take screenshots, put them in `docs/screenshots/`, and add them here:
>
> `![Login](docs/screenshots/login.png)`
> `![Dashboard](docs/screenshots/dashboard.png)`
> `![Students](docs/screenshots/students.png)`

---

## 📄 License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.
