#FROM public.ecr.aws/amazoncorretto/amazoncorretto:24
#WORKDIR /app
#COPY build/libs/graphqlserver-0.0.1-SNAPSHOT.jar app.jar
#ENTRYPOINT ["java", "-jar", "app.jar"]

# ---- Stage 1: Build with Gradle ----
FROM gradle:8.9-jdk21 AS builder
WORKDIR /app

# Copy everything into the container
COPY . .

# Build the application (skip tests for speed, optional)
RUN gradle clean build -x test

# ---- Stage 2: Run the Spring Boot app ----
FROM public.ecr.aws/amazoncorretto/amazoncorretto:21
WORKDIR /app

# Copy only the JAR from the builder stage
COPY --from=builder /app/build/libs/graphqlserver-0.0.1-SNAPSHOT.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]



