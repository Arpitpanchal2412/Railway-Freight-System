# Technical Viva & Project Defense Guide
## Automated Railway Freight Wagon Tracking & Demurrage Billing System

This guide prepares you for common oral defense (viva voce) questions asked by external examiners and professors for Advanced Java projects.

---

### Q1: Why did you use `jakarta.*` packages instead of `javax.*`?
**Answer:**  
In 2019, Oracle transitioned Java EE to the Eclipse Foundation under the Jakarta EE brand. Starting with **Jakarta EE 9 (Servlet 5.0)** and **Jakarta EE 10 (Servlet 6.0)**, the namespace officially shifted from `javax.servlet.*` to `jakarta.servlet.*`. Because our project is specifically targeted for **Apache Tomcat 10+**, which implements Jakarta EE 10, using `jakarta.*` is mandatory; legacy `javax.*` packages will not run on Tomcat 10 without migration.

---

### Q2: What is the architectural role of the MVC design pattern here?
**Answer:**  
MVC cleanly decouples our application:
- **Model (JavaBeans / POJOs):** Represents data entities (`Wagon`, `Movement`, `Invoice`) and business state.
- **View (JSP + JSTL):** Renders dynamic HTML, formatted with Bootstrap 5 and JSTL tags, without embedded Java scriptlets (`<% %>`).
- **Controller (Jakarta Servlets):** Intercepts HTTP requests, validates parameters, delegates to the Service layer, sets request/session attributes, and forwards to the appropriate JSP view.
This ensures modularity, high maintainability, and clean separation of concerns.

---

### Q3: Why did you choose raw JDBC with `PreparedStatement` over Hibernate / JPA?
**Answer:**  
1. **Lightweight & High Performance:** Raw JDBC eliminates heavy ORM overhead, reflection latency, and bytecode proxying, maximizing raw throughput.
2. **Deterministic SQL Control:** We can craft optimized queries with multi-table joins (`movements` joined with `wagons`, `stations`, and `users`) and aggregation functions.
3. **Security Against SQL Injection:** `PreparedStatement` compiles SQL queries ahead of time and treats user inputs strictly as typed parameters, neutralizing SQL injection attempts entirely.

---

### Q4: How does HikariCP improve database performance?
**Answer:**  
Opening and closing raw physical database connections involves TCP handshakes, TLS negotiation, and MySQL authentication, which can take 50–100ms per request. **HikariCP** maintains a pool of pre-established, healthy connections. A servlet borrows a connection from the pool in microseconds, executes its query, and returns it to the pool upon closing. HikariCP also handles connection validation, leak detection, and idle timeouts automatically.

---

### Q5: How is user password security handled?
**Answer:**  
We use **BCrypt** (`jBCrypt 0.4`). BCrypt incorporates a salt to protect against rainbow table attacks and is an adaptive hash function whose work factor (computational cost) can be scaled over time. Passwords are never stored in plain text. On login, `BCrypt.checkpw(plainPassword, storedHash)` verifies the candidate password against the stored salt and hash.

---

### Q6: How does the Automatic Demurrage Calculation work?
**Answer:**  
When an operator registers a wagon departure:
1. The system retrieves the arrival and departure timestamps.
2. Dwell duration is computed:
   $$\text{Actual Dwell Hours} = \frac{\text{Duration in Milliseconds}}{1000 \times 60 \times 60}$$
3. The system queries `demurrage_rates` for the wagon type to find permitted free hours (e.g., 9.00 hrs for `BOXN`) and hourly rate (e.g., ₹150.00/hr).
4. Excess hours are calculated:
   $$\text{Chargeable Hours} = \max(0.00, \text{Actual Hours} - \text{Free Hours})$$
5. Demurrage penalty is assessed:
   $$\text{Demurrage Amount} = \text{Chargeable Hours} \times \text{Hourly Rate}$$
6. The record is persisted to `demurrage_charges`, making it immediately eligible for GST tax invoice generation.

---

### Q7: How does PDF invoice generation work without external servers?
**Answer:**  
We integrated **OpenPDF** (`com.github.librepdf:openpdf`), a pure Java library. When a user requests `/invoices?action=pdf&id=X`, `BillingService` constructs an in-memory PDF document containing the Indian Railways header, consignee GSTIN, itemized demurrage breakdown, and GST tax computation. It sets the response content type to `application/pdf` and directly streams the binary bytes to `response.getOutputStream()`, allowing instant viewing and printing in the browser.

---

### Q8: How is unauthorized access prevented?
**Answer:**  
We implemented [`AuthenticationFilter`](file:///C:/Users/arpit/OneDrive/Desktop/cg/railway-freight-system/src/main/java/com/railway/filter/AuthenticationFilter.java), an intercepting Jakarta Servlet Filter configured on `/*`:
1. It bypasses public URLs (`/login`, `/logout`, `/assets/*`).
2. For all protected paths, it verifies the existence of an active HTTP session and `User` object.
3. For administrative routes (`/admin/*`), it checks `currentUser.isAdmin()`. If an unauthorized operator attempts access, they are denied and redirected to `/operator/dashboard?error=access_denied`.
4. It attaches security headers (`Cache-Control: no-cache, no-store`, `X-Content-Type-Options: nosniff`, `X-Frame-Options: SAMEORIGIN`).
