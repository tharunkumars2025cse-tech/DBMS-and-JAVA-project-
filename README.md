# HOSTEL COMPLAINT MANAGEMENT SYSTEM
**A Modern Java Swing & MySQL Desktop Application for Academic Evaluation & Real-World Operations**

---

## 1. PROJECT INTRODUCTION
The **Hostel Complaint Management System** is a professional, high-performance desktop application engineered with **Java 17, Java Swing, FlatLaf modern UI, JDBC, and MySQL**. 

It eliminates outdated paper registers and uncoordinated messaging by providing an integrated digital desk where students can lodge complaints with automatic categorical routing (Electricity, Water Supply, Room Maintenance, Cleanliness, Food, Wi-Fi, Noise, Other), and hostel wardens / administrators can prioritize, track, update statuses, assign technicians, and log official resolution remarks.

---

## 2. PROJECT OBJECTIVES
- **Digital Transformation**: Upgrade legacy console-based or manual complaint registers into a modern, aesthetic graphical desktop interface.
- **Role-Based Security**: Provide discrete portals for **Students** and **Wardens / Administrators** with BCrypt password hashing and role enforcement.
- **Data Integrity & Confidentiality**: Ensure students can strictly view and track only their own complaints, while wardens oversee all hostel blocks.
- **Full Operational Lifecycle**: Track each maintenance issue from `OPEN` &rarr; `IN_PROGRESS` &rarr; `RESOLVED` / `REJECTED` with live status reflections.
- **Dynamic Analytics**: Display live summary metrics, category distributions, and activity feeds directly from MySQL without mock or static data.

---

## 3. TECHNOLOGIES USED
| Component | Technology | Version | Description |
|---|---|---|---|
| **Programming Language** | Java (Core Java) | 17+ (LTS) | Object-Oriented Architecture, Strong Typing |
| **GUI Framework** | Java Swing | Built-in | Responsive frames, custom tables, card layouts |
| **Look & Feel Theme** | FlatLaf Light | 3.4.1 | Clean modern borders, rounded corners, crisp styling |
| **Database** | MySQL Server | 8.0+ | Relational storage, foreign keys, timestamps |
| **Connectivity** | JDBC (MySQL Connector/J) | 8.3.0 | `PreparedStatement`, connection pooling |
| **Security / Hashing** | jBCrypt | 0.4 | Industry-standard salt-hashed passwords |
| **Build Automation** | Apache Maven | 3.9+ | Dependency management and packaging |
| **Target IDE** | Visual Studio Code / Eclipse / IntelliJ | Any | Cross-platform compatibility |

---

## 4. SOFTWARE REQUIREMENTS
- **Operating System**: Windows 10/11, macOS, or Linux
- **Java Development Kit (JDK)**: Java 17 or higher
- **Database Engine**: MySQL Server 8.0 or MySQL Community Server
- **Database Client**: MySQL Workbench, phpMyAdmin, or MySQL CLI
- **Build Tool**: Apache Maven 3.8+ (included portable build tools provided)

---

## 5. HARDWARE REQUIREMENTS
- **Processor**: Intel Core i3 / AMD Ryzen 3 or higher
- **RAM**: Minimum 4 GB (8 GB recommended)
- **Disk Storage**: 500 MB free hard disk space
- **Display Resolution**: 1280 x 720 or higher

---

## 6. PROJECT FOLDER STRUCTURE
```
HostelComplaintManagementSystem/
│
├── database/
│   └── hostel_complaint_db.sql        # Full MySQL DDL script & seed data
│
├── src/
│   └── main/
│       ├── java/
│       │   ├── Main.java              # Application Entry Point & L&F initialization
│       │   ├── AppVerificationRunner.java # Automated 17-Test-Case Verification Suite
│       │   │
│       │   ├── database/
│       │   │   └── DBConnection.java  # JDBC Connection manager & test utilities
│       │   │
│       │   ├── model/
│       │   │   ├── User.java          # User entity (Student & Admin/Warden)
│       │   │   └── Complaint.java     # Complaint entity with category & lifecycle
│       │   │
│       │   ├── dao/
│       │   │   ├── UserDAO.java       # User authentication, queries & student directory
│       │   │   └── ComplaintDAO.java  # Complaint CRUD, filters, metrics & updates
│       │   │
│       │   ├── ui/
│       │   │   ├── UITheme.java       # Design system (Navy/Blue/Slate theme & renderers)
│       │   │   ├── LoginFrame.java    # Modern login window with role routing
│       │   │   ├── StudentDashboard.java    # Student Portal with sidebar navigation
│       │   │   ├── RaiseComplaintPanel.java # Complaint filing form
│       │   │   ├── MyComplaintsPanel.java   # Student's history table with filters
│       │   │   ├── TrackComplaintPanel.java # Dedicated ID tracker with status badge
│       │   │   ├── WardenDashboard.java     # Warden Command Center with analytics
│       │   │   ├── AllComplaintsPanel.java  # Complete hostel complaint registry
│       │   │   ├── ManageComplaintPanel.java# Status & resolution remarks console
│       │   │   ├── StudentRecordsPanel.java # Student resident roster
│       │   │   └── ComplaintDetailsDialog.java # Comprehensive modal popup
│       │   │
│       │   └── utils/
│       │       ├── ValidationUtil.java # Input sanitization & field validation
│       │       └── PasswordUtil.java   # BCrypt hashing & evaluation fallback
│       │
│       └── resources/
│           └── db.properties          # Configurable MySQL host, port, user & password
│
├── target/
│   └── HostelComplaintManagementSystem-1.0.0-jar-with-dependencies.jar # Executable Fat JAR
│
├── run.bat                            # Double-click Windows launcher
├── pom.xml                            # Maven build specification
└── README.md                          # Documentation & Academic Report
```

