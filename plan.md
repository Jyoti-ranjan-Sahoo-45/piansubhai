# BioWaste Connect — Backend Implementation Plan

## Tech Stack
- **Language:** Java 21
- **Framework:** Spring Boot 3.x
- **Build:** Maven
- **Database:** MySQL 8
- **Auth:** Spring Security + JWT
- **ORM:** Spring Data JPA (Hibernate, auto-ddl)
- **PDF:** iText
- **API:** RESTful JSON
- **Frontend:** Angular (separate project)

---

## Database Tables (14)

| # | Table | Purpose |
|---|-------|---------|
| 1 | `users` | Waste generators — name, mobile, email, company, location, password |
| 2 | `vendors` | Service providers — business details, preferred categories, subscription, rating |
| 3 | `vendor_preferred_categories` | Many-to-many: vendors ↔ categories |
| 4 | `waste_categories` | Master: Plastic, Glass, Paper, Metal, E-Waste, Organic, Others |
| 5 | `pickup_requests` | Core — full request lifecycle, costs, disposal info |
| 6 | `request_images` | Waste images, payment screenshots, disposal evidence |
| 7 | `request_status_history` | Audit trail — every status transition |
| 8 | `payments` | Manual payment records with admin verification |
| 9 | `notifications` | In-app notifications |
| 10 | `disposal_reports` | Generated PDF metadata |
| 11 | `vendor_subscriptions` | Subscription payment records |
| 12 | `states` | Master |
| 13 | `districts` | Master (FK → states) |
| 14 | `cities` | Master (FK → districts) |

---

## Request Status Lifecycle

```
Pending
  ├── Vendor rejects → Rejected
  └── Vendor accepts + quotes → Quote Provided
                                  │ User accepts → pays manually → uploads screenshot
                                  ▼
                            Awaiting Verification
                                  │ Admin verifies screenshot
                                  ▼
                            Pickup Scheduled
                                  │ Vendor collects waste
                                  ▼
                            Pickup Completed
                                  │ User confirms
                                  ▼
                            Pickup Successful
                                  │ Vendor disposes + updates details
                                  ▼
                            Disposed Off → PDF Report available
```

---

## API Modules

| Module | Base Path | Endpoints |
|--------|-----------|-----------|
| Auth | `/api/auth` | Register user/vendor, login, forgot/reset password |
| Users | `/api/users` | Profile, requests CRUD, accept quote, submit payment, confirm pickup, download report |
| Vendors | `/api/vendors` | Profile, requests list, accept/reject/complete/dispose, earnings, dashboard, subscription |
| Admin | `/api/admin` | Users/vendors management, verify payments, activate subscriptions, master data CRUD |
| Dashboard | `/api/dashboard` | User KPIs & analytics, Vendor KPIs & analytics |
| Notifications | `/api/notifications` | List, mark read, unread count |
| Master Data | `/api/master` | States, districts, cities, waste categories, available vendors |
| Files | `/api/files` | Upload images |

---

## Project Structure

```
bio-waste-connect/
├── pom.xml
├── src/main/resources/application.yml
├── src/main/java/com/biowaste/
│   ├── BioWasteApplication.java
│   ├── config/          (SecurityConfig, JwtAuthFilter, JwtUtil, CorsConfig)
│   ├── controller/      (8 controllers)
│   ├── service/         (12 services)
│   ├── repository/      (14 JPA repos)
│   ├── model/
│   │   ├── entity/      (14 JPA entities)
│   │   ├── dto/request/ (request DTOs)
│   │   ├── dto/response/(response DTOs)
│   │   └── enums/       (6 enums)
│   ├── exception/       (GlobalExceptionHandler + custom exceptions)
│   └── util/            (PdfGeneratorUtil, RequestIdGenerator)
└── uploads/             (stored images & PDFs)
```

---

## Implementation Phases

| Phase | Module | Est. Files |
|-------|--------|-----------|
| 1 | Scaffold — pom.xml, application.yml, main class, all entities, enums, repositories | 35 |
| 2 | Auth — register, login, JWT, SecurityConfig, role-based guards | 6 |
| 3 | Master Data — state/district/city cascade, categories, available vendors listing | 5 |
| 4 | Pickup Requests — create, list with filters/sort/search/pagination, detail, status transitions | 8 |
| 5 | Manual Payment — accept quote, upload payment screenshot, admin verify | 4 |
| 6 | Dashboard & Analytics — KPI + chart data endpoints for both roles | 4 |
| 7 | Disposal Reports — iText PDF generation, role-specific content, download | 3 |
| 8 | Notifications — auto-create on status events, list, mark read | 3 |
| 9 | Admin Module — user/vendor CRUD, payment verification, subscription activation | 6 |
| 10 | Vendor Subscription — initiate, admin activate, expiry check, access gating | 3 |
