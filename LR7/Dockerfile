FROM gradle:jdk21 AS builder
WORKDIR /app
COPY . /app/
RUN --mount=type=cache,target=/home/gradle/.gradle \ 
    ./gradlew clean build -x test --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /app/build/libs/*.jar /app/*.jar
COPY .env /app
EXPOSE 8080
CMD ["java", "-jar", "/app/*.jar"]