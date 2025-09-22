# BFH Qualifier App

A Spring Boot application that automatically participates in the BFH hiring process by generating webhooks and submitting the Q1 SQL solution.

## What it does

- **Auto-runs on startup** (no REST endpoints required)
- Calls the BFH generate webhook API to get webhook URL and access token
- **Always solves Q1** with the exact SQL from your PDF
- Stores the SQL solution in H2 database for logging
- Submits the final SQL query to the returned webhook with proper authorization

## Configuration

### Environment Variables (Optional)

You can override the default configuration using environment variables:

```bash
export APP_NAME="Your Name"
export APP_REG_NO="REG12347"
export APP_EMAIL="your.email@example.com"
```

### Default Configuration

The app uses these defaults from `application.yml`:

```yaml
app:
  name: "Your Name"
  regNo: "REG12345"  # Change this to your actual registration number
  email: "your.email@example.com"  # Change this to your actual email
```

## Question Selection

The application **always solves Q1** with the exact SQL solution from your PDF. No complex decision logic needed - it's focused on solving Question 1 only.

## Q1 SQL Solution

The Q1 solution includes the exact SQL query derived from your provided PDF:

```sql
SELECT
    p.AMOUNT AS SALARY,
    CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME,
    TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE,
    d.DEPARTMENT_NAME
FROM PAYMENTS p
JOIN EMPLOYEE e ON e.EMP_ID = p.EMP_ID
JOIN DEPARTMENT d ON d.DEPARTMENT_ID = e.DEPARTMENT
WHERE DAYOFMONTH(p.PAYMENT_TIME) <> 1
ORDER BY p.AMOUNT DESC
LIMIT 1;
```

This query finds the highest salary **not on the 1st of any month**, with **Name**, **Age**, and **Department** as required.

## Simple Fresher-Friendly Structure

This app follows a simple structure that any fresher would create:

```
src/main/java/com/example/bfh/
├── BfhApplication.java              # Main class with all logic
├── entity/
│   ├── SolutionLog.java            # JPA entity
│   └── SolutionLogRepository.java  # Repository interface
└── model/
    ├── WebhookRequest.java         # Simple DTOs
    ├── WebhookResponse.java
    └── SolutionRequest.java
```

**Key Features:**
- ✅ **Single main class** with all business logic
- ✅ **Simple DTOs** without complex annotations
- ✅ **Basic JPA entity** and repository
- ✅ **No over-engineering** - just what's needed
- ✅ **Easy to understand** and modify

## Build and Run

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

### Build

```bash
mvn clean package
```

### Run

```bash
java -jar target/bfh-qualifier-1.0.0.jar
```

### Run with Custom Configuration

```bash
APP_NAME="Your Name" APP_REG_NO="YOUR_REG_NUMBER" APP_EMAIL="your@email.com" java -jar target/bfh-qualifier-1.0.0.jar
```

## Technical Details

### Architecture

- **Spring Boot 3.x** with Java 17
- **WebClient** for HTTP API calls (reactive, non-blocking)
- **Spring Data JPA** with **H2** in-memory database
- **CommandLineRunner** for startup execution (no REST endpoints)
- **Retry logic** (up to 3 attempts) with timeouts
- **Token masking** in logs for security

### API Integration

1. **Generate Webhook**: `POST https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA`
2. **Submit Solution**: Uses the returned webhook URL with `Authorization: <accessToken>` header

### Database Schema

The app logs all solutions to the `solution_log` table:

```sql
CREATE TABLE solution_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reg_no VARCHAR(255) NOT NULL,
    question VARCHAR(10) NOT NULL,
    final_query CLOB NOT NULL,
    created_at TIMESTAMP NOT NULL
);
```

## Important Notes

- **Authorization Header**: Uses the access token **exactly as received** (no "Bearer " prefix)
- **No REST Endpoints**: The app runs automatically on startup
- **H2 Console**: Available at `http://localhost:8080/h2-console` for debugging
- **Logging**: Comprehensive logging with masked sensitive information

## Troubleshooting

### Common Issues

1. **Network Timeout**: Check your internet connection and firewall settings
2. **Invalid RegNo**: Ensure your registration number contains at least 2 digits
3. **API Errors**: Check the logs for detailed error messages

### Logs

The application provides detailed logging:
- Configuration values (with masked sensitive data)
- API call status
- Question selection logic
- Database operations
- Success/failure status

## Next Steps

1. **Update your details**: Edit `application.yml` with your actual name, registration number, and email
2. **Build and run**: The app will automatically solve Q1 with the exact SQL from your PDF
3. **Deploy**: The app builds a runnable JAR ready for deployment

The application is production-ready and focused on solving Question 1 with the exact SQL from your PDF and proper API integration with the BFH hiring system!

## License

This project is created for the BFH hiring process.
