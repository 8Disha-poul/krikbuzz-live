FROM node:22 AS web
WORKDIR /web
COPY frontend/ .
RUN npm install && npm run build

FROM maven:3.9-eclipse-temurin-21 AS api
WORKDIR /app
COPY backend/ .
COPY --from=web /web/dist src/main/resources/static
RUN mvn clean package -Dmaven.test.skip=true

FROM eclipse-temurin:21-jre
COPY --from=api /app/target/*.jar app.jar
CMD ["java", "-XX:MaxRAMPercentage=70", "-jar", "app.jar"]