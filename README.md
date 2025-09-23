# Tasky Manager

A full-stack task management application built with Spring Boot and Angular, featuring JWT authentication and real-time task management capabilities.

## 🚀 Features

- **User Authentication**: Secure JWT-based authentication system
- **Task Management**: Create, read, update, and delete tasks
- **Real-time Updates**: Live task status updates and statistics
- **Responsive Design**: Modern, mobile-friendly UI with Angular Material
- **Docker Support**: Complete containerization for easy deployment
- **Database Integration**: MySQL database with proper data persistence

## 🏗️ Architecture

### Backend (Spring Boot)
- **Java 17** with Spring Boot 3.2.0
- **Spring Security** with JWT authentication
- **Spring Data JPA** with Hibernate
- **MySQL** database integration
- **RESTful API** with proper error handling
- **BCrypt** password encryption

### Frontend (Angular)
- **Angular 17+** with TypeScript
- **Angular Material** for modern UI components
- **RxJS** for reactive programming
- **HTTP Interceptors** for JWT token management
- **Route Guards** for authentication protection
- **Responsive Design** with SCSS

### Database
- **MySQL 8.0** with proper indexing
- **JPA Entities** with relationships
- **Data validation** and constraints

## 📋 Prerequisites

Before running the application, ensure you have the following installed:

- **Java 17** or higher
- **Node.js 18** or higher
- **npm** or **yarn**
- **Docker** and **Docker Compose** (for containerized deployment)
- **MySQL 8.0** (for local development)

## 🚀 Quick Start with Docker

The easiest way to run the application is using Docker Compose:

### 1. Clone the Repository
```bash
git clone <repository-url>
cd tasky
```

### 2. Environment Configuration
```bash
# Copy the example environment file
cp env.example .env

# Edit the environment variables as needed
nano .env
```

### 3. Run with Docker Compose
```bash
# Build and start all services
docker-compose up --build

# Or run in detached mode
docker-compose up --build -d
```

### 4. Access the Application
- **Frontend**: http://localhost:4200
- **Backend API**: http://localhost:8080/api
- **Database**: localhost:3306

## 🛠️ Local Development Setup

### Backend Setup

1. **Navigate to backend directory**
```bash
cd backend
```

2. **Install dependencies and run**
```bash
# Using Maven
mvn clean install
mvn spring-boot:run

# Or using your IDE
# Run TaskyManagerApplication.java
```

3. **Backend will be available at**: http://localhost:8080/api

### Frontend Setup

1. **Navigate to frontend directory**
```bash
cd frontend
```

2. **Install dependencies**
```bash
npm install
```

3. **Start development server**
```bash
ng serve
```

4. **Frontend will be available at**: http://localhost:4200

### Database Setup

1. **Install MySQL 8.0**
2. **Create database**
```sql
CREATE DATABASE tasky_db;
CREATE USER 'tasky_user'@'localhost' IDENTIFIED BY 'tasky_password';
GRANT ALL PRIVILEGES ON tasky_db.* TO 'tasky_user'@'localhost';
FLUSH PRIVILEGES;
```

3. **Update application.yml** with your database credentials

## 📚 API Documentation

### Authentication Endpoints

#### Register User
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "password123"
}
```

#### Login User
```http
POST /api/auth/login
Content-Type: application/json

{
  "usernameOrEmail": "johndoe",
  "password": "password123"
}
```

#### Validate Token
```http
POST /api/auth/validate
Content-Type: application/json

{
  "token": "your-jwt-token"
}
```

### Task Endpoints

#### Get All Tasks
```http
GET /api/tasks
Authorization: Bearer your-jwt-token
```

#### Get Task by ID
```http
GET /api/tasks/{id}
Authorization: Bearer your-jwt-token
```

#### Create Task
```http
POST /api/tasks
Authorization: Bearer your-jwt-token
Content-Type: application/json

{
  "title": "Complete project",
  "description": "Finish the task management application",
  "status": "PENDING"
}
```

#### Update Task
```http
PUT /api/tasks/{id}
Authorization: Bearer your-jwt-token
Content-Type: application/json

