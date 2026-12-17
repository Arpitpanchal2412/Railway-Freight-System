# Automated Railway Freight Wagon Tracking & Demurrage Billing System
## Advanced Java Academic Project Report & Technical Specification

**Degree / Course:** Master / Bachelor of Computer Applications / Technology (Advanced Java)  
**Academic Year:** 2026–2027  
**Project Domain:** Railway Logistics, Automated Billing, and Enterprise Systems  

---

## 1. Abstract & Executive Summary

Freight transportation forms the economic backbone of Indian Railways, accounting for over 65% of its total revenue. A significant operational and commercial bottleneck occurs at freight handling yards and private sidings, where wagons experience detention beyond permissible free-loading and unloading windows. 

The **Automated Railway Freight Wagon Tracking & Demurrage Billing System** is an enterprise-grade web application developed using pure Advanced Java technologies (**Jakarta Servlets 6.0, JSP 3.1, JDBC with HikariCP, MySQL 8.0, and Apache Tomcat 10+**) following the strict **Model-View-Controller (MVC)** architectural paradigm.

The application replaces error-prone manual detention registers with automated yard tracking and real-time demurrage calculation. By computing exact dwell durations using Java's high-precision Date/Time API, comparing them against wagon-specific tariff benchmarks, and generating GST-compliant tax invoices with OpenPDF, the system guarantees revenue integrity, transparent demurrage assessment, and audit-compliant collection tracking.

---

## 2. Technology Stack & Environment Specifications

| Component | Technology Selected | Version | Architectural Justification |
| :--- | :--- | :--- | :--- |
| **Language Platform** | Java SE Development Kit (JDK) | 17 / 25 LTS | Modern Java records, enhanced switch expressions, and high-precision `java.time` API. |
| **Web Container** | Apache Tomcat | 10.1+ | Implements Jakarta EE 10 specifications (`jakarta.*` namespace). |
| **MVC Controller** | Jakarta Servlets | 6.0.0 | High-throughput, stateless HTTP request handling and business dispatching without heavy frameworks. |
| **MVC View** | Jakarta Server Pages (JSP) + JSTL | 3.1 / 3.0 | Server-side HTML rendering with strict separation of presentation logic via JSTL tags. |
| **Database Engine** | MySQL Community Server | 8.0+ | ACID-compliant relational storage with InnoDB foreign key constraints and transactional integrity. |
| **Persistence Layer** | JDBC with PreparedStatements | Raw JDBC | Maximum execution speed, zero ORM overhead, and complete immunity against SQL injection vulnerabilities. |
| **Connection Pooling** | HikariCP | 5.1.0 | Industry-standard connection pool offering microsecond-level connection leasing and leak detection. |
| **Password Hashing** | jBCrypt | 0.4 | Adaptive salted hashing algorithm preventing rainbow table attacks on user credentials. |
| **PDF Generation** | OpenPDF | 1.3.40 | In-memory generation and binary streaming of official railway tax invoices. |
| **JSON Serialization** | Google Gson | 2.10.1 | Data formatting for client-side Chart.js analytical dashboards. |
| **Frontend Framework** | Bootstrap 5, Bootstrap Icons | 5.3.3 | Fully responsive UI with custom dark navy blue enterprise visual branding. |
| **Build Management** | Apache Maven | 3.9.6 | Standardized dependency resolution, automated testing, and WAR packaging. |

---

## 3. System Architecture & MVC Pattern

The system strictly decouples presentation, business processing, and data persistence:

```
[ Browser / Client ]
         │
         ▼
[ AuthenticationFilter ] ──(Role Check: ADMIN vs OPERATOR)
         │
         ▼
[ Jakarta Servlets ] ──(Controller Layer)
         │
         ▼
[ Service Layer ]    ──(Business Logic: Demurrage Math, Billing, PDF Streaming)
         │
         ▼
[ DAO Layer ]        ──(Data Access Objects: Raw JDBC PreparedStatements)
         │
         ▼
[ HikariCP Pool ]    ──(Pooled Database Connections)
         │
         ▼
[ MySQL 8.0 DB ]     ──(railway_freight_db: 8 Relational Tables)
```

---

## 4. Database Design (8 Relational Tables)

The database schema `railway_freight_db` includes 8 normalized tables with foreign keys and cascade rules:

