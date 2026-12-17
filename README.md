# Automated Railway Freight Wagon Tracking & Demurrage Billing System

An enterprise-grade, fully functional web application built with **Java (JDK 17+)**, **Jakarta Servlets 6.0**, **JSP**, **JDBC (HikariCP)**, **MySQL 8.0**, and **Bootstrap 5**, engineered for **Apache Tomcat 10+** following the strict **Model-View-Controller (MVC)** architectural pattern.

---

## 1. System Overview

Indian Railways freight operations require real-time visibility into wagon locations, siding dwell times, and demurrage penalties incurred by consignees when wagons exceed free loading/unloading allowances. 

This system automates:
1. **Wagon Fleet Inventory:** Registration, capacity monitoring, and status transitions (*Available, In Transit, At Station, Under Loading, Under Unloading*).
2. **Station & Terminal Management:** Configuration of railway freight yards, divisions, and geographical zones.
3. **Movement Tracking:** Source-to-destination dispatch, arrival logging, departure recording, and timestamped audit logs.
4. **Automated Demurrage Engine:** Accurate calculation using Java Date/Time APIs:
   $$\text{Chargeable Hours} = \max(0, \text{Actual Dwell Hours} - \text{Permitted Free Hours})$$
   $$\text{Demurrage Amount} = \text{Chargeable Hours} \times \text{Hourly Demurrage Rate}$$
5. **Billing & GST Tax Invoicing:** Unique sequential invoice numbering, 18% GST (CGST 9% + SGST 9%) computation, payment status tracking, and downloadable PDF tax invoices via OpenPDF.
6. **Payment Remittances:** Real-time collection tracking with bank UTR/transaction references.
7. **Executive Dashboard & Reports:** Visual analytics (Chart.js), KPI summary metrics, station yard capacity, and overdue receivables aging.

---

## 2. Technology Stack

- **Backend:** Java 17+ (Tested on OpenJDK 25 LTS)
- **Web Layer:** Jakarta Servlet 6.0 (`jakarta.servlet.*`), Jakarta Server Pages (JSP 3.1), JSTL 3.0
- **Database:** MySQL Server 8.0+
- **Persistence:** Raw JDBC with `PreparedStatement` (SQL injection prevention) & HikariCP 5.1 connection pooling
- **Security:** BCrypt password hashing (`jBCrypt 0.4`), session security, role-based access control filters
- **Reporting & Export:** OpenPDF 1.3.40 (server-side PDF generation), Google Gson 2.10.1 (JSON charts)
- **Frontend:** HTML5, CSS3, JavaScript, Bootstrap 5.3.3, Bootstrap Icons 1.11, Chart.js
- **Build Tool:** Apache Maven 3.9.6 (Maven Wrapper `mvnw.cmd` included)
- **Target Container:** Apache Tomcat 10.1+

---

## 3. Project Directory Structure

```text
railway-freight-system/
├── pom.xml                                   # Master Maven Configuration
├── mvnw / mvnw.cmd / .mvn/                   # Portable Maven 3.9.6 Wrapper
├── src/
│   ├── main/
│   │   ├── java/com/railway/
│   │   │   ├── controller/                   # Jakarta Servlets (Controllers)
│   │   │   │   ├── admin/                    # Admin Dashboard, Wagons, Stations, Demurrage Rates, Users
│   │   │   │   │   ├── AdminDashboardServlet.java
│   │   │   │   │   ├── DemurrageRateServlet.java
│   │   │   │   │   ├── StationServlet.java
│   │   │   │   │   ├── UserServlet.java
│   │   │   │   │   └── WagonServlet.java
│   │   │   │   ├── operator/                 # Yard Operations (Arrivals, Departures, Console)
│   │   │   │   │   ├── ArrivalServlet.java
│   │   │   │   │   ├── DepartureServlet.java
│   │   │   │   │   └── OperatorDashboardServlet.java
│   │   │   │   ├── DemurrageCalculatorServlet.java
│   │   │   │   ├── InvoiceServlet.java
│   │   │   │   ├── LoginServlet.java
│   │   │   │   ├── LogoutServlet.java
│   │   │   │   ├── MovementHistoryServlet.java
│   │   │   │   ├── PaymentServlet.java
│   │   │   │   ├── ReportServlet.java
│   │   │   │   └── WagonTrackingServlet.java
│   │   │   ├── dao/                          # JDBC Data Access Objects
│   │   │   │   ├── DemurrageChargeDAO.java
│   │   │   │   ├── DemurrageRateDAO.java
│   │   │   │   ├── InvoiceDAO.java
│   │   │   │   ├── MovementDAO.java
│   │   │   │   ├── PaymentDAO.java
│   │   │   │   ├── StationDAO.java
│   │   │   │   ├── UserDAO.java
│   │   │   │   └── WagonDAO.java
│   │   │   ├── filter/                       # Security & RBAC Filter
│   │   │   │   └── AuthenticationFilter.java
│   │   │   ├── model/                        # JavaBeans (POJO Entities)
│   │   │   │   ├── DemurrageCharge.java
│   │   │   │   ├── DemurrageRate.java
│   │   │   │   ├── Invoice.java
│   │   │   │   ├── Movement.java
│   │   │   │   ├── Payment.java
│   │   │   │   ├── Station.java
│   │   │   │   ├── User.java
│   │   │   │   └── Wagon.java
│   │   │   ├── service/                      # Business & Demurrage Logic
│   │   │   │   ├── AuthService.java
│   │   │   │   ├── BillingService.java
│   │   │   │   ├── DashboardService.java
│   │   │   │   ├── DemurrageService.java
│   │   │   │   └── TrackingService.java
│   │   │   └── util/                         # DB Pool & Lifecycle Listeners
│   │   │       ├── AppContextListener.java
│   │   │       └── DBConnectionUtil.java
│   │   ├── resources/
│   │   │   ├── db.properties                 # MySQL Connection Pool Config
│   │   │   └── schema.sql                    # Database Schema & Seed Data
│   │   └── webapp/
│   │       ├── assets/
│   │       │   ├── css/style.css             # Enterprise Navy & White Theme
│   │       │   └── js/app.js                 # Validation & Client Scripts
│   │       ├── WEB-INF/
│   │       │   ├── web.xml                   # Servlet 6.0 Deployment Descriptor
│   │       │   └── views/                    # Protected MVC Views
│   │       │       ├── admin/                # dashboard.jsp, users.jsp
│   │       │       ├── billing/              # invoices.jsp, create-invoice.jsp, view-invoice.jsp, payments.jsp
│   │       │       ├── common/               # header.jsp, sidebar.jsp, footer.jsp
│   │       │       ├── demurrage/            # calculator.jsp, rates.jsp
│   │       │       ├── operator/             # dashboard.jsp, arrivals.jsp, departures.jsp
│   │       │       ├── reports/              # reports.jsp
│   │       │       ├── station/              # stations.jsp
│   │       │       ├── wagon/                # wagons.jsp, tracking.jsp, movements.jsp
│   │       │       └── login.jsp             # Login Portal
│   │       └── index.jsp                     # Landing Page
│   └── test/java/com/railway/                # JUnit 5 Integration Test Suites
```

