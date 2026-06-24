# Step-by-Step Testing Guide — BFHL REST API

Follow these steps in order to verify every piece of functionality in the project.

---

## STEP 1 — Verify Java is installed

Open a terminal (CMD or PowerShell) and run:

```bash
java -version
```

Expected output:
```
java version "17" or higher
```

If not installed, download from: https://adoptium.net

---

## STEP 2 — Verify Maven is available

```bash
mvn -version
```

If `mvn` is not on your PATH, use the full path (NetBeans bundled Maven):

```bash
"C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd" -version
```

Expected output:
```
Apache Maven 3.x.x
```

---

## STEP 3 — Update your personal details

Open this file:
```
src/main/resources/application.properties
```

Change these 5 values to your own:

```properties
app.user.firstname=tamanna
app.user.lastname=singla
app.user.dob=24062026          # format: ddmmyyyy
app.user.email=tamanna.singla@example.com
app.user.roll_number=21BEC1234
```

Save the file before proceeding.

---

## STEP 4 — Compile the project (no tests)

Run from the project root folder (`C:\Users\LOQ\OneDrive\Desktop\bajaj`):

```bash
mvn clean compile -DskipTests
```

What to look for:
```
[INFO] BUILD SUCCESS
```

If you see `COMPILATION ERROR`, check that Java 17+ is set as your JAVA_HOME.

---

## STEP 5 — Run all automated JUnit tests

```bash
mvn test
```

Expected output:
```
Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The 7 tests cover:
- Mixed input (alphabets + odd + even + special characters)
- Only alphabets
- Only numbers
- Only special characters
- Empty array
- Multi-digit numbers
- User identity fields are populated

---

## STEP 6 — Build the runnable JAR

```bash
mvn clean package -DskipTests
```

After success, verify the JAR exists:

```bash
# PowerShell
Test-Path target\bfhl-api-1.0.0.jar

# CMD
dir target\bfhl-api-1.0.0.jar
```

---

## STEP 7 — Start the server

```bash
java -jar target\bfhl-api-1.0.0.jar
```

Wait until you see this line in the console:
```
Started BfhlApiApplication in X.XXX seconds
```

The server is now running at: http://localhost:8080

Leave this terminal open for all the steps below.

---

## STEP 8 — Test: Mixed input (happy path)

Open a **new** terminal and run:

```bash
curl -X POST http://localhost:8080/bfhl ^
  -H "Content-Type: application/json" ^
  -d "{\"data\": [\"a\", \"1\", \"334\", \"4\", \"R\", \"$\"]}"
```

Expected response:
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

What to verify:
- `is_success` is `true`
- `odd_numbers` contains only `"1"`
- `even_numbers` contains `"334"` and `"4"`
- `alphabets` are uppercased: `"A"` and `"R"`
- `special_characters` contains `"$"`
- `sum` is `"339"` (1 + 334 + 4)
- `concat_string` is `"Ra"` (join AR → reverse RA → alternating-caps Ra)

---

## STEP 9 — Test: Only alphabets + concat_string logic

```bash
curl -X POST http://localhost:8080/bfhl ^
  -H "Content-Type: application/json" ^
  -d "{\"data\": [\"A\", \"ABCD\", \"DOE\"]}"
```

Expected response:
```json
{
  "is_success": true,
  "odd_numbers": [],
  "even_numbers": [],
  "alphabets": ["A", "ABCD", "DOE"],
  "special_characters": [],
  "sum": "0",
  "concat_string": "EoDdCbAa"
}
```

How concat_string was built:
1. Join alphabets  → `"AABCDDOE"`
2. Reverse         → `"EODDCBAA"`
3. Alternating caps → `"EoDdCbAa"` (index 0=upper, 1=lower, 2=upper …)

---

## STEP 10 — Test: Only numbers

```bash
curl -X POST http://localhost:8080/bfhl ^
  -H "Content-Type: application/json" ^
  -d "{\"data\": [\"2\", \"3\", \"10\", \"7\"]}"
```

Expected response:
```json
{
  "is_success": true,
  "odd_numbers": ["3", "7"],
  "even_numbers": ["2", "10"],
  "alphabets": [],
  "special_characters": [],
  "sum": "22",
  "concat_string": ""
}
```

Verify: 2 + 3 + 10 + 7 = 22, numbers are returned as **strings**.

---

## STEP 11 — Test: Only special characters

```bash
curl -X POST http://localhost:8080/bfhl ^
  -H "Content-Type: application/json" ^
  -d "{\"data\": [\"$\", \"@\", \"#\", \"!\"]}"
