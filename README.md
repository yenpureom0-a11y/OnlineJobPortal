# Online Job Portal

A web-based job portal application developed using Java. It connects job seekers and employers through a platform where users can explore job opportunities, manage job postings, and handle job applications.

## Technologies Used

- **Backend:** Java 26, JDBC, Jakarta Servlets
- **Frontend:** HTML, CSS, JavaScript
- **Database:** MySQL
- **Tools:** Eclipse IDE, Apache Maven, Apache Tomcat 10.1

## Key Features

- User Registration and Login
- Role-Based Access (Admin, Employer, Job Seeker)
- Job Posting and Management
- Job Search
- Job Application Management
- Resume Management
- Company Management
- Interview Management
- Dashboard Management

## Project Architecture

The project follows a layered architecture:

- **Model:** Manages application data.
- **DAO:** Handles database operations using JDBC.
- **Controller:** Handles HTTP requests using Servlets.
- **Utility:** Provides database connectivity and common functions.

## Project Structure

```text
OnlineJobPortal/
├── src/main/java/com/jobportal/
│   ├── controller/
│   ├── dao/
│   ├── model/
│   └── util/
├── src/main/webapp/
│   ├── assets/
│   ├── WEB-INF/
│   └── HTML Pages
├── src/test/
├── pom.xml
└── README.md
```

## Installation and Setup

1. Clone this repository.
2. Import the project into Eclipse as a Maven project.
3. Create the MySQL database `job_portal_db`.
4. Configure database credentials using environment variables.
5. Build the project using:

   ```bash
   mvn clean package
   ```

6. Configure Apache Tomcat 10.1 in Eclipse.
7. Deploy and run the application.

## What I Learned

- Java Web Application Development
- JDBC Database Connectivity
- Servlet-Based Request Handling
- DAO and MVC Architecture
- MySQL Database Management
- Maven Project Management

## Author

**Om Yenpure**

BCA Student | Java Developer

**GitHub:** Add your GitHub profile link here.
