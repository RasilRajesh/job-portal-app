# Job Portal Web Application

A comprehensive job portal web application built with **Spring Boot** and **Thymeleaf** templates for server-side rendering. This application connects job seekers with employers, providing a complete platform for job posting, searching, and application management.

## 🚀 Features

### For Job Seekers (Workers)
- **User Registration & Authentication** - Secure account creation and login
- **Profile Management** - Comprehensive profile with skills, experience, and personal information
- **Job Search & Browse** - Advanced search functionality with filters by location, job type, and keywords
- **Job Applications** - Apply to jobs with personalized cover letters
- **Application Tracking** - Monitor application status and receive updates
- **Dashboard** - Personal dashboard with application statistics and recent job listings

### For Employers
- **Company Profile Management** - Detailed company information and branding
- **Job Posting** - Create and publish job openings with detailed descriptions
- **Application Management** - Review, accept, or reject job applications
- **Candidate Communication** - Add notes and feedback for applicants
- **Analytics Dashboard** - Track job performance and application metrics
- **Job Management** - Edit, close, or reactivate job postings

### General Features
- **Responsive Design** - Mobile-friendly interface using Bootstrap 5
- **Role-based Access Control** - Different permissions for workers and employers
- **Real-time Updates** - Dynamic content updates without page refresh
- **Professional UI/UX** - Modern, intuitive interface with excellent user experience
- **Security** - Implemented with Spring Security for authentication and authorization

## 🛠 Technology Stack

### Backend
- **Java 17** - Programming language
- **Spring Boot 3.1.5** - Application framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Data persistence layer
- **Hibernate** - ORM framework
- **H2 Database** - In-memory database for development
- **Maven** - Dependency management

### Frontend
- **Thymeleaf** - Server-side template engine
- **Bootstrap 5.3.0** - CSS framework for responsive design
- **Font Awesome 6.4.0** - Icons and visual elements
- **Custom CSS & JavaScript** - Enhanced styling and interactivity

### Architecture
- **MVC Pattern** - Model-View-Controller architecture
- **Repository Pattern** - Data access layer abstraction
- **Service Layer** - Business logic separation
- **DTO Pattern** - Data transfer objects for clean API design

## 📁 Project Structure

```
job-portal-app/
├── src/main/java/com/jobportal/
│   ├── JobPortalApplication.java          # Main application class
│   ├── config/
│   │   ├── SecurityConfig.java            # Security configuration
│   │   └── DataInitializer.java           # Demo data setup
│   ├── controller/
│   │   ├── HomeController.java            # Home and public pages
│   │   ├── AuthController.java            # Authentication (login/register)
│   │   ├── JobController.java             # Job-related operations
│   │   ├── DashboardController.java       # User dashboards
│   │   ├── ProfileController.java         # Profile management
│   │   └── ApplicationController.java     # Application management
│   ├── model/
│   │   ├── User.java                      # User entity
│   │   ├── Job.java                       # Job entity
│   │   └── JobApplication.java            # Application entity
│   ├── repository/
│   │   ├── UserRepository.java            # User data access
│   │   ├── JobRepository.java             # Job data access
│   │   └── JobApplicationRepository.java  # Application data access
│   └── service/
│       ├── UserService.java               # User business logic
│       ├── JobService.java                # Job business logic
│       └── JobApplicationService.java     # Application business logic
├── src/main/resources/
│   ├── templates/                         # Thymeleaf templates
│   │   ├── layout/base.html               # Base layout template
│   │   ├── home.html                      # Home page
│   │   ├── auth/                          # Authentication templates
│   │   ├── jobs/                          # Job-related templates
│   │   ├── dashboard/                     # Dashboard templates
│   │   ├── profile/                       # Profile templates
│   │   └── applications/                  # Application templates
│   ├── static/
│   │   ├── css/style.css                  # Custom CSS styles
│   │   └── js/script.js                   # Custom JavaScript
│   └── application.properties             # Application configuration
└── pom.xml                                # Maven dependencies
```

