# Payment Service — test & coverage

This repo includes unit tests and a JaCoCo configuration to generate a coverage report.

## Quick commands (Windows / cmd.exe)

- Run all tests and generate JaCoCo report (plugin configured in pom.xml):

```cmd
.\mvnw.cmd clean verify
```

- Run a single test class (example):

```cmd
.\mvnw.cmd -Dtest=PaymentControllerTest test
```

- Open the generated HTML coverage report after a successful `verify`:

```cmd
start target\site\jacoco\index.html
```

## Run locally (defaults to port 3000)

The application is configured to listen on port 3000 (`server.port=3000` in `src/main/resources/application.properties`).

Run with the Maven wrapper (cmd.exe):

```cmd
.\mvnw.cmd spring-boot:run
```

Or build and run the fat jar:

```cmd
.\mvnw.cmd package
java -jar target\payment-service-0.0.1-SNAPSHOT.jar
```

Override the port at runtime if needed:

- cmd.exe:

```cmd
set SERVER_PORT=3000 && .\mvnw.cmd spring-boot:run
```

- PowerShell:

```powershell
$env:SERVER_PORT = '3000'; .\mvnw.cmd spring-boot:run
```

Base URL: http://localhost:3000

Controller root: `/api/payments`

### Example requests (cmd.exe / curl)

Create an payment (POST):

```cmd
curl -X POST "http://localhost:3000/api/payments" -H "Content-Type: application/json" -d "{\"productName\":\"Widget\",\"quantity\":2,\"amount\":19.99,\"status\":\"CREATED\"}"
```

Get all payments (GET):

```cmd
curl "http://localhost:3000/api/payments"
```

Get payment by id (GET):

```cmd
curl "http://localhost:3000/api/payments/<id>"
```

Update an payment (PUT):

```cmd
curl -X PUT "http://localhost:3000/api/payments/<id>" -H "Content-Type: application/json" -d "{\"productName\":\"Widget Pro\",\"quantity\":3,\"amount\":29.95,\"status\":\"PROCESSING\"}"
```

Delete an payment (DELETE):

```cmd
curl -X DELETE "http://localhost:3000/api/payments/<id>"
```

## Notes

- JaCoCo plugin version: 0.8.13 (configured in `pom.xml`). The plugin is set to prepare the agent before tests and to generate the report in the `verify` phase.
- The plugin excludes some third-party internals from instrumentation (net/bytebuddy/**, org/mockito/**, org/objenesis/**) to avoid runtime instrumentation errors caused by very new classfile versions from those libraries.
- If you need JaCoCo to instrument third-party classes as well, run the build under a JDK version compatible with those class file versions (for example Java 17/21 depending on your environment) or try a newer JaCoCo release.
- OpenAPI / Swagger UI (if `springdoc-openapi` is enabled):
  - `http://localhost:3000/v3/api-docs`
  - `http://localhost:3000/swagger-ui.html` or `http://localhost:3000/swagger-ui/index.html`

## Troubleshooting

- If the site or plugin download fails with a locked file in your local Maven repository (e.g., `C:\Users\sayed\.m2\repository\...`), ensure no other process (IDE, another Maven run, antivirus) is holding that file, then re-run the command.
- To run Maven with an alternative JDK installed on your machine (example):

```cmd
set JAVA_HOME=C:\Program Files\Java\jdk-17.0.8
set PATH=%JAVA_HOME%\bin;%PATH%
.\mvnw.cmd clean verify
```

## Docker (build & run)

This project includes a multi-stage `Dockerfile` that runs the Maven build in a builder stage (by default the build runs tests) and produces a minimal runtime image that listens on port 3000.

Notes:
- By default the Docker build runs `mvn -DskipTests=false clean package` in the builder stage. If your tests fail the Docker build will fail.
- You can skip tests during the Docker build with the `SKIP_TESTS` build-arg (example below).

Build the image (tests run during build):

```cmd
docker build -t payment-service:latest .
```

Build but skip tests (faster; not recommended for CI):

```cmd
docker build --build-arg SKIP_TESTS=true -t payment-service:latest .
```

If you want clearer logs from the build process (useful for debugging dependency or test failures):

```cmd
docker build --progress=plain -t payment-service:latest .
```

Run the container and expose port 3000 (foreground):

```cmd
docker run --rm -p 3000:3000 --name payment-service payment-service:latest
```

Run detached (background):

```cmd
docker run -d --name payment-service -p 3000:3000 payment-service:latest
```

View logs:

```cmd
docker logs -f payment-service
```

Stop (if detached):

```cmd
docker stop payment-service
```

Quick health check (once running):

```cmd
curl http://localhost:3000/
```

Troubleshooting tips
- If the Docker build fails due to tests: run the tests locally with `.\\mvnw.cmd test` to inspect failures, or run the build with `--progress=plain` to see the full Docker build log.
- If the image fails to start because the JAR is missing, ensure the Maven build completed successfully inside the builder stage (the Docker build output will show the `spring-boot-maven-plugin` repackaging step).
- If builds are slow or failing due to memory, increase Docker Desktop memory (Preferences → Resources) to at least 2–4 GB.
- If Docker is not installed on your machine, install Docker Desktop (Windows) and ensure the Docker daemon is running before building.

If you want, I can also add a small `docker-compose.yml` to run this service together with other local dependencies (databases, caches), or a CI job that builds the image and publishes it to a registry.
