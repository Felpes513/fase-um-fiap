FROM bellsoft/liberica-runtime-container:jdk-21-crac-slim-glibc AS build

WORKDIR /app

COPY . .

RUN chmod +x gradlew \
    && ./gradlew --no-daemon build \
    && find build/libs -maxdepth 1 -type f -name '*.jar' ! -name '*-plain.jar' -exec cp {} /app.jar \;

FROM eclipse-temurin:21-jre AS runtime

WORKDIR /app

COPY --from=build --chown=1122:1122 /app.jar app.jar

USER 1122

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