1. **`users`**: User authentication credentials, BCrypt hashes, roles (`ADMIN`, `OPERATOR`), and account status (`ACTIVE`, `INACTIVE`).
2. **`stations`**: Railway stations and freight terminals (`station_code` UNIQUE, name, location, division, zone).
3. **`wagons`**: Freight wagon registry (`wagon_number` UNIQUE, wagon type, capacity in tonnes, current station, status).
4. **`demurrage_rates`**: Configurable tariffs per wagon type (`free_hours`, `hourly_rate`, effective date, active flag).
5. **`movements`**: Complete transit and yard placement history (source, destination, arrival, departure, operator ID).
6. **`demurrage_charges`**: Automated calculations recording actual dwell hours, permitted free hours, chargeable excess hours, and amount.
7. **`invoices`**: GST-compliant tax invoices with unique numbering (`INV-YYYY-XXXX`), consignee GSTIN, 18% GST (CGST 9% + SGST 9%), and status.
8. **`payments`**: Remittance ledger tracking transaction UTR, payment mode, amount, and timestamp.

---

## 5. Automatic Demurrage Calculation Engine

Demurrage charges are assessed when a freight wagon's dwell time exceeds the permitted free window:

$$\text{Actual Dwell Hours} = \frac{\text{Departure Timestamp} - \text{Arrival Timestamp}}{3600 \text{ seconds}}$$

$$\text{Chargeable Hours} = \max(0.00, \text{Actual Dwell Hours} - \text{Permitted Free Hours})$$

$$\text{Base Demurrage Amount} = \text{Chargeable Hours} \times \text{Hourly Rate}$$

$$\text{CGST (9\%)} = \text{Base Demurrage} \times 0.09, \quad \text{SGST (9\%)} = \text{Base Demurrage} \times 0.09$$

$$\text{Total Invoice Amount} = \text{Base Demurrage} + \text{CGST} + \text{SGST}$$

### Tariff Benchmarks (Sample Data):
- **BOXN (Open):** 9.00 Free Hours, ₹150.00/hour
- **BCNA (Covered):** 8.00 Free Hours, ₹160.00/hour
- **BTPN (Tank):** 6.00 Free Hours, ₹200.00/hour
- **BRN (Flat):** 10.00 Free Hours, ₹140.00/hour
- **BOBRN (Hopper):** 5.00 Free Hours, ₹220.00/hour

---

## 6. Functional Module Breakdown

1. **Authentication & RBAC:** Secure login with BCrypt, role-based session isolation (`ADMIN` vs `OPERATOR`), and auto-logout.
2. **Fleet Management:** Complete wagon lifecycle (registration, capacity, current yard assignment, and state machine transitions).
3. **Station Management:** Freight terminals, sidings, divisions, and railway zones.
4. **Wagon Tracking:** Search by wagon number, live location detection, active movement indicators, and dwell duration timers.
5. **Yard Operations:** Register arrival and departure timestamps. Auto-triggers demurrage assessment upon departure.
6. **Billing & PDF Generation:** Unique sequential invoice generation, customer GSTIN, breakdown summary, and direct browser streaming of PDF tax invoices via OpenPDF.
7. **Payment Management:** Electronic (NEFT/RTGS, Net Banking, UPI) and cash settlements with transaction reference validation.
8. **Executive Dashboards & Analytics:** KPI cards, live wagon fleet status distribution, monthly demurrage collection trends, and yard capacity charts via Chart.js.
9. **User Management:** Administrator portal to create operators, update profiles, toggle active status, and reset passwords.

---

## 7. Automated Test Results

The system contains 35 JUnit 5 integration tests executed against MySQL:
- `DAOTest`: 8 tests (CRUD & relational integrity)
- `AuthServiceTest`: 6 tests (BCrypt authentication & role checks)
- `DashboardServiceTest`: 3 tests (KPI & revenue aggregation)
- `DemurrageServiceTest`: 4 tests (Mathematical calculation accuracy)
- `TrackingServiceTest`: 5 tests (Dispatch, arrival, departure triggers)
- `WagonStationCRUDTest`: 5 tests (Uniqueness & FK validation)
- `DBConnectionTest`: 4 tests (HikariCP pool leasing & health)

**Overall Test Suite Result: 35 Passed, 0 Failed, 0 Skipped.**
