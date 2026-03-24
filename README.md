# Library Management System

A minimalistic, modern Java Swing desktop application for managing a library, with MySQL persistence via Docker.

## Features
- **Dashboard**: Quick stats (Total Books, Members, Active Issues, Overdue).
- **Books**: Add, edit, remove, and search books.
- **Members**: Manage library members.
- **Issues**: Track book issuing and returns with due dates.
- **Profile**: View and manage the librarian's profile.

## Tech Stack
- **Java 17+**
- **Swing** (with FlatLaf Dark Look and Feel)
- **Maven** (Dependency management)
- **MySQL 8.0** (Database via Docker)

---

## Prerequisites
1. **Java JDK 17** or higher.
2. **Maven** installed.
3. **Docker Desktop** running.

## How to Run

### 1. Start the Database
Open your terminal in the project root and run:
```bash
docker compose up -d
```
> [!NOTE]
> The database runs on port **3307** by default to avoid conflicts with local MySQL instances. You can change this in `docker-compose.yml`.

### 2. Run the Application
In the same terminal, run:
```bash
mvn compile exec:java
```

---

## Project Structure
- `src/main/java/com/library/Main.java`: Entry point.
- `src/main/java/com/library/ui/`: All Swing UI components.
- `src/main/java/com/library/service/`: Business logic and validation.
- `src/main/java/com/library/dao/`: Data Access Objects (JDBC logic).
- `src/main/java/com/library/model/`: Data models (Book, Member, Issue).
- `src/main/resources/schema.sql`: Database initialization script.
