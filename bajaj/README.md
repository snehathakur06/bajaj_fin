# BFHL REST API Challenge

A Spring Boot 3 REST API that accepts an array of strings and classifies each token into odd numbers, even numbers, alphabets, and special characters — then computes a sum and a transformed `concat_string`.

---

## Tech Stack

| Tool | Version |
|------|---------|
| Java | 17+ |
| Spring Boot | 3.2.5 |
| Maven | 3.6+ |
| Lombok | (via Spring Boot BOM) |
| JUnit 5 | (via spring-boot-starter-test) |

---

## Project Structure

```
src/
├── main/
│   ├── java/com/bfhl/
│   │   ├── BfhlApiApplication.java          ← Entry point
│   │   ├── controller/
│   │   │   └── BfhlController.java          ← POST /bfhl
│   │   ├── service/
│   │   │   ├── BfhlService.java             ← Interface
│   │   │   └── BfhlServiceImpl.java         ← Business logic
│   │   ├── dto/
│   │   │   ├── BfhlRequestDTO.java
│   │   │   └── BfhlResponseDTO.java
│   │   └── exception/
│   │       └── GlobalExceptionHandler.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/bfhl/service/
        └── BfhlServiceTest.java             ← 7 JUnit 5 tests
```

---

## Configuration

Before running, update `src/main/resources/application.properties` with your own details:

```properties
app.user.firstname=tamanna
app.user.lastname=singla
app.user.dob=24062026          # ddmmyyyy format
app.user.email=tamanna.singla@example.com
app.user.roll_number=21BEC1234
```

---

## Build & Run

```bash
# Build
mvn clean package -DskipTests

# Run
java -jar target/bfhl-api-1.0.0.jar

# Build + test
mvn clean test
```

Server starts on **port 8080** by default.

---

## API Reference

### POST /bfhl

**Request**
```json
{
  "data": ["a", "1", "334", "4", "R", "$"]
}
```

**Response (200 OK)**
```json
{
  "is_success": true,
  "user_id": "tamanna_singla_24062026",
  "email": "tamanna.singla@example.com",
  "roll_number": "21BEC1234",
  "odd_numbers": ["1"],
  "even_numbers": ["334", "4"],
  "alphabets": ["A", "R"],
  "special_characters": ["$"],
  "sum": "339",
  "concat_string": "Ra"
}
```

### concat_string derivation

1. Collect all alphabet tokens (uppercased) → `["A", "R"]`
2. Join → `"AR"`
3. Reverse → `"RA"`
4. Alternating caps (index 0 = upper, 1 = lower, …) → `"Ra"`

---

## curl Examples

```bash
# Mixed input
curl -X POST http://localhost:8080/bfhl \
  -H "Content-Type: application/json" \
  -d '{"data": ["a","1","334","4","R","$"]}'

# Only alphabets
curl -X POST http://localhost:8080/bfhl \
  -H "Content-Type: application/json" \
  -d '{"data": ["A","ABCD","DOE"]}'

# Empty array
curl -X POST http://localhost:8080/bfhl \
  -H "Content-Type: application/json" \
  -d '{"data": []}'
```

---

## Deployment

### Render (recommended)

1. Push this repository to GitHub.
2. Go to [render.com](https://render.com) → **New → Web Service**.
3. Connect your GitHub repo.
4. Configure:
   - **Runtime**: Docker *or* set the build/start commands below.
   - **Build command**: `mvn clean package -DskipTests`
   - **Start command**: `java -jar target/bfhl-api-1.0.0.jar`
   - **Environment variable**: `PORT=8080` (Render injects `PORT`; see note below).
5. Click **Deploy**.

> **Port note**: Render sets a `PORT` env variable. Add this to `application.properties` or override via env var:
> ```
> server.port=${PORT:8080}
> ```

### Railway

1. Push to GitHub.
2. New project → **Deploy from GitHub repo**.
3. Railway auto-detects Maven and runs `mvn package`.
4. Set the start command: `java -jar target/bfhl-api-1.0.0.jar`
5. Railway auto-assigns a public URL.

---

## Running Tests

```bash
mvn test
```

Tests cover:
- Mixed input (alphabets + odd + even + special)
- Only alphabets → verifies concat_string logic
- Only numbers → verifies sum and odd/even split
- Only special characters
- Empty array
- Multi-digit numbers
- User identity fields populated
