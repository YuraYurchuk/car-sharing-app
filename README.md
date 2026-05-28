# 🚗 Car Sharing Service

A simple yet powerful **Spring Boot REST API** for managing car sharing and rentals.

This project was inspired by the need to build a clean, well-structured backend application that demonstrates real-world
practices such as database migrations, integration testing, third-party API integrations (Stripe, Telegram Bot), and secure role-based access control. It solves the problem of managing a car fleet, tracking active rentals, and processing payments in a scalable and maintainable way.

---

## 👤 About the Author

👨‍💻 GitHub: [YuraYurchuk](https://github.com/YuraYurchuk)

---

## 🧰 Technologies & Tools

The project is built using modern Java backend technologies:

- **Java 21**
- **Spring Boot 3.4+**
- **Spring MVC**
- **Spring Data JPA**
- **Spring Security (JWT)**
- **Liquibase**
- **MySQL**
- **JUnit 5 & Mockito (Bean Override API)**
- **Stripe API** (Payment Processing)
- **Telegram Bot API** (Notifications)
- **Lombok & MapStruct**
- **Maven**
- **Swagger (OpenAPI)**

---

## 📍 Endpoints

The application follows a RESTful architecture and exposes the following main controllers and endpoints.

### 🔐 AuthenticationController

Responsible for user authentication and authorization using JWT.

- **POST** `/auth/registration` — Register a new user (default role: CUSTOMER)
- **POST** `/auth/login` — Authenticate user and receive JWT token

---

### 👤 UserController

Manages user profiles and administrative role updates.

- **GET** `/users/me` — Get current authenticated user profile info (CUSTOMER only)
- **PUT** `/users/me` — Update current user profile data (CUSTOMER only)
- **PUT** `/users/{userId}/role` — Update any user's role (MANAGER only)

---

### 🏎 CarsController

Manages the car fleet, including viewing, adding, and updating vehicles.

- **POST** `/cars` — Add a new car to the inventory (MANAGER only)
- **GET** `/cars` — Get a paginated list of all available cars (Public access)
- **GET** `/cars/{id}` — Get detailed information about a specific car (CUSTOMER or MANAGER)
- **PUT** `/cars/{id}` — Update car details by ID (MANAGER only)
- **DELETE** `/cars/{id}` — Remove a car from the system by its ID (MANAGER only)

---

### 📂 RentalsController

Manages car rental sessions and inventory tracking.

- **POST** `/rentals` — Create a new rental and decrease car inventory by 1 (CUSTOMER only)
- **GET** `/rentals` — Retrieve a paginated list of rentals (CUSTOMER sees only their own; MANAGER can filter by `user_id` and `is_active`)
- **GET** `/rentals/{rentalId}` — Retrieve detailed information about a specific rental (MANAGER only)
- **POST** `/rentals/{rentalId}/return` — Close rental session, set return date, and increase car inventory by 1 (MANAGER only)

---

### 💳 PaymentsController

Handles payment processing and Stripe integration.

- **POST** `/payments` — Create a Stripe checkout session for a rental (CUSTOMER only)
- **GET** `/payments` — Retrieve a paginated list of payments (CUSTOMER sees only their own; MANAGER can filter by `user_id`)
- **GET** `/payments/success` — Process a successful Stripe webhook callback
- **GET** `/payments/cancel` — Return a payment cancellation message

---

## 🗂 Project Structure

![Database Schema](src/main/resources/images/database-schema.png)

---

## 📌 API Documentation

Swagger UI is available after running the application:

http://localhost:8080/swagger-ui.html

![Swagger picture](src/main/resources/images/swagger-picture.png)

It provides a full overview of all available endpoints and request/response models.

---

## 📥 How to Clone and Run the Project

Follow these steps to clone the project from GitHub and run it on your local machine.

---

### 1️⃣ Clone the Repository

Open your terminal or command prompt and run:

```bash
git clone https://github.com/YuraYurchuk/car-sharing-app.git
cd car-sharing-app
```

## 🛠 Prerequisites

Make sure you have the following tools installed on your system:
* **Java JDK 21** or higher
* **Maven**
* **MySQL**

You can verify the installation by running:
```bash
java --version
mvn --version
mysql --version
```

## ⚙️ Configure the Database & Environment

Update database credentials and third-party keys in the file: env.template

## ⚠️ Important Note for Maven Build (mvn clean package)

When running mvn clean package, Maven executes automated tests in a separate, isolated process. If you add any new environment variable to the .env file, you must also register it inside the maven-surefire-plugin configuration in your pom.xml (inside <build> -> <plugins>).

If you forget to do this, the build will fail during the test phase because Spring won't be able to resolve the new placeholder.

Your pom.xml configuration should look like this:

```
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-surefire-plugin</artifactId>
    <version>3.2.5</version>
    <configuration>
       <environmentVariables>
          <STRIPE_SECRET_KEY>${STRIPE_SECRET_KEY}</STRIPE_SECRET_KEY>
          <STRIPE_SUCCESS_URL>${STRIPE_SUCCESS_URL}</STRIPE_SUCCESS_URL>
          <STRIPE_CANCEL_URL>${STRIPE_CANCEL_URL}</STRIPE_CANCEL_URL>
          <JWT_SECRET>${JWT_SECRET}</JWT_SECRET>
          <DB_USERNAME>${DB_USERNAME}</DB_USERNAME>
          <DB_PASSWORD>${DB_PASSWORD}</DB_PASSWORD>
          <DB_DATABASE>${DB_DATABASE}</DB_DATABASE>
          <TELEGRAM_BOT_TOKEN>${TELEGRAM_BOT_TOKEN}</TELEGRAM_BOT_TOKEN>
          <TELEGRAM_BOT_NAME>${TELEGRAM_BOT_NAME}</TELEGRAM_BOT_NAME>
          <TELEGRAM_CHAT_ID>${TELEGRAM_CHAT_ID}</TELEGRAM_CHAT_ID>
       </environmentVariables>
    </configuration>
</plugin>
```

## 🚀 Build and Run the Application
To build and run the application locally, use the following commands:
```bash
mvn clean package
mvn spring-boot:run
```
## 📋 API Endpoint Summary Reference

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| **POST** | `/auth/registration` | Public | Register a new user |
| **POST** | `/auth/login` | Public | Authenticate user and receive JWT token |
| **GET** | `/users/me` | CUSTOMER | Get current user profile info |
| **PUT** | `/users/me` | CUSTOMER | Update current user profile |
| **PUT** | `/users/{userId}/role` | MANAGER | Update user role by user ID |
| **POST** | `/cars` | MANAGER | Create a new car in the inventory |
| **GET** | `/cars` | Public | Get a paginated list of all cars |
| **GET** | `/cars/{id}` | CUSTOMER, MANAGER | Get detailed car information by ID |
| **PUT** | `/cars/{id}` | MANAGER | Update car details by ID |
| **DELETE** | `/cars/{id}` | MANAGER | Soft delete a car by ID |
| **POST** | `/rentals` | CUSTOMER | Create a new car rental |
| **GET** | `/rentals` | CUSTOMER, MANAGER | Get a paginated list of rentals with filters |
| **GET** | `/rentals/{id}` | MANAGER | Get rental details by ID |
| **POST** | `/rentals/{id}/return` | MANAGER | Close rental session (process car return) |
| **POST** | `/payments` | CUSTOMER | Create a Stripe checkout session for rental |
| **GET** | `/payments` | CUSTOMER, MANAGER | Get a paginated list of payments |
| **GET** | `/payments/success` | Public | Webhook callback for successful payments |
| **GET** | `/payments/cancel` | Public | Webhook callback for canceled payments |

🔗 Repository Link: https://github.com/YuraYurchuk/car-sharing-app

Feel free to fork the project or use it as a foundation for your own backend applications 🚀