## 🚦 Getting Started

### Prerequisites
- **Java 17** or higher
- **Maven 3.6+**
- **IDE** (IntelliJ IDEA, Eclipse, or VS Code)

### Installation & Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd job-portal-app
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the application**
   - Open your browser and navigate to: `http://localhost:8080`
   - The application will be running on port 8080

### Demo Accounts

The application comes with pre-configured demo accounts:

#### Employer Account
- **Username:** `employer`
- **Password:** `password`
- **Role:** Employer
- **Features:** Can post jobs, manage applications, view company dashboard

#### Job Seeker Account
- **Username:** `worker`
- **Password:** `password`
- **Role:** Worker/Job Seeker
- **Features:** Can search jobs, apply to positions, manage profile

### Database Access

The application uses H2 in-memory database for development:
- **H2 Console:** `http://localhost:8080/h2-console`
- **JDBC URL:** `jdbc:h2:mem:jobportal`
- **Username:** `sa`
- **Password:** (leave empty)

## 📊 Key Features Implementation

### 1. Thymeleaf Template Engine
- **Layout Inheritance** - Base template with header, navbar, and footer
- **Form Binding** - `th:object` and `th:field` for model binding
- **Conditional Rendering** - `th:if`, `th:unless` for dynamic content
- **Iteration** - `th:each` for displaying lists
- **Security Integration** - `sec:authorize` for role-based content

### 2. Spring Security Integration
- **Authentication** - Custom login form with username/password
- **Authorization** - Role-based access control (WORKER, EMPLOYER)
- **Password Encryption** - BCrypt for secure password storage
- **Session Management** - Secure session handling

### 3. Data Model Relationships
- **User-Job** - One-to-Many (User can post multiple jobs)
- **User-Application** - One-to-Many (User can have multiple applications)
- **Job-Application** - One-to-Many (Job can have multiple applications)

### 4. Business Logic
- **Job Search** - Full-text search with filters
- **Application Process** - Prevent duplicate applications
- **Status Management** - Track application lifecycle
- **Role-based Features** - Different functionality for workers vs employers

## 🎨 UI/UX Features

### Design Principles
- **Responsive Design** - Works on all device sizes
- **Modern Interface** - Clean, professional appearance
- **Intuitive Navigation** - Easy-to-use menu structure
- **Accessibility** - ARIA labels and semantic HTML
- **Performance** - Optimized loading and interactions

### Interactive Elements
- **Dynamic Forms** - Real-time validation and feedback
- **Status Indicators** - Visual application status tracking
- **Search Functionality** - Instant search with filters
- **Dashboard Widgets** - Interactive statistics and metrics

## 🔧 Configuration

### Application Properties
```properties
# Server Configuration
server.port=8080

# Database Configuration
spring.datasource.url=jdbc:h2:mem:jobportal
spring.jpa.hibernate.ddl-auto=create-drop

# Thymeleaf Configuration
spring.thymeleaf.cache=false
```

### Security Configuration
- **Public Endpoints** - Home, jobs listing, login, register
- **Authenticated Endpoints** - Dashboard, profile, applications
- **Role-specific Endpoints** - Job posting (employers), job applications (workers)

## 📈 Future Enhancements

### Planned Features
- **File Upload** - Resume and document management
- **Email Notifications** - Application status updates
- **Advanced Search** - Salary range, experience level filters
- **Company Reviews** - Employer rating system
- **Job Alerts** - Email notifications for matching jobs
- **API Integration** - RESTful API for mobile app
- **Real-time Chat** - Communication between employers and candidates

### Technical Improvements
- **Database Migration** - Production-ready database (PostgreSQL/MySQL)
- **Caching** - Redis for improved performance
- **Testing** - Comprehensive unit and integration tests
- **Monitoring** - Application metrics and logging
- **Docker** - Containerization for easy deployment

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 📞 Support

For support and questions:
- Create an issue in the repository
- Contact the development team
- Check the documentation

---

**Built with ❤️ using Spring Boot and Thymeleaf**

