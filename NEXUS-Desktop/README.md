# NEXUS Desktop Administration Application (JavaFX)

## Overview
The **NEXUS Desktop Administration Application** is a native JavaFX graphical user interface designed for university placement officers and placement cell administrators. It provides complete administrative control over:

1. **Campus Placement Drives** — Publishing, reviewing, and tracking company recruitment openings.
2. **Student Directory** — Browsing candidate academic dossiers, branches, CGPA eligibility, and placement status.
3. **Application Review Pipeline** — Shortlisting, accepting (placing), and rejecting student applications.
4. **Placement Metrics & Reports** — Executive KPIs, placement percentages, and official CSV exports.
5. **Binary Data Snapshots** — Java Object Serialization (`java.io.Serializable`, `ObjectOutputStream`, `ObjectInputStream`) with SHA-256 integrity checksum verification.

---

## Architectural Principles
- **Completely Isolated:** Located in `NEXUS-Desktop/` with its own independent Maven configuration (`pom.xml`).
- **Zero Backend Interference:** Communicates strictly with the existing Spring Boot backend over REST APIs (`http://localhost:8080`) using Java 11+ `java.net.http.HttpClient` and Jackson.
- **Background Concurrency:** All network and disk I/O operations execute on background threads via JavaFX `Task<T>`, ensuring the UI thread remains smooth and responsive.
- **NEXUS Brand Design:** Adheres to NEXUS brand styling (`#0F4A37` Dark Green, `#FEE054` Accent Yellow, `#FFFFFF` Cards, `#F5F7F6` Canvas).

---

## Prerequisites
- **JDK:** Java 21 LTS or compatible modern JDK installed (`java -version`).
- **Maven:** Use the provided wrapper script (`.\mvnw.cmd`) or global `mvn`.
- **Backend:** Ensure the Spring Boot backend is running on `http://localhost:8080`.

---

## Quick Start Commands

### 1. Launch the Spring Boot Backend (in terminal 1)
```powershell
cd Backend
.\mvnw.cmd spring-boot:run
```

### 2. Launch the NEXUS Desktop Admin App (in terminal 2)
```powershell
cd NEXUS-Desktop
.\mvnw.cmd javafx:run
```

---

## Running Unit Tests
To run the automated test suite for the desktop application:
```powershell
cd NEXUS-Desktop
.\mvnw.cmd test
```

---

## Administrator Demo Credentials
For testing in a local environment:
- **Email:** `admin.placement@nexus.edu`
- **Password:** `admin123`
*(A convenient **"Demo Fill Credentials"** button is also provided directly on the login screen).*
