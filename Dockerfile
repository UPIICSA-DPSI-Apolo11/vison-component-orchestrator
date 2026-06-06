# Stage 1: build with Maven + JDK
FROM maven:3.9.4-eclipse-temurin-17 AS builder
WORKDIR /app

# Copia pom primero para aprovechar cache de dependencias
COPY pom.xml .
RUN mvn -B -DskipTests dependency:go-offline

# Copia el código y empaqueta
COPY src ./src
RUN mvn -B -DskipTests package

# Stage 2: runtime con JRE
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Copiar el jar construido desde el builder
COPY --from=builder /app/target/*.jar /app/app.jar

EXPOSE 8085

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
