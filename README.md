# Nexus Student Learning Management System (LMS) - H2 Edition

A premium, enterprise-grade Student LMS built with Java Servlets, JSP, H2 In-Memory Database, and Modern Glassmorphism UI.

## ✨ Refactored Features
- **Zero Configuration**: No MySQL installation required. The database is created and initialized automatically in-memory at runtime.
- **H2 Technology**: Uses H2 database with MySQL compatibility mode for high performance and zero-footprint deployment.
- **Improved Stability**: All API endpoints and DAOs have been refactored for professional-grade error handling and logging.
- **Ready for Demo**: Perfect for quick demonstrations, placement reviews, or local testing without server setup.

---

## 🚀 Running the Project (Zero Setup)

### 1. Build the Project
1. Open a terminal in the project root.
2. Run the following command (requires Maven):
   ```bash
   mvn clean package
   ```
3. This will generate `student-lms.war` in the `target/` directory.

### 2. Deploy and Run
1. Copy the `student-lms.war` to your Apache Tomcat `webapps/` folder.
2. Start Tomcat.
3. Access the application at: `http://localhost:8080/student-lms/`

*The database will be automatically created and populated with demo data (including the admin account) as soon as the application starts.*

---

## 🔑 Default Credentials

### Admin Account
- **Email**: `admin@lms.com`
- **Password**: `admin123`

### Student Account
- Register a new account directly from the UI. All data will persist as long as the Tomcat server remains running.

---

## 🛠 Tech Stack
- **Database**: H2 (In-Memory, MySQL Mode)
- **Backend**: Java Servlets, JDBC, Gson, JBCrypt
- **Frontend**: Vanilla ES6+, Modern CSS (Glassmorphism), Feather Icons
- **Logging**: Java Util Logging (JUL)
