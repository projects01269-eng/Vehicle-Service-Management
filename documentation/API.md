# Vehicle Service Management System — REST API Documentation

Base URL: `http://localhost:8080/api`

All protected endpoints require the HTTP header:
```
Authorization: Bearer <jwt_token>
```

Standard response envelope:
```json
{
  "success": true,
  "message": "Success",
  "data": { ... },
  "timestamp": "2026-12-19T08:30:00Z"
}
```

## Authentication (`/api/auth`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/auth/login` | Public | Authenticate user and receive JWT token |
| POST | `/auth/logout` | Authenticated | Logout endpoint (client discards JWT) |
| GET | `/auth/me` | Authenticated | Get current authenticated user profile |
| POST | `/auth/change-password` | Authenticated | Change current user's password |

## Users (`/api/users`) — `ADMIN` only
| Method | Endpoint | Description |
|---|---|---|
| GET | `/users?search=&page=0&size=10` | List/search users (paginated) |
| GET | `/users/{id}` | Get user by ID |
| POST | `/users` | Create user with role |
| PUT | `/users/{id}` | Update user & role |
| DELETE | `/users/{id}` | Deactivate user |

## Employees / Mechanics (`/api/employees`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/employees` | ADMIN, MANAGER, RECEPTIONIST | List/search employees |
| GET | `/employees/mechanics` | Authenticated | List active mechanics for assignment |
| GET | `/employees/{id}` | ADMIN, MANAGER, RECEPTIONIST | Get employee |
| POST | `/employees` | ADMIN, MANAGER | Create employee |
| PUT | `/employees/{id}` | ADMIN, MANAGER | Update employee |
| DELETE | `/employees/{id}` | ADMIN | Deactivate employee |

## Customers (`/api/customers`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/customers?search=&page=0&size=10` | ADMIN, RECEPTIONIST, MANAGER | List/search customers |
| GET | `/customers/{id}` | ADMIN, RECEPTIONIST, MANAGER | Get customer |
| POST | `/customers` | ADMIN, RECEPTIONIST | Create customer (auto-generates unique `customerCode`) |
| PUT | `/customers/{id}` | ADMIN, RECEPTIONIST | Update customer |
| DELETE | `/customers/{id}` | ADMIN | Delete customer |

## Vehicles (`/api/vehicles`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/vehicles?search=&customerId=&page=0&size=10` | Authenticated | List/search vehicles |
| GET | `/vehicles/customer/{customerId}` | Authenticated | List all vehicles owned by customer |
| GET | `/vehicles/{id}` | Authenticated | Get vehicle |
| POST | `/vehicles` | ADMIN, RECEPTIONIST | Register vehicle (auto-generates unique `vehicleCode`) |
| PUT | `/vehicles/{id}` | ADMIN, RECEPTIONIST | Update vehicle |
| DELETE | `/vehicles/{id}` | ADMIN | Delete vehicle |

## Service Categories (`/api/service-categories`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/service-categories` | Authenticated | List/search categories |
| GET | `/service-categories/active` | Authenticated | List active categories |
| POST | `/service-categories` | ADMIN, MANAGER | Create category |
| PUT | `/service-categories/{id}` | ADMIN, MANAGER | Update category |
| DELETE | `/service-categories/{id}` | ADMIN | Deactivate category |

## Service Bookings (`/api/bookings`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/bookings?search=&status=&mechanicId=&date=&page=0&size=10` | Authenticated | List/filter bookings |
| GET | `/bookings/{id}` | Authenticated | Get booking |
| POST | `/bookings` | ADMIN, RECEPTIONIST | Create booking |
| PUT | `/bookings/{id}` | ADMIN, RECEPTIONIST | Update booking |
| PATCH | `/bookings/{id}/assign` | ADMIN, RECEPTIONIST, MANAGER | Assign mechanic (sets status `ASSIGNED`) |
| PATCH | `/bookings/{id}/status` | Authenticated | Update status (`PENDING`, `ASSIGNED`, `IN_PROGRESS`, `COMPLETED`, `DELIVERED`) |
| DELETE | `/bookings/{id}` | ADMIN, RECEPTIONIST | Delete booking (if no job card exists) |

## Job Cards (`/api/job-cards`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/job-cards?search=&status=&mechanicId=&page=0&size=10` | Authenticated | List/filter job cards (mechanics see their assigned jobs) |
| GET | `/job-cards/{id}` | Authenticated | Get job card with parts list |
| POST | `/job-cards` | ADMIN, RECEPTIONIST, MANAGER | Create job card from booking |
| PUT | `/job-cards/{id}` | Authenticated | Update diagnosis, work performed, labor hours, service charge, status |
| POST | `/job-cards/{id}/parts` | ADMIN, MECHANIC, MANAGER | Add spare part (automatically deducts inventory & logs transaction) |
| DELETE | `/job-cards/{id}/parts/{partItemId}` | ADMIN, MECHANIC, MANAGER | Remove spare part (automatically restores stock & logs transaction) |

## Spare Parts & Inventory (`/api/spare-parts`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/spare-parts?search=&lowStockOnly=&active=&page=0&size=10` | Authenticated | List/filter spare parts |
| GET | `/spare-parts/low-stock` | ADMIN, MANAGER | List parts at or below reorder level |
| GET | `/spare-parts/transactions?sparePartId=&page=0&size=15` | ADMIN, MANAGER | List inventory transaction audit log |
| POST | `/spare-parts` | ADMIN, MANAGER | Add spare part |
| PUT | `/spare-parts/{id}` | ADMIN, MANAGER | Update spare part details |
| POST | `/spare-parts/{id}/adjust-stock` | ADMIN, MANAGER | Adjust stock (`STOCK_IN`, `STOCK_OUT`, `RETURN`, `ADJUSTMENT`) |
| DELETE | `/spare-parts/{id}` | ADMIN | Deactivate spare part |

## Invoices (`/api/invoices`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/invoices?search=&status=&page=0&size=10` | ADMIN, RECEPTIONIST, MANAGER | List/filter invoices |
| GET | `/invoices/{id}` | ADMIN, RECEPTIONIST, MANAGER | Get invoice with itemized parts & totals |
| POST | `/invoices` | ADMIN, RECEPTIONIST, MANAGER | Generate invoice from job card (service + parts - discount + tax) |

## Payments (`/api/payments`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/payments?search=&invoiceId=&method=&page=0&size=10` | ADMIN, RECEPTIONIST, MANAGER | List/search payments |
| POST | `/payments` | ADMIN, RECEPTIONIST, MANAGER | Record payment (`CASH`, `CARD`, `UPI`, `BANK_TRANSFER`) & update invoice status |

## Reports & History (`/api/reports`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/reports/dashboard` | Authenticated | Real-time dashboard KPIs |
| GET | `/reports/summary?period=DAILY|WEEKLY|MONTHLY` | ADMIN, MANAGER | Period report with revenue & status breakdown |
| GET | `/reports/vehicle-history/{vehicleId}` | Authenticated | Complete service history for a vehicle |

## Health / Monitoring (Actuator)
- `GET /actuator/health` (public)
- `GET /actuator/info` (public)
- `GET /actuator/metrics` (`ADMIN` only)
