FROM docker.io/library/eclipse-temurin:17-jdk AS build
WORKDIR /workspace
COPY . .
RUN chmod +x gradlew && ./gradlew bootJar --no-daemon -x test
RUN cp "$(find build/libs -maxdepth 1 -name '*.jar' ! -name '*-plain.jar' | head -n 1)" /tmp/app.jar

FROM docker.io/library/eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /tmp/app.jar app.jar
EXPOSE 18087
ENTRYPOINT ["java", "-Duser.timezone=UTC", "-jar", "/app/app.jar"]
