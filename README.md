# SunGlaze - Full-Stack E-commerce Platform

SunGlaze is a comprehensive e-commerce web application built using Java Jakarta EE. It provides a robust shopping
experience for customers and a powerful dashboard for administrators to manage products, categories, and orders.

## 🚀 Features

### **For Customers**

- **Authentication**: Secure sign-up, login, and profile management with password hashing.
- **Product Catalog**: Browse products by category, view detailed product information.
- **Shopping Cart**: Real-time cart management (add, update, remove items).
- **Checkout**: Streamlined checkout process for placing orders.
- **Order History**: Track past orders and their statuses.
- **Responsive Design**: Fully responsive UI built with Tailwind CSS, optimized for both desktop and mobile devices.

### **For Administrators**

- **Dashboard Overview**: Visual representation of sales performance, total revenue, and visitor statistics.
- **Product Management**: Complete CRUD operations for products, including image uploads.
- **Category Management**: Organize products into meaningful categories.
- **User Management**: Monitor registered users and their activities.
- **Order Management**: Track and manage all customer orders.

## 🛠️ Technologies Used

### **Backend**

- **Java 21**: The core programming language.
- **Jakarta Servlet 6.0**: For handling web requests and responses.
- **Hibernate ORM**: For object-relational mapping and database interactions.
- **JPA (Jakarta Persistence API)**: Standardized data access.
- **MySQL**: Relational database for persistent storage.
- **HikariCP**: High-performance JDBC connection pooling.
- **jBCrypt**: Secure password hashing for user authentication.
- **Gson**: For JSON processing and AJAX responses.

### **Frontend**

- **JSP (Jakarta Server Pages)**: Dynamic page rendering.
- **JSTL**: Standard Tag Library for robust JSP templates.
- **Tailwind CSS 3.4**: Modern utility-first CSS framework for a sleek, responsive UI.
- **Vanilla JavaScript**: For interactive client-side functionality.

### **Build & Deployment**

- **Maven**: Project management and build automation.
- **npm/npx**: For compiling Tailwind CSS styles.
- **Apache Tomcat 10.1+**: Recommended servlet container (Jakarta EE 10 compatible).

## 🏗️ Architecture & Design Patterns

SunGlaze follows a clean, layered architecture designed for maintainability and scalability, without the overhead of
heavy frameworks like Spring.

### **1. Custom Dependency Injection (DI) Container**

The project implements a lightweight DI container in the `ApplicationContext` class. It manages the lifecycle and wiring
of:

- **Repositories**: Data access logic.
- **Services**: Business logic.
- **Persistence Components**: Transaction managers, `EntityManagerFactory`, and JSON processors (`Gson`).

This approach ensures that components are singletons, easily testable, and follow the **Inversion of Control (IoC)**
principle.

### **2. Loose Coupling of Service Layer**

The service layer is intentionally decoupled from JPA/Hibernate through two key mechanisms:

- **Repository Interfaces**: Services depend exclusively on repository interfaces (e.g., `ProductRepository`), allowing
  for alternative implementations (e.g., mock implementations for unit testing) without modifying business logic.
- **Transaction Abstraction**: Instead of directly interacting with JPA's `EntityManager` or `EntityTransaction`,
  services use a generic `TransactionManager` interface. This abstracts the persistence technology, allowing business
  logic to focus on orchestration rather than transaction management:
  ```java
  transactionManager.execute(() -> {
      // business logic inside a transaction boundary
  });
  ```

### **3. Thread-Local Context Management**

To keep repository methods clean and avoid "parameter pollution" (passing `EntityManager` everywhere), the project
utilizes a `ThreadLocalEntityManagerContext`. The `TransactionManager` binds the current `EntityManager` to the
executing thread, which the repositories then transparently access via the `EntityManagerContext`.

## 📋 Prerequisites

Before you begin, ensure you have the following installed:

- **Java JDK 21** or higher.
- **Maven 3.8+**.
- **MySQL 9.4** or higher.
- **Node.js & npm** (for Tailwind CSS).
- **Apache Tomcat 10.1+**.

## ⚙️ Installation & Setup

1. **Clone the Repository**
   ```bash
   git clone https://github.com/mohammedArabie/ecommerce-web-app.git
   cd ecommerce-project
   ```

2. **Database Configuration**
    - Create a MySQL database named `ecommerce`.
    - Update your database credentials in `src/main/resources/META-INF/persistence.xml`:
      ```xml
      <property name="jakarta.persistence.jdbc.url" value="jdbc:mysql://localhost:3306/ecommerce"/>
      <property name="jakarta.persistence.jdbc.user" value="your_username"/>
      <property name="jakarta.persistence.jdbc.password" value="your_password"/>
      ```

3. **Image Storage Setup**
   The application stores product images in the Tomcat `uploads` directory. Create the following folder structure:
    - `{TOMCAT_HOME}/uploads/products/`
      Ensure the Tomcat process has write permissions to this directory.

4. **Install Frontend Dependencies**
   ```bash
   npm init -y
   npm install -D tailwindcss@3.4.19
   ```

5. **Build the Project**
   This will compile the Java code, build the Tailwind CSS styles, and package the application into a `.war` file.
   ```bash
   mvn clean install
   ```

6. **Deployment**
    - Deploy the generated `SunGlaze.war` file from the `target/` directory to your Tomcat server's `webapps` folder.
    - Alternatively, you can use the Tomcat Maven plugin if you have it configured in your `settings.xml`.

## 📂 Project Structure

```text
src/main/java/com/store/ecommerce/
├── context/         # DI Container & Lifecycle management (Inversion of Control)
├── controller/      # Servlets handling web requests & AJAX calls
├── dto/             # Data Transfer Objects for cross-layer communication
├── entity/          # JPA entities representing the domain model
├── filter/          # Security (Admin/Auth), encoding, and JSP access filters
├── persistence/     # Persistence abstraction (TransactionManager, EntityManagerContext)
├── repository/      # Data access layer (Interfaces & JPA implementations)
└── service/         # Business logic layer (Decoupled from persistence details)

src/main/webapp/
├── assets/          # CSS, JS, and Static Images
├── views/           # JSP Templates (Admin & User areas)
└── WEB-INF/         # Configuration files
```

---
