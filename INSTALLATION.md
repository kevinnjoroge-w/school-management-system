# Quick Installation Guide

**SRMS - Student Records Management System**

---

## 5-Minute Quick Start

### Step 1: Download & Extract
```bash
git clone https://github.com/kevinnjoroge-w/school-management-system.git
cd school-management-system
```

### Step 2: Configure Database

Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/srms_db
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD_HERE
```

### Step 3: Build
```bash
mvn clean install
```

### Step 4: Run
```bash
mvn javafx:run
```

✅ **Done!** Application launches with auto-initialized database.

---

## Prerequisites

### Required Software
- **Java 17+** - [Download](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
- **Maven 3.8.1+** - [Download](https://maven.apache.org/download.cgi)
- **MySQL 8.0+** - [Download](https://dev.mysql.com/downloads/mysql/)

### Installation by OS

#### Windows
1. **Java 17:**
   - Download installer
   - Run and follow prompts
   - Verify: Open PowerShell, type `java -version`

2. **Maven:**
   - Download zip
   - Extract to `C:\Program Files\apache-maven-3.8.x`
   - Add to PATH: System Properties → Environment Variables
   - Verify: `mvn -version`

3. **MySQL:**
   - Download MySQL Community Server
   - Run installer, choose setup type
   - Configure MySQL Server: localhost:3306
   - Note your password
   - Verify: `mysql -u root -p` (enter password)

#### macOS (using Homebrew)
```bash
# Install Homebrew if needed
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"

# Install Java
brew install java17

# Install Maven
brew install maven

# Install MySQL
brew install mysql
brew services start mysql

# Secure MySQL
mysql_secure_installation
```

#### Linux (Ubuntu/Debian)
```bash
# Update package list
sudo apt-get update

# Install Java
sudo apt-get install openjdk-17-jdk

# Install Maven
sudo apt-get install maven

# Install MySQL
sudo apt-get install mysql-server
sudo mysql_secure_installation
```

---

## Detailed Configuration

### Database Setup

#### Option 1: Automatic (Recommended)
Application auto-creates database on first run. Just ensure:
1. MySQL is running
2. Root user credentials are correct in `application.properties`

#### Option 2: Manual Setup
```bash
# Connect to MySQL
mysql -u root -p

# Create database
CREATE DATABASE IF NOT EXISTS srms_db;

# Create user (optional)
CREATE USER 'srms_user'@'localhost' IDENTIFIED BY 'strong_password';
GRANT ALL PRIVILEGES ON srms_db.* TO 'srms_user'@'localhost';
FLUSH PRIVILEGES;

# Exit
EXIT;
```

Then update `application.properties`:
```properties
spring.datasource.username=srms_user
spring.datasource.password=strong_password
```

### Verify Database Connection
```bash
mysql -u root -p srms_db -e "SHOW TABLES;"
```

Should show empty initially. After running app, shows:
- students
- courses
- enrollments

---

## Build & Run

### Using Maven

**Build:**
```bash
mvn clean install
```

This:
- Downloads dependencies
- Compiles source code
- Runs tests
- Creates JAR file

**Run:**
```bash
mvn javafx:run
```

### Using IDE (IntelliJ IDEA)

1. **Open Project:**
   - File → Open → Select project folder

2. **Configure JDK:**
   - File → Project Structure → Project
   - SDK: Select JDK 17

3. **Run:**
   - Right-click `SrmsApplication.java`
   - Select "Run"

### Using IDE (VS Code)

1. **Install Extensions:**
   - Extension Pack for Java
   - Maven for Java
   - Spring Boot Extension Pack

2. **Open Terminal:**
   - Run: `mvn javafx:run`

### Create Standalone JAR

```bash
# Build executable JAR
mvn clean package

# Run JAR
java -jar target/school-management-system-1.0.0.jar
```

---

## Troubleshooting

### Issue: MySQL Connection Refused

**Error:** `Communications link failure`

**Fix:**
1. Start MySQL service:
   ```bash
   # Windows (PowerShell as Admin)
   net start MySQL80
   
   # macOS
   brew services start mysql
   
   # Linux
   sudo systemctl start mysql
   ```

2. Verify connection:
   ```bash
   mysql -u root -p
   # If prompted for password, enter it
   # Type "exit" to quit
   ```

### Issue: Wrong Database Password

**Error:** `Access denied for user 'root'@'localhost'`

**Fix:**
1. Verify password in `application.properties`
2. If forgotten, reset:
   ```bash
   mysql -u root
   ALTER USER 'root'@'localhost' IDENTIFIED BY 'newpassword';
   FLUSH PRIVILEGES;
   EXIT;
   ```

### Issue: Port 3306 Already in Use

**Error:** `Address already in use`

**Fix:**
1. Find what's using port:
   ```bash
   # Windows
   netstat -ano | findstr :3306
   
   # macOS/Linux
   lsof -i :3306
   ```

2. Either:
   - Kill the process
   - Change MySQL port in `application.properties`
   - Wait for process to finish

### Issue: JavaFX Modules Not Found

**Error:** `JavaFX modules not found`

**Fix:**
```bash
# Rebuild with maven
mvn clean install -U

