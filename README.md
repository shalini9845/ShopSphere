# ShopSphere – E-Commerce Management System

ShopSphere is a RESTful E-Commerce Management System built using Java, Spring Boot, Spring Security, JWT Authentication, and MySQL.

The application provides secure user authentication, product and category management, wishlist management, shopping cart operations, order processing, payment simulation, and admin management.

## 🚀 Features

### 1. User Authentication & Security
- User Registration and Login
- JWT-based Authentication
- BCrypt Password Encryption
- Role-Based Access Control (ADMIN / USER)
- Change Password
- Account Activation and Deactivation

### 2. Category Management
- Create, View, Update and Delete Categories
- Duplicate Category Validation
- Admin-only Category Management

### 3. Product Management
- Add, View, Update and Delete Products
- Search Products by Name
- Filter Products by Price and Category
- Pagination and Sorting
- Product Stock Management

### 4. Wishlist Management
- Add Single or Multiple Products
- Remove Products
- Prevent Duplicate Wishlist Items
- Wishlist Count
- Stock Status
- Price Drop Indicator

### 5. Shopping Cart
- Add Single or Multiple Products
- Update Product Quantity
- Remove Products
- Calculate Cart Total
- Move Wishlist Products to Cart
- Stock Validation

### 6. Order Management
- Place Orders with Multiple Products
- View Order History
- View Order Details
- Cancel Orders
- Automatic Stock Updates

### 7. Payment Simulation
- UPI
- Credit Card
- Debit Card
- Net Banking
- Cash on Delivery (COD)
- Payment History
- Payment Retry
- Refund Simulation
- Payment Audit Logs

**Note:** This project uses simulated payments and does not process real financial transactions.

### 8. Admin Management
- View All Users
- Manage User Roles
- Activate / Deactivate User Accounts
- View All Orders
- Update Order Status
- View All Payments
- Admin Dashboard Statistics

### 9. Validation & Exception Handling
- Input Validation
- Custom Exception Handling
- Meaningful HTTP Status Codes
- Global Exception Handler

### 10. Logging & Unit Testing
- Application Logging
- JUnit and Mockito
- Service Layer Unit Tests

### 11. API Documentation
- Swagger UI
- OpenAPI Documentation
- JWT Bearer Authentication Support

### 12. Docker Deployment
- Dockerfile
- Multi-Stage Docker Build
- Docker Image and Container Deployment

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Programming Language |
| Spring Boot | Backend Framework |
| Spring Security | Application Security |
| Spring Data JPA | Database Operations |
| Hibernate | ORM |
| MySQL | Database |
| JWT | Authentication |
| BCrypt | Password Encryption |
| Maven | Build Management |
| JUnit 5 | Unit Testing |
| Mockito | Mock Testing |
| Swagger / OpenAPI | API Documentation |
| Docker | Containerization |
| Git & GitHub | Version Control |

## 🏗️ Project Architecture

The project follows a layered architecture:

- **Controller Layer** – Handles REST API requests.
- **Service Layer** – Contains business logic.
- **Repository Layer** – Handles database operations.
- **Entity Layer** – Defines database entities.
- **DTO Layer** – Transfers request and response data.
- **Security Layer** – Handles JWT authentication and authorization.
- **Config Layer** – Application and security configuration.

## ⚙️ Installation and Setup

### Prerequisites

- Java 21
- MySQL
- Maven
- Git
- Docker Desktop (for Docker deployment)

### 1. Clone the Repository

```bash
git clone https://github.com/shalini9845/ShopSphere.git
cd ShopSphere
```

### 2. Create MySQL Database

```sql
CREATE DATABASE shopsphere_db;
```

### 3. Configure Environment Variables

Set the following environment variables before starting the application:

```text
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password
JWT_SECRET=your_base64_encoded_secret
```

**Important:** Never commit real passwords, JWT secrets, or authentication tokens to GitHub.

### 4. Run the Application

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Application URL:

http://localhost:8081

## 📖 Swagger API Documentation

After starting the application, open:

http://localhost:8081/swagger-ui/index.html

Swagger UI allows you to explore and test the REST APIs.

For protected endpoints, generate a JWT token using the login API and authorize requests through the Swagger Authorize button.

## 🐳 Docker Deployment

### Build Docker Image

```bash
docker build -t shopsphere:1.0 .
```

### Run Docker Container

Configure the environment variables and run:

```powershell
docker run --name shopsphere-container -p 8081:8081 -e DB_USERNAME -e DB_PASSWORD -e JWT_SECRET -e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/shopsphere_db shopsphere:1.0
```

**Note:** MySQL must be running and accessible from Docker Desktop.

## 🧪 Run Unit Tests

On Windows PowerShell:

```powershell
.\mvnw.cmd clean test
```

## 📌 Project Highlights

- Developed a RESTful E-Commerce backend using Spring Boot.
- Implemented JWT authentication and role-based authorization.
- Designed multi-product wishlist, cart, and order workflows.
- Implemented payment simulation with retry and refund functionality.
- Added pagination, sorting, filtering, and search.
- Implemented global exception handling and validation.
- Created unit tests using JUnit and Mockito.
- Containerized the application using Docker.
- Documented REST APIs using Swagger / OpenAPI.

## 👩‍💻 Author

**Shalini Shrivastav**

GitHub: https://github.com/shalini9845


