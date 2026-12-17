# --- Stage 1: Uses a Maven + JDK 25 image to compile and package the app ---
FROM maven:3.9-eclipse-temurin-25 AS build

# Set /workspace as the working directory inside the build container
WORKDIR /workspace

# Copy only pom.xml first so Docker caches this layer unless dependencies change
COPY pom.xml .

# Download all required Maven plugins/dependencies upfront in batch (-B) mode
# without running tests
RUN mvn -B -DskipTests dependency:go-offline

# Now copy the application source code into /workspace/src
COPY src ./src

# Clean old builds and compile/package the Spring Boot executable JAR and skip tests
RUN mvn -B -DskipTests clean package


# --- Stage 2: Runtime image ---
# Starts fresh from a lightweight Java 25 JRE image (no Maven or source code),
# keeping the final image smaller and more secure.
FROM eclipse-temurin:25-jre

# Set /app as the working directory where the runtime JAR will live
WORKDIR /app

# Create a non-root user for safer container execution
RUN useradd -r -u 1001 springuser

# Switch to springuser for all following runtime commands and container execution
USER springuser

# Copy only the built JAR from the "build" stage and rename it to /app/app.jar
COPY --from=build /workspace/target/CNN-0.0.1-SNAPSHOT.jar app.jar

# Document the default port the container listens on
EXPOSE 8088

# Start the JAR using a shell wrapper
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