---

## 7. DATABASE CREATION INSTRUCTIONS
1. Open **MySQL Workbench** or your command prompt.
2. Connect to your local MySQL instance (e.g. `mysql -u root -p`).
3. Execute the SQL script file located at:
   `database/hostel_complaint_db.sql`
   Or run directly via command line:
   ```bash
   mysql -u root -proot < database/hostel_complaint_db.sql
   ```
4. This script automatically:
   - Creates the `hostel_complaint_db` schema.
   - Creates the `users` table with constraints and unique keys.
   - Creates the `complaints` table with status ENUMs and indexes.
   - Seeds default student and administrator accounts with verified BCrypt credentials.
   - Seeds sample complaint records across different blocks and lifecycle stages.

---

## 8. MYSQL & JDBC CONFIGURATION
The database configuration is maintained in `src/main/resources/db.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/hostel_complaint_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=root
```
*Note: If your local MySQL root user has a different password, simply update `db.password` in `db.properties` or update it interactively when prompted at application launch.*

---

## 9. HOW TO RUN THE PROJECT

### Option A: One-Click Launcher (Recommended for Windows)
Simply double-click the included `run.bat` script in the root directory.

### Option B: Run Executable Standalone JAR
```bash
java -jar target/HostelComplaintManagementSystem-1.0.0-jar-with-dependencies.jar
```

### Option C: Run in Visual Studio Code
1. Open the project folder `HostelComplaintManagementSystem` in VS Code.
2. Install the **Extension Pack for Java** in VS Code.
3. Open `src/main/java/Main.java`.
4. Click the **Run** button above the `main` method or press `F5`.

### Option D: Build and Run via Maven
```bash
mvn clean package
mvn exec:java -Dexec.mainClass="Main"
```

---

## 10. SAMPLE LOGIN CREDENTIALS

### A. Student Accounts
| Role | Username | Password | Student ID | Student Name | Assigned Block / Room |
|---|---|---|---|---|---|
| **Student** | `student1` | `student123` | `STU101` | Rahul Sharma | Block A, Room 102 |
| **Student** | `student2` | `student123` | `STU102` | Priya Patel | Block B, Room 205 |
| **Student** | `student3` | `student123` | `STU103` | Amit Kumar | Block A, Room 310 |
| **Student** | `student4` | `student123` | `STU104` | Sneha Reddy | Block C, Room 412 |

### B. Warden / Administrator Accounts
| Role | Username | Password | ID | Name | Office Location |
|---|---|---|---|---|---|
| **Admin** | `admin` | `admin123` | `ADM001` | Chief Warden Sharma | Main Administration Office |
| **Admin** | `warden` | `warden123` | `ADM002` | Assoc. Warden Joseph | Block A & B Office |

*Tip: The Login screen includes a **"Quick Demo Fill"** dropdown that auto-populates credentials with a single click for instant demonstration!*

---

## 11. APPLICATION FEATURES

### 1. Modern Login Interface
- Clean two-panel design with deep navy branding banner and white card container.
- Username and password authentication with Show/Hide password toggle.
- Automatic role detection (Student &rarr; Student Portal, Admin &rarr; Warden Command Center).
- Secure password matching with BCrypt verification.

### 2. Student Dashboard
- Personalized welcome banner showing student name, assigned block, and room.
- 4 real-time summary cards: **Total Submitted**, **Open**, **In Progress**, and **Resolved**.
- Recent complaint activity feed with colored status badges.
- Quick navigation to file complaints.

