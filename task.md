You are an expert full-stack developer.  
Build me a full-stack project called **Tasky Manager** with real data and the following requirements:  

- use real data no mockup simulation or placeholder.

## 🔹 General
- Organize code into two folders: `/backend` (Spring Boot) and `/frontend` (Angular).  
- Add a `docker-compose.yml` for backend + frontend + MySQL database.  
- Use JWT authentication for login/register.  

## 🔹 Backend (Spring Boot)
- Tech stack: Java 17, Spring Boot (Web, Security, Data JPA), Hibernate, MySQL.  
- Features:
  - User entity: id, username, email, password (BCrypt).  
  - Task entity: id, title, description, status, createdAt, updatedAt, assignedUser.  
  - Endpoints:
    - POST /auth/register  
    - POST /auth/login (returns JWT)  
    - GET /tasks (list tasks for user)  
    - POST /tasks (create task)  
    - PUT /tasks/{id} (update task)  
    - DELETE /tasks/{id} (delete task)  
- Implement `SecurityConfig` with JWT filter.  
- Use `application.yml` for DB config.  

- use real data no mockup simulation or placeholder.

## 🔹 Frontend (Angular)
- Tech stack: Angular 17+, TypeScript, RxJS, Angular Material for UI.  
- Features:
  - Login & Register pages (AuthService calls backend).  
  - Task Dashboard (list user tasks).  
  - Task Form (add/edit task).  
  - Use Angular Router for navigation.  
  - Add HttpInterceptor to attach JWT token to API requests.  

## 🔹 DevOps
- `docker-compose.yml` should run:
  - `backend` (Spring Boot, port 8080)  
  - `frontend` (Angular, port 4200)  
  - `db` (MySQL, port 3306, with user & password env vars)  
- Add `README.md` with setup instructions:
  - Run locally (`mvn spring-boot:run`, `ng serve`)  
  - Run with Docker (`docker-compose up --build`)  

## 🔹 Deliverables
- Provide full code with proper folder structure.  
- Use clean coding practices (DTOs, Services, Repositories).  
- Add comments in code for clarity.  
- use real data no mockup simulation or placeholder.