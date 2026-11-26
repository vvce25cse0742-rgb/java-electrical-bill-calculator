# ---- Build Stage ----
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN apk add --no-cache maven && mvn package -DskipTests

# ---- Run Stage ----
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/electric-bill-calculator-1.0.0.jar app.jar
EXPOSE 8080
# SERVER_PORT is forwarded by render.yaml from Render's $PORT env variable
ENTRYPOINT ["sh", "-c", "exec java -jar app.jar --server.port=${SERVER_PORT:-8080}"]