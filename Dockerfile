# 1) Use JDK 17 as base image
FROM openjdk:17-jdk-slim

# 2) Author info
LABEL maintainer="Your Name <your.email@example.com>"

# 3) Set working directory inside container
WORKDIR /app

# 4) Build-time argument for JAR
ARG JAR_FILE=target/SpringBoot-Naukari-S3-APP-0.0.1-SNAPSHOT.jar

# Copy JAR into container and rename it
COPY ${JAR_FILE} naukariApp.jar

# Expose port 8080
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "naukariApp.jar"]