{
  "title": "Updated task title",
  "description": "Updated description",
  "status": "IN_PROGRESS"
}
```

#### Delete Task
```http
DELETE /api/tasks/{id}
Authorization: Bearer your-jwt-token
```

#### Get Tasks by Status
```http
GET /api/tasks/status/{status}
Authorization: Bearer your-jwt-token
```

#### Get Task Statistics
```http
GET /api/tasks/statistics
Authorization: Bearer your-jwt-token
```

## 🔧 Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_ROOT_PASSWORD` | MySQL root password | `root_password` |
| `DB_NAME` | Database name | `tasky_db` |
| `DB_USERNAME` | Database username | `tasky_user` |
| `DB_PASSWORD` | Database password | `tasky_password` |
| `JWT_SECRET` | JWT signing secret | `mySecretKey...` |
| `API_URL` | Backend API URL | `http://localhost:8080/api` |
| `FRONTEND_URL` | Frontend URL | `http://localhost:4200` |

### Application Properties

The backend configuration is managed through `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/tasky_db
    username: ${DB_USERNAME:tasky_user}
    password: ${DB_PASSWORD:tasky_password}
  
  security:
    jwt:
      secret: ${JWT_SECRET:mySecretKey...}
      expiration: 86400000 # 24 hours
```

## 🧪 Testing

### Backend Tests
```bash
cd backend
mvn test
```

### Frontend Tests
```bash
cd frontend
npm test
```

### Integration Tests
```bash
# Run with Docker Compose
docker-compose up --build
# Test endpoints using Postman or curl
```

## 🚀 Deployment

### Production Deployment

1. **Update environment variables** for production
2. **Configure SSL certificates** for HTTPS
3. **Set up reverse proxy** (nginx/Apache)
4. **Configure database** with proper security
5. **Set up monitoring** and logging

### Docker Production Build
```bash
# Build production images
docker-compose -f docker-compose.prod.yml up --build -d
```

## 📁 Project Structure

```
tasky/
├── backend/                 # Spring Boot backend
│   ├── src/main/java/com/tasky/
│   │   ├── controller/      # REST controllers
│   │   ├── service/         # Business logic
│   │   ├── repository/      # Data access layer
│   │   ├── entity/          # JPA entities
│   │   ├── dto/             # Data transfer objects
│   │   ├── security/        # Security configuration
│   │   └── TaskyManagerApplication.java
│   ├── src/main/resources/
│   │   └── application.yml  # Configuration
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                # Angular frontend
│   ├── src/app/
│   │   ├── components/      # Angular components
│   │   ├── services/        # Angular services
│   │   ├── models/          # TypeScript models
│   │   ├── guards/          # Route guards
│   │   ├── interceptors/    # HTTP interceptors
│   │   └── app.config.ts    # App configuration
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
├── docker-compose.yml       # Docker orchestration
├── env.example             # Environment variables template
└── README.md               # This file
```

## 🔒 Security Features

- **JWT Authentication**: Secure token-based authentication
- **Password Encryption**: BCrypt hashing for passwords
- **CORS Configuration**: Proper cross-origin resource sharing
- **Input Validation**: Server-side validation for all inputs
- **SQL Injection Prevention**: JPA/Hibernate protection
- **XSS Protection**: Angular sanitization and security headers

## 🐛 Troubleshooting

### Common Issues

1. **Database Connection Failed**
   - Check MySQL service is running
   - Verify database credentials
   - Ensure database exists

2. **JWT Token Issues**
   - Check JWT secret configuration
   - Verify token expiration settings
   - Clear browser storage if needed

3. **CORS Errors**
   - Verify CORS configuration in SecurityConfig
   - Check frontend API URL configuration

4. **Docker Build Failures**
   - Check Docker daemon is running
   - Verify Dockerfile syntax
   - Clear Docker cache: `docker system prune`

### Logs

```bash
# View Docker logs
docker-compose logs -f

# View specific service logs
docker-compose logs -f backend
docker-compose logs -f frontend
docker-compose logs -f db
```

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
- Check the troubleshooting section
- Review the API documentation

## 🔄 Version History

- **v1.0.0** - Initial release with basic task management
- **v1.1.0** - Added JWT authentication
- **v1.2.0** - Docker containerization
- **v1.3.0** - Angular Material UI improvements

---

**Happy Task Managing! 🎉**