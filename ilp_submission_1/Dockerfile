# Step 1: Build the application
FROM maven:3.8.5-openjdk-17 AS build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

FROM openjdk:23
EXPOSE 8080
WORKDIR /app
COPY target/ilp_submission_1-0.0.1-SNAPSHOT.jar /app/ilp_submission_1.jar
ENTRYPOINT ["java", "-jar", "ilp_submission_1.jar"]