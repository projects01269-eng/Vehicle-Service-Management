# Vehicle Service Management System (VSMS)

A complete, database-driven **Vehicle Service Management System** built with **Java 21, Spring Boot 3, Spring Data JPA, Spring Security (JWT), MySQL 8, Maven**, and a responsive **HTML5 / CSS3 / JavaScript / Bootstrap 5** frontend.

## Project Structure

```text
Vehicle-Service-Management/
├── backend/              # Spring Boot REST API (Maven, Java 21)
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/vsms/
│       │   ├── config/       # Startup role & admin bootstrap
│       │   ├── controller/   # REST API controllers (RBAC secured)
│       │   ├── dto/          # Request/response DTOs with validation
│       │   ├── entity/       # 13 JPA entities + enums
│       │   ├── exception/    # Global exception handler & custom exceptions
│       │   ├── repository/   # Spring Data JPA repositories (parameterized JPQL)
│       │   ├── security/     # JWT filter, service, UserDetails, SecurityConfig
│       │   └── service/      # Business logic & transactional workflows
│       ├── main/resources/application.properties
│       └── test/             # JUnit 5 & Mockito unit + integration tests
├── frontend/             # Responsive Bootstrap 5 web client
│   ├── login.html
│   ├── index.html
│   ├── css/styles.css
│   └── js/ (config.js, api.js, app.js)
├── database/
│   ├── schema.sql        # Normalized MySQL 8 schema (13 tables)
│   └── DB_CONFIG.md      # Database setup & env variable guide
├── documentation/
│   └── API.md            # Complete REST API reference
├── .gitignore
└── README.md
```

## Main Modules

1. Dashboard (KPIs, revenue, pending/in-progress/completed counts, low-stock alerts)
2. Customer Management (unique `CUST-*` codes, full CRUD, search, pagination)
3. Vehicle Management (unique `VEH-*` codes, multiple vehicles per customer)
4. Employee / Mechanic Management (unique `EMP-*` codes, optional link to login user)
5. Service Category Management (base charges & estimated hours)
6. Service Booking Management (assign mechanics, track `PENDING → ASSIGNED → IN_PROGRESS → COMPLETED → DELIVERED`)
7. Job Card Management (diagnosis, work performed, labor hours, parts used with **automatic inventory deduction & audit log**)
8. Spare Parts / Inventory Management (stock in/out/adjust/return, low-stock alerts, transaction history)
9. Billing & Invoice Management (service charges + parts charges − discount + tax, printable view)
10. Payment Management (cash, card, UPI, bank transfer; partial/full status reconciliation)
11. Vehicle Service History (complete chronological history per vehicle)
12. Reports (Daily, Weekly, Monthly summaries & status breakdown)
13. User Accounts (Admin-only role-based user management)

## Prerequisites

- **Java 21** (JDK 21)
- **Maven 3.9+**
- **MySQL 8.0+**
- **VS Code** with recommended extensions:
  - Extension Pack for Java
  - Spring Boot Extension Pack
  - Live Server (for serving `frontend/`)

## Step 1: Set Up the MySQL Database

```bash
mysql -u root -p < database/schema.sql
```

This creates `vehicle_service_db` with all 13 normalized tables, constraints, indexes, and the 4 system roles (`ROLE_ADMIN`, `ROLE_RECEPTIONIST`, `ROLE_MECHANIC`, `ROLE_MANAGER`).

## Step 2: Configure & Run the Backend (VS Code Terminal)

Set your MySQL credentials as environment variables (PowerShell example):

```powershell
cd backend
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
mvn spring-boot:run
```

On bash/macOS/Linux:

```bash
cd backend
export DB_USERNAME=root
export DB_PASSWORD=your_mysql_password
mvn spring-boot:run
```

The backend runs on **`http://localhost:8080`**.

### First-Time Admin Login

If the `users` table is empty on startup, `DataInitializer` creates one initial admin account (no dummy business records are inserted):

- **Username:** `admin` (override via `INIT_ADMIN_USERNAME`)
- **Password:** `Admin@123` (override via `INIT_ADMIN_PASSWORD`)

> **Important:** Change the password immediately after logging in using the profile menu → **Change Password**.

## Step 3: Run the Frontend in VS Code

1. Open the `Vehicle-Service-Management` folder in VS Code.
2. Right-click `frontend/login.html` → **Open with Live Server** (serves on `http://127.0.0.1:5500/frontend/login.html`).
3. If your backend runs on a different host/port, update `API_BASE_URL` in `frontend/js/config.js`.

## Step 4: Run Unit & Integration Tests

Tests use an isolated H2 in-memory database (MySQL compatibility mode), so they run without needing a live MySQL server:

```bash
cd backend
mvn test
```

## Future DevOps Integration Readiness

- **Git & GitHub:** `.gitignore` configured for Java/Maven/VS Code/env secrets
- **Maven:** Standard `pom.xml` producing executable Spring Boot JAR (`mvn clean package`)
- **JUnit 5 & Mockito:** Automated unit and Spring Security integration tests
- **Docker / Jenkins / Terraform:** Environment-variable configuration for DB URL, credentials, JWT secret, and port
- **Prometheus & Grafana:** `spring-boot-starter-actuator` enabled (`/actuator/health`, `/actuator/info`, `/actuator/metrics`)
# Vehicle-Service-Management
