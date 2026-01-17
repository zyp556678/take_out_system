# Reggie Take-Out System

## Project Overview

Reggie is a fully-featured practical project for a **take-out ordering system**, implemented using current mainstream technologies. The project consists of two major components: a **backend management system** (for merchant administrators) and a **mobile mini-program/H5** (for customers), aiming to provide an end-to-end solution covering dish management, user ordering, and order fulfillment.

## Technology Stack

### Backend Technologies
*   **Core Framework**: Spring Boot
*   **ORM Framework**: MyBatis-Plus (simplifies database operations, auto-fills fields)
*   **Database**: MySQL
*   **Cache**: Redis (used for SMS verification codes, meal set caching, etc.)
*   **Security**: Lombok, Filter (login interception)

### Frontend Technologies
*   **Backend Management (PC)**: Vue.js 2.x, Element-UI
*   **Customer Side (Mobile)**: Vue.js (Mobile), Vant UI (mobile component library)

## Core Functional Modules

### Backend Management (Admin)
*   **Employee Management**: Login, status control, and information maintenance for employee accounts.
*   **Category Management**: Management of dish categories (e.g., popular, staples, beverages) and meal set categories.
*   **Dish Management**: Includes image upload, information editing, flavor configuration, and enabling/disabling dish availability.
*   **Meal Set Management**: Bundling and selling combinations of dishes, supporting association with specific dishes.
*   **Order Management**: View, cancel, and deliver orders; statistics on order data.
*   **Common Module**: File upload and download (image handling).

### Customer Side (Client)
*   **User Login**: Login via mobile phone number and SMS verification code.
*   **Order Browsing**: Browse menus by category, add items to cart, and select dish flavors.
*   **Shopping Cart**: Real-time price calculation, quantity adjustment, and clearing the cart.
*   **Order Placement & Payment**: Select delivery address and submit order.
*   **Personal Center**: View order history and manage addresses.

## Project Structure

```text
src/main/java/com/zrrd/reggie
├── common                  # Common components
│   ├── R.java             # Unified response result wrapper
│   ├── ThreadLocalUtil.java # Thread-local variable utility (stores current login ID)
│   └── ValidateCodeUtils.java # Verification code generation utility
├── config                  # Configuration classes
│   ├── MyMetaObjectHandler.java # MyBatis-Plus auto-fill handler
│   ├── MybatisPlusConfig.java   # MyBatis-Plus configuration (pagination plugin, etc.)
│   └── WebMvcConfig.java   # Web MVC configuration (static resource mapping)
├── bean                    # Entity classes and Data Transfer Objects (DTOs)
│   ├── Category.java       # Category
│   ├── Dish.java           # Dish
│   ├── DishDto.java        # Dish DTO (includes flavors)
│   ├── Orders.java         # Order
│   ├── Setmeal.java        # Meal set
│   └── User.java           # User
├── controller              # Controllers (API endpoints)
│   ├── EmployeeController.java
│   ├── DishController.java
│   ├── OrderController.java
│   ├── SetmealController.java
│   └── UserController.java
├── filter                  # Filters
│   └── LoginCheckFilter.java # Login interceptor
├── mapper                  # Mapper interfaces
└── service                 # Business logic layer
    └── impl                # Business implementation classes
```

## Quick Start

### Environment Requirements
*   JDK 1.8+
*   MySQL 5.7+ (recommended: 8.0)
*   Redis 3.0+
*   Maven 3.6+

### Database Configuration
1.  Create a database named `reggie`.
2.  Execute the SQL script (typically located in the project directory or related documentation) to initialize table structures and initial data.

### Backend Execution
1.  Modify the database connection information (`url`, `username`, `password`) and Redis connection details in `src/main/resources/application.yml`.
2.  Ensure the Redis service is running.
3.  Run the `main` method in `ReggieApplication.java` to start the Spring Boot service.
    *   Default port: 8080

### Frontend Deployment
*   **Backend Management**: Build using Vue CLI and deploy to Nginx or another web server.
*   **Customer Side**: Mobile H5 page; after building, deploy to a web server or access directly via static files.

## API Overview (Partial)

*   `POST /employee/login`: Employee login
*   `GET /dish/page`: Paginated query for dishes
*   `POST /order/submit`: Submit order
*   `GET /user/sendMsg`: Send SMS verification code
*   `GET /setmeal/list`: Query meal sets by category ID

## License

This project is intended solely for learning and communication purposes.