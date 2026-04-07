# ChildMind Backend

## Overview

ChildMind is a backend system for a mental health platform that helps parents book therapy sessions for their children with qualified specialists.
The system is designed to support conditions such as autism, ADHD, and other psychological disorders.

It provides a structured and secure workflow for authentication, session booking, payment processing, and reviews.

---

## Features

* User registration and login using JWT authentication
* Role-based access control (Parent / Specialist)
* Session booking with availability validation
* Prevention of double booking
* Payment integration with Paymob
* Session lifecycle management (awaiting payment, confirmed, completed, cancelled)
* Review system for sessions and specialists

---

## System Flow

```
Register / Login
→ Browse specialists
→ Book session
→ Awaiting payment
→ Payment
→ Confirmed
→ Session completed
```

---

## Technologies

* Java
* Spring Boot
* Spring Security
* JWT
* MySQL
* Maven
* Paymob integration

---

## Database Design

The system uses a relational database design that includes users, specialists, sessions, payments, and reviews.

The schema supports:

* Role-based user management
* Session scheduling and lifecycle tracking
* Payment status management
* Optimized queries using indexing

---

## Security

* Passwords are encrypted using BCrypt
* JWT is used for authentication
* Endpoints are secured using Spring Security
* Users can only access their own data

---

## Running the Project

1. Clone the repository:

```
git clone https://github.com/your-username/childmind-backend.git
cd childmind-backend
```

2. Create an `application.properties` file and add your configuration:

```
spring.datasource.url=
spring.datasource.username=
spring.datasource.password=

jwt.secret=

paymob.apiKey=
paymob.integrationId=
paymob.hmacSecret=
```

3. Run the application:

```
mvn spring-boot:run
```

---

## API Examples

* POST /api/auth/register
* POST /api/auth/login
* POST /api/sessions/book/{parentId}
* POST /api/payments/paymob/checkout/{sessionId}
* GET /api/sessions/parent/{parentId}

---

## Future Improvements

* Email verification
* Notifications system
* Analytics dashboard

---

## Author

Manar Kamal
