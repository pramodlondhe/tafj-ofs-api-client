# 🧩 ofs-api-client

A lightweight, reusable Java library that exposes a simple method to send ofs request using REST API to an external transact system.  
This library is designed to be used as a **dependency (JAR)** in other projects and supports both **environment variable** and **property file–based configuration**.

---

## 🚀 Overview

The project provides a single accessible method:

```java
String response = ofsApiClient.send(String requestOfs);
```

**Behavior:**
1. Reads configuration values (URL, credentials, etc.) from **environment variables**.
2. Falls back to `config.properties` if environment variables are not set.
3. Constructs a JSON body:
   ```json
   {
     "requestOfs": "your input string"
   }
   ```
4. Sends it to the configured REST endpoint.
5. Returns the `ofsResponse` field from the JSON response if the request succeeds (`HTTP 200`).
6. Returns a descriptive error message for any non-200 response.

---

## 🧰 Technologies Used

- **Java 17+**
- **Maven 3.9+**
- **Google Guice** (Dependency Injection)
- **Jackson** (JSON serialization)
- **Jakarta Annotations**
- **Apache HttpClient** (HTTP calls)

---

## ⚙️ Configuration

The client requires a few configuration parameters to connect to the target REST API.

### 🧩 Option 1 — Environment Variables (✅ Recommended)

Set the following environment variables in your system or CI/CD pipeline:

| Variable | Description | Example |
|-----------|--------------|----------|
| `tafj_url` | Target REST endpoint | `https://api.example.com/TAFJRestServices/resources/ofs` |
| `tafj_username` | TAFJ username | `tafj_user` |
| `tafj_user_password` | TAFJ user password | `tafj_password` |
| `t24_company_id` | Target Company ID | `BE0010001` |

**Why environment variables?**  
They prevent credentials from being stored in version control, configuration files, or logs — improving **security and compliance**.

Example (Linux/macOS):
```bash
export tafj_url=https://api.example.com/TAFJRestServices/resources/ofs`
export tafj_username=tafj_user
export tafj_user_password=tafj_password
export t24_company_id=BE0010001
```

---

### 🧩 Option 2 — Property File (Fallback)

If environment variables are not defined, the client automatically loads configuration from:

```
src/main/resources/config.properties
```

Example `config.properties`:
```properties
tafj_url=https://api.example.com/TAFJRestServices/resources/ofs`
tafj_username=tafj_user
tafj_user_password=tafj_password
t24_company_id=BE0010001
```

> ⚠️ Avoid committing credentials in this file.  
> Use it **only for local development or testing**, never in production.

---

## 🧠 Usage Example

```java
import com.dnyan.t24.OFSApiClient;
import com.dnyan.t24.config.Injectable;
import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;

@Slf4j
public class ExampleUsage extends Injectable {

  @Inject
  private OFSApiClient ofsApiClient;

    @Test
    public void testCallExternalApi() {
        String response = ofsApiClient.send("Sample Request Payload");
        System.out.println("API Response: " + response);
    }
}
```

---

## 🧩 Project Structure

```
src/
 └── main/
      ├── java/
      │    └── com/dnyan/t24/
      │          ├── OFSApiClient.java
      │          ├── domain/
      │          │    └── RequestBody.java
      │          │    └── ResponseBody.java
      │          └── config/
      │               └── ConfigManager.java
      │               └── APIClientException.java
      │               └── Injectable.java      
      └── resources/
           └── config.properties
```

---

## 🧪 Running Tests

Run unit tests locally or through CI/CD:

```bash
mvn test
```

The GitLab CI pipeline automatically:
1. Builds the project
2. Runs lint checks (optional)
3. Executes all unit tests
4. Generates JUnit test reports

---

## 🔒 Security Best Practices

- **Never store credentials** in `config.properties` or commit them to source control.
- **Always use environment variables** in local, staging, and production environments.
- If running in **GitLab CI**, define secrets under  
  **Settings → CI/CD → Variables** with `masked` and `protected` flags.

---

## 🧱 Build & Packaging

To build and generate the JAR:

```bash
mvn clean package
```

The output JAR will be available under:

```
target/api-client-<version>.jar
```

You can include this JAR as a dependency in other projects or publish it to your GitLab Maven Repository.

---