# Run with maven
mvn javafx:run
```

### Issue: FXML File Not Found

**Error:** `File not found: /fxml/student-view.fxml`

**Fix:**
1. Rebuild project:
   ```bash
   mvn clean install
   ```

2. Ensure resources copied to target:
   ```bash
   ls -la target/classes/fxml/
   ```

3. If missing, copy manually:
   ```bash
   cp -r src/main/resources/fxml/* target/classes/fxml/
   ```

---

## Verify Installation

### Test Database

```bash
mysql -u root -p srms_db

# List tables (after first app run)
SHOW TABLES;

# Check student table
DESCRIBE students;

# Count records
SELECT COUNT(*) FROM students;

# Exit
EXIT;
```

### Test Application

1. Run: `mvn javafx:run`
2. Wait for UI to appear (~10 seconds)
3. Check status bar shows "Application ready"
4. Try adding a student:
   - Navigate to Students tab
   - Fill form (RegNo: STU001, Name: Test User)
   - Click "Add Student"
   - Verify green success message
   - Verify student appears in table

### Verify Database Persistence

```bash
mysql -u root -p srms_db
SELECT * FROM students;
```

Should show the student you just added.

---

## Project Files Structure

After extraction, you should see:
```
school-management-system/
├── src/
│   ├── main/
│   │   ├── java/com/srms/     # Source code
│   │   └── resources/         # FXML, properties
│   └── test/                  # Test files
├── target/                    # Build output (after mvn install)
├── pom.xml                    # Maven configuration
├── README.md                  # Overview
├── PROJECT_README.md          # Detailed guide
├── ARCHITECTURE.md            # Architecture docs
├── TESTING.md                 # Testing guide
└── .gitignore                 # Git ignore file
```

---

## Common Commands

```bash
# Clean build directory
mvn clean

# Install dependencies and compile
mvn install

# Run application
mvn javafx:run

# Run tests
mvn test

# Generate coverage report
mvn test jacoco:report

# Create standalone JAR
mvn package

# View dependency tree
mvn dependency:tree

# Update dependencies
mvn dependency:update-sources

# Force update (ignore cache)
mvn clean install -U
```

---

## Performance Tips

1. **First Run Slower:**
   - Dependencies downloading
   - Database initialization
   - Hibernate session setup
   - Normal, takes 10-30 seconds

2. **Optimize MySQL:**
   - Increase `max_connections` for multi-user
   - Add indexes (see ARCHITECTURE.md)
   - Configure `innodb_buffer_pool_size`

3. **UI Responsiveness:**
   - Large datasets: implement pagination
   - Slow queries: add database indexes
   - Freezing: move operations to background threads

---

## Next Steps

1. **Read Documentation:**
   - `README.md` - Quick overview
   - `PROJECT_README.md` - Comprehensive guide
   - `ARCHITECTURE.md` - Design details

2. **Explore Code:**
   - Start with `SrmsApplication.java`
   - Review `StudentController.java`
   - Check `StudentService.java` patterns

3. **Customize:**
   - Add new fields to models
   - Create additional reports
   - Implement new features

4. **Deploy:**
   - Build JAR: `mvn clean package`
   - Run on server: `java -jar app.jar`
   - Set up MySQL backup strategy

---

## Support Resources

- **MySQL Docs:** https://dev.mysql.com/doc/
- **Spring Boot:** https://spring.io/projects/spring-boot
- **JavaFX:** https://gluonhq.com/products/javafx/
- **Maven:** https://maven.apache.org/
- **Course Material:** Check Chuka University ACSC 332

---

## Version Requirements

| Component | Minimum | Tested |
|-----------|---------|--------|
| Java | 17 | 17.0.1 |
| Maven | 3.8.1 | 3.8.4 |
| MySQL | 8.0 | 8.0.32 |
| Spring Boot | 3.0 | 3.2.0 |
| JavaFX | 17 | 17.0.1 |

---

**Installation Status:** ✅ Ready  
**Last Updated:** December 2024

---

For detailed configuration, see `PROJECT_README.md`  
For troubleshooting, see `TESTING.md`  
For architecture details, see `ARCHITECTURE.md`
