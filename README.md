# Canteen Connect 🍔

**Canteen Connect** is a microservices-based application designed to streamline university canteen operations. It enables students to view menus, place orders, and make payments using a digital wallet system.

Built with **Spring Boot** and **Spring Cloud**, it demonstrates a distributed architecture with Service Discovery, API Gateway, and inter-service communication.

## 🚀 specialized Microservices

The system is composed of the following independently deployable services:

| Service | Port | Description |
| :--- | :--- | :--- |
| **Eureka Server** | `8761` | Service Registry (The "Phonebook" of the system). |
| **API Gateway** | `8080` | Entry point. Routes requests to appropriate services. |
| **Menu Service** | `8081` | Manages food items and inventory. |
| **Wallet Service** | `8082` | Manages student wallets and balance deductions. |
| **Order Service** | `8083` | Core logic and UI (Thymeleaf). Handles order processing. |
| **Notification Service** | `8084` | Simulates sending email alerts for orders. |

## 🛠️ Technologies Used

-   **Java 17+**
-   **Spring Boot 3.x**
-   **Spring Cloud** (Eureka, Gateway, OpenFeign/RestTemplate)
-   **PostgreSQL** (Database per service pattern)
-   **Thymeleaf** (Frontend templating)
-   **Maven** (Build tool)

## ⚙️ Setup & Installation

### 1. Prerequisites
-   Java Development Kit (JDK) 17 or higher.
-   Maven installed and configured.
-   PostgreSQL installed and running.

### 2. Database Setup
Create the following empty databases in PostgreSQL:
```sql
CREATE DATABASE canteen_menu_db;
CREATE DATABASE canteen_order_db;
CREATE DATABASE canteen_wallet_db;
CREATE DATABASE canteen_notification_db;
```

### 3. Configuration (IMPORTANT)
⚠️ **Before running the application, you must update the configuration files.**

You need to update them with your local setup details.

**For `menu`, `order`, `wallet`, and `notification` services:**
Open `src/main/resources/application.properties` and update:
```properties
spring.datasource.username=YOUR_DB_USERNAME  # e.g., postgres
spring.datasource.password=YOUR_DB_PASSWORD  # e.g., root or password
```

**For `api-gateway` (Optional):**
If you want to access the app from other devices (like a mobile phone), open `src/main/resources/application.yml` and update:
```yaml
# Add your machine's IP address
- "http://YOUR_LOCAL_IP:8080" 
```

### 4. Running the Application
Run the services in the following order:

1.  **Eureka Server** (`eureka-sever`) - *Wait for it to start completely.*
2.  **Config/Internal Services**:
    -   `menu-service`
    -   `wallet-service`
    -   `notification-service`
    -   `order-service`
3.  **API Gateway** (`api-gateway`)

You can run them using your IDE (Eclipse/IntelliJ) or via command line:
```bash
mvn spring-boot:run
```

## 📱 Usage

Once all services are running, access the application via the **API Gateway**:

👉 **http://localhost:8080**

-   **Login/Signup**: Create a student account.
-   **View Menu**: Browse available food items.
-   **Wallet**: Check balance and add money.
-   **Order**: Add items to cart and checkout.

## 📂 Project Structure

```
Canteen-Connect/
├── eureka-server/           # Service Registry
├── api-gateway/             # Central Entry Point
├── order-service/           # Main UI & Orchestrator
├── menu-service/            # Product Management
├── wallet-service/          # Payment System
└── notification-service/    # Email/Alert System
```

