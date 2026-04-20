<div align="center">

# ✈️ Corporate Travel Management System

**Enterprise-grade Travel Itinerary & Approval Workflow Platform**

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2.5-6DB33F?style=for-the-badge&logo=spring-boot)
![React](https://img.shields.io/badge/React-19-61DAFB?style=for-the-badge&logo=react)
![Vite](https://img.shields.io/badge/Vite-6-646CFF?style=for-the-badge&logo=vite)
![JWT](https://img.shields.io/badge/JWT-Auth-000000?style=for-the-badge&logo=jsonwebtokens)
![H2](https://img.shields.io/badge/H2-Database-1e88e5?style=for-the-badge)
![Maven](https://img.shields.io/badge/Maven-3.x-C71A36?style=for-the-badge&logo=apachemaven)

A production-quality full-stack corporate travel management system built for mid-to-large organizations. Manage travel requests, multi-level approvals, itinerary booking, expense tracking, and budget management — all in one platform.

</div>

---

## 📋 Table of Contents

- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [System Architecture](#-system-architecture)
- [Role-Based Access Control](#-role-based-access-control)
- [Approval Workflow](#-approval-workflow)
- [Getting Started](#-getting-started)
- [API Documentation](#-api-documentation)
- [Demo Credentials](#-demo-credentials)
- [Project Structure](#-project-structure)
- [Business Rules](#-business-rules)

---

## ✨ Features

### Backend
- 🔐 **JWT Authentication** — Stateless, token-based auth with BCrypt password hashing
- 🔄 **State Machine Workflow** — Strict travel request lifecycle enforcement
- 💰 **Budget Management** — Department-wise budget allocation with real-time utilization tracking
- 📊 **Multi-level Approvals** — Manager → Finance approval chain with business rule enforcement
- 🗺️ **Itinerary Builder** — Segment-by-segment travel planning (Flight, Hotel, Cab, Train)
- 💸 **Expense Tracking** — Submit, verify, and reimburse travel expenses
- 📈 **Analytics Queries** — Department-wise cost analytics and approval time metrics
- 🛡️ **Role-based Security** — 5 distinct roles with fine-grained endpoint protection
- 📝 **Activity Logging** — Full audit trail of all state transitions
- 🗄️ **H2 In-Memory DB** — Zero-setup development database with auto-seeded data

### Frontend
- 🎨 **Premium Dark UI** — Glassmorphism design with Navy/Blue/Gold palette
- ⚡ **React 19 + Vite** — Lightning-fast development with HMR
- 🔑 **JWT Context** — Auto-attach token on every request, 401 auto-logout
- 🧭 **Role-based Routing** — Protected routes show only what each role can access
- 📱 **Responsive Design** — Works seamlessly on desktop and tablet
- 🌐 **8 Full Pages** — Dashboard, Travel Requests, Approvals, Itinerary, Expenses, Budgets, Users, Login

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Java 17 |
| **Framework** | Spring Boot 3.2.5 |
| **Security** | Spring Security + JWT (JJWT 0.12.6) |
| **ORM** | Spring Data JPA + Hibernate |
| **Database** | H2 In-Memory (dev) |
| **Build** | Maven |
| **API Docs** | Springdoc OpenAPI (Swagger UI) |
| **Frontend** | React 19 + Vite 6 |
| **Routing** | React Router DOM v7 |
| **HTTP Client** | Axios (with interceptors) |
| **Styling** | Vanilla CSS (custom design system) |

---

## 🏗️ System Architecture

```
┌─────────────────────────────────────────────────────┐
│                   React Frontend                     │
│   Login → Axios Interceptor → JWT Context           │
│   Protected Routes → Role-based Page Rendering      │
└────────────────────┬────────────────────────────────┘
                     │ HTTP + Bearer Token
                     ▼
┌─────────────────────────────────────────────────────┐
│              Spring Boot Backend                     │
│                                                      │
│  JwtAuthFilter → SecurityFilterChain                │
│       ↓                                              │
│  Controllers → Services → Repositories              │
│       ↓                                              │
│  Business Rules + State Machine Validator           │
│       ↓                                              │
│  H2 In-Memory Database                              │
└─────────────────────────────────────────────────────┘
```

---

## 👥 Role-Based Access Control

| Role | Permissions |
|---|---|
| **ADMIN** | Full access — all endpoints, user management, budget creation |
| **MANAGER** | View team requests, manager approve/reject, view budgets |
| **EMPLOYEE** | Create/submit/cancel own requests, submit expenses |
| **FINANCE** | Finance approve/reject, verify/reimburse expenses, view budgets |
| **TRAVEL_DESK** | Book approved requests, manage itinerary segments |

---

## 🔄 Approval Workflow

```
DRAFT ──► SUBMITTED ──► MANAGER_APPROVED ──► FINANCE_APPROVED ──► BOOKED ──► COMPLETED
   │           │                │                    │
   │       CANCELLED       MANAGER_REJECTED    FINANCE_REJECTED
   └──► CANCELLED
```

**Business Rules:**
- Finance approval is **required** for: INTERNATIONAL trips OR estimated cost > ₹50,000
- Budget is checked at submission time
- Budget is deducted upon BOOKED status
- Budget is restored if a BOOKED request is CANCELLED
- All itinerary segments must be **CONFIRMED** before a request can be BOOKED
- A manager **cannot** approve their own travel request

---

## 🚀 Getting Started

### Prerequisites

| Tool | Version |
|---|---|
| JDK | 17+ |
| Node.js | 18+ |
| npm | 9+ |
| Maven | 3.6+ (or use `./mvnw`) |

### 1. Clone the Repository

```bash
git clone https://github.com/PritamSanagapalli/Corporate-Travel-System.git
cd Corporate-Travel-System
```

### 2. Start the Backend

```bash
cd CorporateTravelManagementSystem

# Using Maven Wrapper (recommended)
./mvnw spring-boot:run

# Or with explicit Java 17
JAVA_HOME=/path/to/jdk17 ./mvnw spring-boot:run
```

The backend will start on **http://localhost:8080**

> ✅ Seed data is auto-loaded on every startup — 9 users, 5 departments of budgets, and 3 sample travel requests.

### 3. Start the Frontend

```bash
cd travel-frontend
npm install
npm run dev
```

The frontend will start on **http://localhost:5173** (or 5174 if port is busy)

### 4. Open the App

Navigate to **http://localhost:5173/login** and use any demo account below.

---

## 📖 API Documentation

Swagger UI is available at:

```
http://localhost:8080/swagger-ui.html
```

H2 Database Console (dev only):
```
http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:traveldb
Username: sa
Password: (empty)
```

### Key API Endpoints

#### Authentication
```http
POST /api/auth/login
Content-Type: application/json

{ "email": "admin@corporate.com", "password": "Password@123" }
```

#### Travel Requests
```http
GET    /api/travel-requests              # All requests (paginated)
POST   /api/travel-requests              # Create new request
GET    /api/travel-requests/{id}         # Get by ID
PUT    /api/travel-requests/{id}/submit  # Submit for approval
PUT    /api/travel-requests/{id}/cancel  # Cancel request
GET    /api/travel-requests/employee/{id} # My requests
```

#### Approvals
```http
PUT /api/travel-requests/{id}/manager-approve   # Manager approve
PUT /api/travel-requests/{id}/manager-reject    # Manager reject
PUT /api/travel-requests/{id}/finance-approve   # Finance approve
PUT /api/travel-requests/{id}/finance-reject    # Finance reject
GET /api/approvals/pending/manager/{managerId}  # Pending manager queue
GET /api/approvals/pending/finance              # Pending finance queue
```

#### Itinerary & Booking
```http
POST /api/itineraries                           # Add segment
GET  /api/itineraries/travel-request/{id}       # Get segments
PUT  /api/itineraries/{id}/confirm              # Confirm segment
PUT  /api/travel-requests/{id}/book             # Book request
```

#### Expenses
```http
POST /api/expenses                              # Submit expense
GET  /api/expenses/travel-request/{id}          # Get expenses
PUT  /api/expenses/{id}/verify                  # Verify (Finance)
PUT  /api/expenses/{id}/reimburse               # Reimburse (Finance)
```

#### Budgets & Users
```http
GET  /api/budgets/utilization                   # All budgets + utilization
POST /api/budgets                               # Create budget
GET  /api/users                                 # All users (paginated)
POST /api/users                                 # Create user
```

---

## 🔑 Demo Credentials

All accounts use the default password: **`Password@123`**

| Role | Email | Department |
|---|---|---|
| **Admin** | `admin@corporate.com` | IT |
| **Manager** | `rajesh.kumar@corporate.com` | Engineering |
| **Manager** | `priya.sharma@corporate.com` | Sales |
| **Employee** | `arjun.mehta@corporate.com` | Engineering |
| **Employee** | `divya.reddy@corporate.com` | Engineering |
| **Employee** | `kiran.patel@corporate.com` | Sales |
| **Employee** | `sneha.iyer@corporate.com` | Sales |
| **Finance** | `vikram.singh@corporate.com` | Finance |
| **Travel Desk** | `meera.nair@corporate.com` | Operations |

> 💡 On the login page, click any **demo chip** to auto-fill credentials — no typing needed!

---

## 📁 Project Structure

```
Corporate-Travel-System/
│
├── CorporateTravelManagementSystem/       # Spring Boot Backend
│   ├── src/main/java/.../
│   │   ├── config/
│   │   │   ├── CorsConfig.java           # CORS configuration
│   │   │   └── SecurityConfig.java       # JWT + Spring Security
│   │   ├── controller/                   # REST Controllers
│   │   │   ├── AuthController.java
│   │   │   ├── TravelRequestController.java
│   │   │   ├── ApprovalController.java
│   │   │   ├── ItineraryController.java
│   │   │   ├── ExpenseController.java
│   │   │   ├── BudgetController.java
│   │   │   └── UserController.java
│   │   ├── dto/                          # Request/Response DTOs
│   │   ├── entity/                       # JPA Entities
│   │   │   ├── User.java
│   │   │   ├── TravelRequest.java
│   │   │   ├── TravelApproval.java
│   │   │   ├── Itinerary.java
│   │   │   ├── TravelExpense.java
│   │   │   ├── TravelBudget.java
│   │   │   └── TravelBooking.java
│   │   ├── enums/                        # Status + Role Enums
│   │   ├── exception/                    # Global Error Handling
│   │   ├── filter/
│   │   │   └── JwtAuthFilter.java        # JWT Request Filter
│   │   ├── mapper/                       # Entity ↔ DTO Mappers
│   │   ├── repository/                   # Spring Data JPA Repos
│   │   ├── seed/
│   │   │   └── DataSeeder.java           # Auto-seed on startup
│   │   ├── service/                      # Business Logic Layer
│   │   └── util/
│   │       ├── JwtUtil.java              # JWT generation/validation
│   │       ├── BudgetCalculatorUtil.java
│   │       └── TravelStatusTransitionValidator.java
│   └── src/main/resources/
│       └── application.properties
│
└── travel-frontend/                      # React Frontend
    ├── src/
    │   ├── api/                          # Axios API modules
    │   │   ├── axios.js                  # Interceptors + base URL
    │   │   ├── auth.js
    │   │   ├── travelRequests.js
    │   │   ├── approvals.js
    │   │   ├── itineraries.js
    │   │   ├── expenses.js
    │   │   ├── budgets.js
    │   │   └── users.js
    │   ├── components/
    │   │   ├── Sidebar.jsx               # Role-aware nav sidebar
    │   │   ├── Topbar.jsx                # Top navigation bar
    │   │   ├── ProtectedRoute.jsx        # Auth + role guard
    │   │   └── UI.jsx                    # Reusable components
    │   ├── context/
    │   │   └── AuthContext.jsx           # JWT auth state
    │   ├── pages/
    │   │   ├── Login.jsx + Login.css     # Premium login page
    │   │   ├── Dashboard.jsx             # Role-specific dashboard
    │   │   ├── TravelRequests.jsx        # Request management
    │   │   ├── Approvals.jsx             # Approval queues
    │   │   ├── Itinerary.jsx             # Segment management
    │   │   ├── Expenses.jsx              # Expense tracking
    │   │   ├── Budgets.jsx               # Budget overview
    │   │   └── Users.jsx                 # User management
    │   ├── App.jsx                       # Routes + Layout
    │   ├── main.jsx                      # React entry point
    │   └── index.css                     # Global design system
    └── vite.config.js                    # Vite + proxy config
```

---

## 📏 Business Rules

### Travel Request Rules
- `toDate` must be on or after `fromDate`
- Request number auto-generated as `TR-{YEAR}-{SEQUENCE}`
- Only `DRAFT` requests can be submitted
- Only `DRAFT`, `SUBMITTED`, or `MANAGER_APPROVED` requests can be cancelled

### Approval Rules
- Finance approval required if: `travelType == INTERNATIONAL` **or** `estimatedCost > ₹50,000`
- Manager cannot approve/reject their own request
- Only the **direct manager** of the employee can perform manager approval
- Only `FINANCE` or `ADMIN` roles can perform finance approval

### Expense Rules
- Receipt URL is required if amount > ₹1,000
- Expenses can only be submitted for `BOOKED` or `COMPLETED` requests
- Flow: `PENDING` → `VERIFIED` → `REIMBURSED` (or `REJECTED`)

### Budget Rules
- Budget is reserved (checked) at request **submission**
- Budget is **deducted** when a request is **BOOKED**
- Budget is **restored** if a BOOKED request is **CANCELLED**

---

## 👨‍💻 Author

**Pritam Sanagapalli**  
[GitHub](https://github.com/PritamSanagapalli) · [LinkedIn](https://linkedin.com/in/pritamsanagapalli)

---

<div align="center">

Built with ❤️ using Spring Boot + React · Enterprise-grade Corporate Travel Management

</div>
