# Sports Club Management System

A Java Swing desktop application for managing a sports club with role-based access for owners, coaches, and players.

## Overview

This application provides a simple management interface for a sports academy. Users can select a role, register or log in, and access dashboards and screens specific to their role.

## Key Features

- Role selection for Owner, Player, and Coach
- Owner portal for academy registration and login
- Player registration and login
- Coach registration and login
- Centralized login flow with role-based dashboard navigation
- PostgreSQL database integration via JDBC
- Modern Swing UI with custom theming and responsive components

## Project Structure

- `src/` - Java source files
- `lib/` - external libraries (if any)
- `uploads/` - directory for uploaded payments and player videos

## Prerequisites

- Java JDK 8 or newer
- PostgreSQL database
- IDE or build tool that supports Java projects (IntelliJ IDEA, Eclipse, NetBeans, or command line)

## Database Setup

The project connects to PostgreSQL with the following default settings in `src/DBConnection.java`:

- Host: `localhost`
- Port: `5432`
- Database: `sports_club`
- User: `postgres`
- Password: `11r148y1`

> Update the database credentials in `src/DBConnection.java` before running the app.

You will need at least these tables to support the current screens:

- `users`
- `academy`

The code assumes fields such as `role`, `name`, `email`, `password`, `phone`, `academy_code`, and others exist.

## Run Instructions

### Using an IDE

1. Open the project folder in your IDE.
2. Add the PostgreSQL JDBC driver to the project classpath.
3. Build and run `src/Main.java`.

### Using Command Line

1. Compile the source files:
   ```powershell
   cd C:\Users\Dishav Kumar\Desktop\SportsClubApp\src
   javac -cp ".;path\to\postgresql.jar" *.java
   ```
2. Run the application:
   ```powershell
   java -cp ".;path\to\postgresql.jar" Main
   ```

## Notes

- The entry point is `Main.java`, which launches the role selection screen.
- UI styling is handled by `UITheme.java`.
- Data access is centralized in `DBConnection.java`.
- The app stores uploaded files under `uploads/payments/` and `uploads/player_vedios/`.

## Recommended Improvements

- Add a build script (`build.gradle` or `pom.xml`)
- Externalize database configuration to a properties file
- Add stronger password hashing and authentication security
- Create SQL migration scripts for database schema creation

## License

This project does not include a license file. Add one if you plan to share or distribute the application.
