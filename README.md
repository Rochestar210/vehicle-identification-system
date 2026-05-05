# 🚗 Vehicle Identification System

## 📋 Overview

A comprehensive JavaFX desktop application for managing vehicle records, police reports, service history, insurance policies, and user access control. This system is designed for the Faculty of Information & Communication Technology as part of the OOP2 course project.

The system allows different users (Police, Workshop, Insurance, Customers, and Admin) to perform role-specific operations while maintaining data integrity through SQL transactions.

---

## 🛠️ Technologies Used

| Technology | Version | Purpose |
|------------|---------|---------|
| **JavaFX** | 21 | Frontend UI framework |
| **PostgreSQL** | 15+ | Database backend |
| **JDBC** | - | Database connectivity |
| **Maven** | - | Build and dependency management |
| **Git & GitHub** | - | Version control |
| **HikariCP** | 5.1.0 | Connection pooling |

---

## ✨ Features

### Core Modules

| Module | Features |
|--------|----------|
| **Customer Management** | Add, edit, delete, and view customers with pagination |
| **Vehicle Management** | Register and track vehicles, link to owners |
| **Police Module** | File police reports, record violations, search vehicles |
| **Workshop Module** | Manage service history, track maintenance records |
| **Insurance Module** | Track insurance policies, monitor coverage |
| **Admin Module** | User management with role-based access control |

### Role-Based Access

| Role | Access Level |
|------|-------------|
| **ADMIN** | Full system access, user management, system settings |
| **POLICE** | Vehicle lookup, police reports, violations |
| **WORKSHOP** | Service history management |
| **INSURANCE** | Insurance policy management |
| **CUSTOMER** | View own vehicles, service history, ask questions |

### Technical Features

- ✅ **Transaction Integrity** - Money transfers use rollback on failure
- ✅ **Pagination** - Tables with page navigation
- ✅ **ScrollPane** - 20+ dummy items for demonstration
- ✅ **Progress Indicators** - Progress bars and spinners
- ✅ **Visual Effects** - DropShadow and FadeTransition
- ✅ **MVC Architecture** - Clean separation of concerns
- ✅ **Inheritance & Polymorphism** - Person abstract class with subclasses

---

## 🗄️ Database Setup

### Prerequisites

- PostgreSQL installed on your system
- pgAdmin or psql command line tool

### Step 1: Create Database

```sql
CREATE DATABASE vehicle_system;