```

Expected response:
```json
{
  "is_success": true,
  "odd_numbers": [],
  "even_numbers": [],
  "alphabets": [],
  "special_characters": ["$", "@", "#", "!"],
  "sum": "0",
  "concat_string": ""
}
```

---

## STEP 12 — Test: Empty array

```bash
curl -X POST http://localhost:8080/bfhl ^
  -H "Content-Type: application/json" ^
  -d "{\"data\": []}"
```

Expected response:
```json
{
  "is_success": true,
  "odd_numbers": [],
  "even_numbers": [],
  "alphabets": [],
  "special_characters": [],
  "sum": "0",
  "concat_string": ""
}
```

---

## STEP 13 — Test: Multi-digit numbers

```bash
curl -X POST http://localhost:8080/bfhl ^
  -H "Content-Type: application/json" ^
  -d "{\"data\": [\"100\", \"201\", \"500\"]}"
```

Expected response:
```json
{
  "is_success": true,
  "odd_numbers": ["201"],
  "even_numbers": ["100", "500"],
  "sum": "801",
  "concat_string": ""
}
```

Verify: 100 + 201 + 500 = 801, odd = 201, even = 100 and 500.

---

## STEP 14 — Test: Validation error (missing data field)

```bash
curl -X POST http://localhost:8080/bfhl ^
  -H "Content-Type: application/json" ^
  -d "{}"
```

Expected response (HTTP 400):
```json
{
  "is_success": false,
  "message": "Validation failed",
  "details": {
    "data": "data field must not be null"
  }
}
```

---

## STEP 15 — Test: Malformed JSON

```bash
curl -X POST http://localhost:8080/bfhl ^
  -H "Content-Type: application/json" ^
  -d "not-valid-json"
```

Expected response (HTTP 400):
```json
{
  "is_success": false,
  "message": "Request body is missing or malformed"
}
```

---

## STEP 16 — Test using Postman (optional but recommended)

1. Open Postman.
2. Create a new **POST** request.
3. URL: `http://localhost:8080/bfhl`
4. Go to **Body** → select **raw** → choose **JSON**.
5. Paste any of the request bodies from Steps 8–13.
6. Click **Send**.
7. Verify the response matches the expected output.

---

## STEP 17 — Verify HTTP status is always 200 for valid requests

In Postman, after any successful request (Steps 8–13), check the status code shown in the top-right of the response panel:

```
200 OK
```

For error cases (Steps 14–15), you should see `400 Bad Request`.

---

## STEP 18 — Verify user_id format

In any response, confirm the `user_id` field follows the pattern:

```
firstname_lastname_ddmmyyyy
```

Example: `tamanna_singla_24062026`

If it shows default values, go back to Step 3 and update `application.properties`.

---

## STEP 19 — Stop the server

In the terminal running the server, press:

```
Ctrl + C
```

---

## STEP 20 — (Optional) Deploy to Render

1. Push the project to a GitHub repository.
2. Go to https://render.com → New → Web Service.
3. Connect your GitHub repo.
4. Set:
   - **Build command**: `mvn clean package -DskipTests`
   - **Start command**: `java -jar target/bfhl-api-1.0.0.jar`
5. Add environment variables matching your `application.properties` values.
6. Deploy and test the live URL using the same curl commands, replacing `localhost:8080` with your Render URL.

---

## Quick Checklist

| Step | What is tested | Pass? |
|------|---------------|-------|
| 4 | Project compiles | ☐ |
| 5 | All 7 JUnit tests pass | ☐ |
| 8 | Mixed input response | ☐ |
| 9 | Only alphabets + concat_string | ☐ |
| 10 | Only numbers + sum | ☐ |
| 11 | Only special characters | ☐ |
| 12 | Empty array | ☐ |
| 13 | Multi-digit numbers | ☐ |
| 14 | Validation error (missing field) | ☐ |
| 15 | Malformed JSON error | ☐ |
| 17 | HTTP 200 for valid, 400 for invalid | ☐ |
| 18 | user_id format correct | ☐ |
