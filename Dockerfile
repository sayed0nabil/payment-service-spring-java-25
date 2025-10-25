# Multi-stage Dockerfile for a Spring Boot (Maven) project
# - Builder stage runs Maven (optionally runs tests)
# - Final stage runs the repackaged Spring Boot jar on port 3000

# --- Builder stage ---------------------------------------------------------
FROM eclipse-temurin:25-jdk AS builder
ARG MAVEN_VERSION=3.9.6
ARG USER_HOME_DIR="/root"
# We extracted Maven with --strip-components=1 into /opt, so set MAVEN_HOME to /opt
ENV MAVEN_HOME=/opt
ENV MAVEN_CONFIG="$USER_HOME_DIR/.m2"
ENV PATH="$MAVEN_HOME/bin:$PATH"

# Install curl and tar, then download and extract Apache Maven
RUN apt-get update && apt-get install -y --no-install-recommends ca-certificates curl tar gzip \
    && curl -fsSL https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz \
      | tar -xzf - -C /opt/ --strip-components=1 \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /workspace

# Allow optionally skipping tests at build time: set SKIP_TESTS=true to skip
ARG SKIP_TESTS=false

# Copy pom and wrapper first to cache dependencies
COPY pom.xml mvnw* ./
COPY .mvn .mvn

# Download dependencies (best-effort: continue even if go-offline warns)
RUN mvn -B -e -DskipTests=false dependency:go-offline || true

# Copy sources and run the build. Tests run by default; set build-arg SKIP_TESTS=true to skip tests.
COPY src ./src
RUN if [ "${SKIP_TESTS}" = "true" ] ; then \
      mvn -B -DskipTests=true clean package; \
    else \
      mvn -B -DskipTests=false clean package; \
    fi

# --- Runtime stage ---------------------------------------------------------
FROM eclipse-temurin:25-jre
WORKDIR /app

# Copy the Spring Boot jar produced by the builder stage
COPY --from=builder /workspace/target/*.jar ./app.jar

# Expose port 3000 so the service can be tested on that port
EXPOSE 3000

# Run the Spring Boot application and force it to listen on port 3000
ENTRYPOINT ["java", "-Dserver.port=3000", "-jar", "/app/app.jar"]
