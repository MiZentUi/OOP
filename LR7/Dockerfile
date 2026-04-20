FROM gradle:jdk21 AS builder
WORKDIR /app
VOLUME app
COPY . /app/
RUN gradle clean build -x test

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /app/build/libs/*.jar /app/*.jar
COPY .env /app
EXPOSE 8080
CMD ["java", "-jar", "/app/*.jar"]