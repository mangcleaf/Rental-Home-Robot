# Rental Home Robot Database Application

## Project Overview

This is a project for managing a robot rental system. It uses SQLite for database storage and JDBC for database connectivity.

## Requirements

- Java JDK 17 or newer
- Visual Studio Code
- Extension Pack for Java
- SQLite JDBC driver included in the `lib` directory


## Running the Application in Visual Studio Code

1. Download and extract the project ZIP.
2. Open the root `Rental-Home-Robot` folder in Visual Studio Code.
3. Open the Run and Debug panel.
4. Select `Run Rental Home Robot`.
5. Start the application.

Use the Run and Debug panel in the left sidebar instead of the main "Run" button. The launch configuration sets the working directory to `application`, which the database path depends on.

## Running from the Terminal

From the root directory, navigate to the application folder:

```bash
cd application
```

### macOS or Linux

Compile the application:

```bash
mkdir -p out
javac --release 17 -cp "lib/*" -d out $(find src/main/java -name "*.java")
```

Run the application:

```bash
java -cp "out:lib/*" App
```

### Windows PowerShell

Compile the application:

```powershell
New-Item -ItemType Directory -Force out
$sources = Get-ChildItem src/main/java -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac --release 17 -cp "lib/*" -d out $sources
```

Run the application:

```powershell
java -cp "out;lib/*" App
```

## Database Information

The application uses the SQLite database located at:

`database/Rental-Home-Robot-CH4.db`

The database is included with the project and does not need to be created manually.

When running from the terminal, the application must be executed from inside the `application` directory because the database connection uses a relative file path.

## Security and Input Validation

The application uses prepared statements to prevent SQL injection, validates user inputs, and enables SQLite foreign key constraints. Transactions are used when multiple related database operations must be completed together.

## Troubleshooting

- Verify that Java 17 or newer is installed.
- Verify that the required JDBC JAR is present in the `application/lib` directory.
- Confirm that the database file exists in the `database` directory.
- Ensure the application is being executed from the correct working directory.
- On newer Macs, sqlite-jdbc-3.32.3.2.jar may not be supported. If not, use a newer version (e.g. 3.54.1.0) in the `application/lib` directory