---

## 4. Default Seed Accounts

| Role | Username | Password | Full Name | Access Scope |
| :--- | :--- | :--- | :--- | :--- |
| **ADMIN** | `admin` | `admin123` | Chief Freight Controller (Admin) | Full system control, station/wagon CRUD, tariff rates, user accounts, executive reports |
| **OPERATOR** | `operator1` | `operator123` | Rajesh Sharma (Station Operator) | Register arrivals/departures, track wagons, view charges, generate invoices & payments |
| **OPERATOR** | `operator2` | `operator123` | Priya Verma (Freight Terminal Operator) | Yard operations, tracking, demurrage calculation |

*Passwords are securely hashed using BCrypt (`$2a$10$...`) in the MySQL database.*

---

## 5. Database Schema & Tables

The MySQL database is named **`railway_freight_db`** and consists of 8 interconnected tables:

1. **`users`**: User authentication, BCrypt hashes, roles (`ADMIN`, `OPERATOR`), status (`ACTIVE`, `INACTIVE`).
2. **`stations`**: Railway freight yards (`station_code` UNIQUE, name, location, division, zone).
3. **`wagons`**: Fleet registers (`wagon_number` UNIQUE, type, capacity in tonnes, current station, status).
4. **`demurrage_rates`**: Configurable tariffs per wagon type (`free_hours`, `hourly_rate`, effective date, active flag).
5. **`movements`**: Complete transit history (source, destination, arrival timestamp, departure timestamp, status).
6. **`demurrage_charges`**: Automated calculations storing actual hours, permitted free hours, chargeable hours, rate, and amount.
7. **`invoices`**: Sequential tax invoice generation (`INV-YYYY-XXXX`), consignee details, GST (18%), total payable, payment status (`PENDING`, `PAID`, `OVERDUE`).
8. **`payments`**: Electronic and cash settlements linked to invoices, tracking transaction UTR, payment mode, and timestamp.

---

## 6. How to Build & Run on Apache Tomcat 10

### Step 1: Verify MySQL Database
Ensure your MySQL service is running and configured as specified in `src/main/resources/db.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/railway_freight_db?useSSL=false&serverTimezone=Asia/Kolkata&allowPublicKeyRetrieval=true&characterEncoding=utf8
db.username=root
db.password=password
```
*(If database is not yet created, execute `src/main/resources/schema.sql` in MySQL).*

### Step 2: Build the WAR with Maven Wrapper
Open PowerShell in the `railway-freight-system` directory:
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25.0.2"
.\mvnw.cmd clean package
```
This runs the full test suite (35 automated tests) and outputs the production artifact:
`target/railway-freight-system.war`

### Step 3: Deploy to Apache Tomcat 10
1. Copy `target/railway-freight-system.war` to your Tomcat 10 `webapps/` folder:
   ```text
   <Tomcat_10_Home>/webapps/railway-freight-system.war
   ```
2. Start Tomcat (`bin/startup.bat`). Tomcat will automatically unpack the WAR.
3. Open your browser and navigate to:
   ```text
   http://localhost:8080/railway-freight-system/
   ```

---

## 7. Automated Test Suite

Run the full automated test suite anytime using:
```powershell
.\mvnw.cmd test
```
**Results:** `35 tests run, 0 failures, 0 errors, 0 skipped`
- `DAOTest`: Verifies CRUD and relational queries across all 8 tables.
- `AuthServiceTest`: Verifies BCrypt authentication, invalid passwords, inactive users, and role resolution.
- `DashboardServiceTest`: Verifies dynamic KPI metric generation and monthly revenue mapping.
- `DemurrageServiceTest`: Verifies exact mathematical calculations, free hour deductions, and zero-floor constraints.
- `TrackingServiceTest`: Verifies wagon dispatching, arrival registration, and automatic demurrage trigger on departure.
- `WagonStationCRUDTest`: Verifies uniqueness validation and relational integrity.
- `DBConnectionTest`: Verifies HikariCP pool health and connection leasing.
# Railway-Freight-System
A web-based Railway Freight Management System that automates wagon tracking, station management, demurrage calculation, invoice generation, and payment records to improve operational efficiency, transparency, and accuracy in railway freight operations.
