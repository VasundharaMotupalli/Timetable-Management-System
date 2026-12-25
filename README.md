# College Timetable Management System

A Spring Boot + Spring Data JPA + Spring Security + MySQL application with a static HTML/JavaScript frontend and REST API.

## Technology stack

- Java 17 language target (can be built with a newer JDK such as JDK 26)
- Spring Boot 3.3.5
- Spring Web (REST API)
- Spring Data JPA / Hibernate
- Spring Security (HTTP Basic authentication)
- MySQL Connector/J
- HTML, Bootstrap, JavaScript
- Maven

## Requirements

1. JDK 17 or later (your JDK 26.0.2 is suitable for this Java 17 target).
2. Apache Maven 3.6.3 or later (Maven 3.10.3 is suitable).
3. MySQL Server running locally.
4. IntelliJ IDEA or another Java IDE (optional).

## Run on Windows

1. Extract this ZIP file.
2. Open Command Prompt in the extracted `timetable-system` folder (the folder containing `pom.xml`).
3. Set your MySQL root password for this terminal session:

   **Command Prompt:**
   ```cmd
   set DB_PASSWORD=your_mysql_root_password
   ```

   **PowerShell:**
   ```powershell
   $env:DB_PASSWORD="your_mysql_root_password"
   ```

   Replace the example with your actual MySQL password. Do not share your password.

4. Confirm Java and Maven:
   ```cmd
   java -version
   mvn --version
   ```
5. Start the application:
   ```cmd
   mvn clean spring-boot:run
   ```
6. When the console says the application has started, open:
   `http://localhost:8080`

The application connects to `localhost:3306` and creates the `timetable` database if it does not exist. JPA creates/updates tables using `spring.jpa.hibernate.ddl-auto=update`.

## First login

On a brand-new empty database, the application creates this initial administrator:

- Username: `admin`
- Password: `admin123`

Sign in and change the default password before using the application beyond local testing. Create faculty and student accounts from the admin Users section.

## Add data in this order

1. Departments
2. Sections
3. Subjects and rooms
4. Periods
5. Faculty and student users
6. Timetable entries
7. Publish timetable

A student user should be assigned to a section. A faculty user should have role `FACULTY`.

## REST API

The frontend calls the backend under `/api`. See [API_DOCUMENTATION.md](API_DOCUMENTATION.md) for endpoints, authentication and example request bodies.

## Database configuration

The defaults are in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/timetable?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD:root}
spring.jpa.hibernate.ddl-auto=update
```

Set `DB_PASSWORD` to your actual MySQL password. The `root` fallback is only a convenience for local practice; change it or use an environment variable on your machine.

## Important security note

This is a learning/local project. It uses HTTP Basic authentication over local HTTP and disables CSRF because the frontend sends credentials in an Authorization header. Do not deploy it publicly as-is. For production, use HTTPS, safer session/token handling, stronger account setup and secret management.
