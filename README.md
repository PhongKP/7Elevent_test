# 7-Eleven Java Technical Test

## Overview
This project is a simple retail management web application built for the Java Engineer technical test.

It includes 3 main modules:
1. **Product Management** for admin
2. **Order Creation** from available products
3. **Order Management** for admin

The application is built with a monolithic layered architecture using Spring Boot, Thymeleaf, JPA, and PostgreSQL.<br>
You can try it at: `localhost:8080/admin/products`. It is the main dashboard.
---

## Tech Stack
- Java 17
- Spring Boot
- Spring MVC
- Spring Data JPA
- Thymeleaf
- PostgreSQL
- Bootstrap 5
- Maven

---

## Main Features

### 1. Product Management
- View product list
- View product detail
- Create product
- Update product
- Soft delete product by changing status to `INACTIVE`

### 2. Order Creation
- Display only active products with available stock
- Create order from product list
- Add products into current order
- Input customer information
- Automatically calculate total amount
- Deduct stock after order is created successfully

### 3. Order Management
- View order list
- View order detail
- Update order status
- Prevent updating order status after order is `CONFIRMED` or `CANCELLED`