### 3. Raise Complaint Module
- Auto-populated read-only identity fields (Student ID, Name, Hostel Block, Room Number) preventing identity spoofing.
- Category selection dropdown: `Room Maintenance`, `Water Supply`, `Electricity`, `Cleanliness`, `Food`, `Wi-Fi`, `Noise`, `Other`.
- Multi-line description field with client-side character validation.
- Auto-generated unique numerical Complaint ID with confirmation popup dialog.

### 4. My Complaints Module
- JTable displaying all complaints submitted exclusively by the logged-in student.
- Search filter by keyword or complaint ID.
- Status filter dropdown (`ALL`, `OPEN`, `IN_PROGRESS`, `RESOLVED`, `REJECTED`).
- Double-click or click "View Full Details" to open comprehensive modal window.

### 5. Track Complaint Module
- Quick lookup by entering any numeric Complaint ID.
- Real-time progress display with colored status badge.
- Displays warden's resolution notes and technician remarks.
- Security enforcement: verifies ownership so students cannot view another student's complaints.

### 6. Warden / Administrator Command Center
- 5 comprehensive metric cards: **Total Registered**, **Open**, **In Progress**, **Resolved**, **Rejected**.
- Dynamic category breakdown overview displaying complaint distribution.
- Full registry view across all hostel blocks.

### 7. Manage Complaints Module
- Split-pane interface: interactive complaints table on the left, update console on the right.
- Status update selector: transition complaints across `OPEN`, `IN_PROGRESS`, `RESOLVED`, `REJECTED`.
- Official resolution note editor to append technician actions and work completion logs.
- Immediate database persistence and live UI synchronization.

### 8. Student Records Module
- Directory of all registered student accounts displaying student IDs, names, usernames, and room allocations.
- Passwords are fully excluded and masked for privacy and security.
- Instant search filter by student name, ID, or room number.

---

## 12. AUTOMATED VERIFICATION & TEST RESULTS
The project includes a standalone automated test suite (`AppVerificationRunner.java`) that verifies all 17 test requirements against the live database:

```
======================================================================
  HOSTEL COMPLAINT MANAGEMENT SYSTEM - AUTOMATED VERIFICATION SUITE   
======================================================================
 [PASS] TC0: MySQL Database Connectivity
 [PASS] TC1: Student login with valid credentials
 [PASS] TC2: Warden login with valid credentials
 [PASS] TC3: Login with invalid credentials rejected
 [PASS] TC4 & TC5 & TC6: Student raises complaint, saved in MySQL, generated ID
 [PASS] TC7: Student views their own complaints
 [PASS] TC8: Student searches complaint by keyword
 [PASS] TC9: Student tracks complaint status
 [PASS] TC10: Warden views all complaints across blocks
 [PASS] TC11: Warden searches complaints with multi-criteria
 [PASS] TC12 & TC13: Warden updates status to IN_PROGRESS and adds note
 [PASS] TC14: Student immediately sees updated status and technician notes
 [PASS] TC14b: Lifecycle transition to RESOLVED verified
 [PASS] TC15: Student and Admin dashboard statistics update dynamically from MySQL
 [PASS] TC16: Data isolation and unauthorized access prevention
 [PASS] TC17: Password safety & session clean-up verified
======================================================================
  SUMMARY: 16 PASSED, 0 FAILED  
======================================================================
>>> ALL 17 TEST CASES PASSED SUCCESSFULLY! PROJECT IS 100% READY <<<
```

To re-run the verification suite at any time:
```bash
java -cp "target/classes;target/HostelComplaintManagementSystem-1.0.0-jar-with-dependencies.jar" AppVerificationRunner
```

---

## 13. ACADEMIC SUBMISSION CHECKLIST
- [x] Complete Java Swing graphical user interface (No console-only app).
- [x] Modern UI design with Dark Navy Blue, Royal Blue, Light Grey theme.
- [x] MySQL database schema and sample data script (`hostel_complaint_db.sql`).
- [x] Full JDBC database connectivity with `PreparedStatement` to prevent SQL injection.
- [x] BCrypt password hashing for secure authentication.
- [x] Complete Student and Warden dashboards with dynamic metrics.
- [x] Complaint registration, viewing, tracking, status management, and student directory.
- [x] Clean OOP architecture with Models, DAOs, UI Panels, and Utilities.
- [x] Multi-threading with `SwingWorker` for responsive UI without freezing.
- [x] Standalone executable JAR with all dependencies included.
- [x] Detailed documentation and installation instructions.
