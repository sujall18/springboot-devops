# ---------- Stage 1 : build ----------
FROM maven:3.9.6-eclipse-temurin-11 AS builder
WORKDIR /app

COPY pom.xml .
COPY src ./src
RUN mvn dependency:go-offline
RUN mvn clean package -DskipTests

# ---------- Stage 2 : runtime ----------
FROM eclipse-temurin:11-jre-alpine
# tiny Alpine JRE, perfect for prod

WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar

# (Better: mount your .env at runtime; don't bake secrets in the layer)
#ENV SPRING_PROFILES_ACTIVE=prod

# Spring Boot health endpoint (needs spring-boot-starter-actuator dependency)
HEALTHCHECK --interval=30s --timeout=5s --start-period=15s --retries=3 \
  CMD wget --spider -q http://localhost:8080/actuator/health || exit 1

EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
