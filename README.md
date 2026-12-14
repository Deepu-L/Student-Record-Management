# Student Record Management System (Java 21 + Spring Boot 3)

A clean, modern, and beginner-friendly **Student Record Management System** built entirely with **Java 21**, **Spring Boot 3**, **Spring MVC**, **Spring Data JPA**, **Spring Security**, **Thymeleaf**, **MySQL**, and **HTML5/CSS3 (Glassmorphism UI)**.

---

## Features
1. **Admin Login & Logout** secured by Spring Security.
2. **Dashboard** displaying total students, department count, department distribution chart, and recent admissions.
3. **Add New Student** with server-side validation and duplicate USN detection.
4. **View All Students** in a responsive dark-glassmorphism table.
5. **Edit Student Details** with pre-populated forms.
6. **Delete Student Records** with a dedicated confirmation screen (pure HTML/CSS, no JavaScript popups).
7. **Search Students** by Full Name or USN.
8. **Filter Students** by Department and Semester.
9. **Individual Student Profile Page** showing complete academic and personal details.

---

## Java OOP Concepts Demonstrated
This project is structured to clearly demonstrate core Object-Oriented Programming concepts for academic evaluation:

| OOP Concept | Where It Is Implemented |
| :--- | :--- |
| **Classes & Objects** | `Student`, `Person`, `AdminProfile`, `DashboardStats`, `StudentController` |
| **Encapsulation** | Private fields with getters, setters, and validation in `Person.java` and `Student.java` |
| **Constructors** | Default and parameterized constructors using `super(...)` in `Person`, `Student`, and `AdminProfile` |
| **Abstraction** | Abstract base class `Person` (`@MappedSuperclass`) with abstract method `getRoleDescription()`, plus `StudentService` interface |
| **Inheritance** | `Student extends Person` and `AdminProfile extends Person` |
| **Polymorphism** | Method overriding (`getRoleDescription()`) invoked polymorphically via `List<Person>` in `StudentServiceImpl` |
| **Interfaces** | `StudentService` implemented by `StudentServiceImpl`, and `StudentRepository extends JpaRepository` |
| **Collections** | `List<Student>`, `Map<String, Long>`, `Set<String>`, and `List<Person>` in `StudentServiceImpl` and `DashboardStats` |
| **Exception Handling** | Custom exceptions (`StudentNotFoundException`, `DuplicateUsnException`) + `@ControllerAdvice` (`GlobalExceptionHandler`) + `try/catch` |

---

## Required Software
1. **Java Development Kit (JDK) 21** — Verify with `java -version`
2. **Apache Maven 3.9+** — Verify with `mvn -version`
3. **MySQL Server 8.0+** — Running on `localhost:3306`
4. **VS Code** (with *Extension Pack for Java* & *Spring Boot Extension Pack*) or **IntelliJ IDEA**

---

## Step 1: MySQL Database Setup
1. Start your MySQL Server.
2. Open Terminal (macOS/Linux) or MySQL Workbench and run the initialization script located in `database/schema.sql`:
   ```bash
   mysql -u root -p < database/schema.sql
   ```
   Or manually run these SQL commands in MySQL:
   ```sql
   CREATE DATABASE IF NOT EXISTS srms_db;
   ```
   *(Spring Boot JPA is configured with `spring.jpa.hibernate.ddl-auto=update`, so it will also automatically create or update the `students` table on startup.)*

---

## Step 2: Configure Database Credentials
Open `src/main/resources/application.properties` and update your MySQL username and password:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/srms_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

---

## Step 3: Open & Run the Project

### Option A: Run from Terminal (macOS / Linux / Windows)
```bash
cd Student_Record_Management_System
mvn spring-boot:run
```

### Option B: Run in VS Code
1. Open VS Code -> **File** -> **Open Folder...** -> Select `Student_Record_Management_System`.
2. Wait for Maven to download dependencies.
3. Open `src/main/java/com/srms/StudentRecordManagementApplication.java`.
4. Click the **Run** button above the `main` method.

### Option C: Run in IntelliJ IDEA
1. Open IntelliJ IDEA -> **Open** -> Select the `Student_Record_Management_System` folder (or `pom.xml`).
2. Wait for Maven indexing to finish.
3. Run `StudentRecordManagementApplication`.

---

## Step 4: Access the Website
- **Localhost URL:** `http://localhost:8080`
- **Default Admin Username:** `admin`
- **Default Admin Password:** `admin123`
