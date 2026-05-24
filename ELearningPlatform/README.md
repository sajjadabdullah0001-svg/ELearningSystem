# SmartLearn Offline (Only Java)

Offline desktop e-learning platform built using only Java code (Swing GUI + JDBC + SQLite).

## Stack
- Java 17
- Java Swing (GUI in Java classes only)
- SQLite (local offline DB)
- JDBC
- Maven
- BCrypt
- JUnit 5

## Run in NetBeans
1. Open project folder.
2. Use JDK 17+.
3. Run `com.smartlearn.MainApp`.

## Demo Accounts
- admin@gmail.com / 123456
- teacher@gmail.com / 123456
- student@gmail.com / 123456

## Implemented Modules
### Admin
- Create users (Admin/Teacher/Student)
- View all users
- Create courses
- View all courses

### Teacher
- View own courses
- Add lessons
- Create quizzes
- Add quiz questions

### Student
- Browse courses
- Enroll in course
- View enrollment progress
- Submit quiz (auto score)
- Generate certificate code

### Common
- Login with hashed password verification
- Offline DB initialization + seed data
- One-click DB backup
- Role-based dashboard tabs

## OOP Concepts Demonstrated
- Inheritance (`User` -> `Admin`, `Teacher`, `Student`)
- Abstraction and interfaces
- Polymorphism (`dashboardTitle()` override)
- Encapsulation (private fields + methods)
- Exception handling
- Collections and generics
- Layered architecture (`model`, `service`, `dao`, `ui`, `util`, `exception`)
