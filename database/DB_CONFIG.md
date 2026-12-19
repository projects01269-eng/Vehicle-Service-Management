# MySQL 8 Database Configuration

## 1. Create the Database and Tables

Run the schema script in MySQL Workbench or the MySQL CLI:

```sql
SOURCE /path/to/Vehicle-Service-Management/database/schema.sql;
```

Or via command line:

```bash
mysql -u root -p < database/schema.sql
```

## 2. Create a Dedicated Application User (Recommended)

```sql
CREATE USER 'vsms_user'@'localhost' IDENTIFIED BY 'ChangeMeStrongPwd!';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX ON vehicle_service_db.* TO 'vsms_user'@'localhost';
FLUSH PRIVILEGES;
```

## 3. Configure Spring Boot Connection

Set environment variables before starting the backend (never commit real secrets to Git):

| Environment Variable | Default | Description |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/vehicle_service_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` | JDBC URL |
| `DB_USERNAME` | `root` | MySQL username |
| `DB_PASSWORD` | _(empty)_ | MySQL password |
| `JWT_SECRET` | _(dev fallback, override in prod)_ | Base64 or 32+ char secret for JWT signing |
| `INIT_ADMIN_USERNAME` | `admin` | Initial admin username created only if no users exist |
| `INIT_ADMIN_EMAIL` | `admin@vsms.local` | Initial admin email |
| `INIT_ADMIN_PASSWORD` | `Admin@123` | Initial admin password (change after first login) |
| `SERVER_PORT` | `8080` | Backend HTTP port |

## 4. Verify Tables

```sql
USE vehicle_service_db;
SHOW TABLES;
```

Expected 13 tables: `customers`, `employees`, `inventory_transactions`, `invoices`, `job_card_parts`, `job_cards`, `payments`, `roles`, `service_bookings`, `service_categories`, `spare_parts`, `users`, `vehicles`.
