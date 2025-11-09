# AquaScan HMPI Analysis Platform - Java Edition

A comprehensive Java-based platform for Heavy Metal Pollution Index (HMPI) analysis of groundwater systems, built with Spring Boot and Hibernate.

## 🚀 Features

- **Automated HMPI Computation**: Calculate Heavy Metal Pollution Indices using standardized methodologies
- **File Processing**: Support for CSV and Excel file uploads with automatic metal detection
- **Spatial Analysis**: Interactive maps with geographic visualization of sample locations
- **Data Visualization**: Charts and graphs for comprehensive analysis
- **Export Capabilities**: Export results in CSV, JSON, and PDF formats
- **Modern Web Interface**: Responsive design with Bootstrap and interactive components

## 🏗️ Architecture

### Backend (Spring Boot)
- **Spring Boot 3.2.0** - Main framework
- **Spring Data JPA** - Data persistence layer
- **Hibernate** - ORM for database operations
- **MySQL/PostgreSQL** - Database support
- **Apache POI** - Excel file processing
- **OpenCSV** - CSV file processing
- **iText7** - PDF generation
- **JFreeChart** - Chart generation

### Frontend (Thymeleaf + Bootstrap)
- **Thymeleaf** - Server-side templating
- **Bootstrap 5** - UI framework
- **Leaflet** - Interactive maps
- **Chart.js** - Client-side charts
- **Font Awesome** - Icons

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- MySQL 8.0 or PostgreSQL 12 or higher
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

## 🛠️ Installation & Setup

### 1. Clone the Repository
```bash
git clone <repository-url>
cd AquaScan-Java
```

### 2. Database Setup

#### MySQL Setup
```sql
CREATE DATABASE hmpi_db;
CREATE USER 'hmpi_user'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON hmpi_db.* TO 'hmpi_user'@'localhost';
FLUSH PRIVILEGES;
```

#### PostgreSQL Setup
```sql
CREATE DATABASE hmpi_db;
CREATE USER hmpi_user WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE hmpi_db TO hmpi_user;
```

### 3. Configuration

Update `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/hmpi_db?useSSL=false&serverTimezone=UTC
    username: hmpi_user
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver
```

### 4. Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will be available at `http://localhost:8080`

## 📊 Usage

### 1. Upload Dataset
- Navigate to the upload page
- Select a CSV or Excel file containing water sample data
- The system will automatically detect metal columns and process the data

### 2. View Analysis
- Explore sample data in tabular format
- View spatial distribution on interactive maps
- Analyze HMPI values and risk categories

### 3. Export Results
- Export data in CSV, JSON, or PDF formats
- Generate comprehensive reports with charts and analysis

## 🔧 API Endpoints

### File Upload
- `POST /api/upload` - Upload and process dataset files

### Data Retrieval
- `GET /api/results` - Get processed analysis results
- `GET /api/user/{userId}` - Get user information
- `GET /api/history/{userId}` - Get user analysis history

### User Management
- `POST /api/register` - Register new user

## 📁 Project Structure

```
src/
├── main/
│   ├── java/com/aquascan/
│   │   ├── entity/          # JPA entities
│   │   ├── repository/      # Data repositories
│   │   ├── service/         # Business logic
│   │   ├── controller/      # REST and web controllers
│   │   └── dto/            # Data transfer objects
│   └── resources/
│       ├── templates/       # Thymeleaf templates
│       └── application.yml  # Configuration
└── test/                   # Test files
```

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=HmpiCalculationServiceTest
```

## 🚀 Deployment

### Docker Deployment
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/hmpi-analysis-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Production Configuration
- Update database connection settings
- Configure security settings
- Set up logging configuration
- Configure file upload limits

## 🔒 Security

- Spring Security integration ready
- Input validation and sanitization
- File upload security measures
- SQL injection prevention through JPA

## 📈 Performance

- Database connection pooling
- Lazy loading for large datasets
- Efficient file processing
- Optimized queries with JPA

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Support

For support and questions:
- Create an issue in the repository
- Check the documentation
- Review the API documentation

## 🔄 Migration from Python Version

This Java version provides equivalent functionality to the original Python Flask application:

### Key Differences:
- **Database**: MySQL/PostgreSQL instead of MongoDB
- **Frontend**: Thymeleaf instead of React
- **File Processing**: Apache POI instead of pandas
- **Charts**: JFreeChart instead of Plotly
- **PDF**: iText7 instead of ReportLab

### Migration Benefits:
- Better type safety with Java
- Improved performance and scalability
- Enterprise-grade security features
- Better integration with Java ecosystem
- More maintainable codebase structure
