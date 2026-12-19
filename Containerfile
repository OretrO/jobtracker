FROM docker.io/library/eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN chmod +x gradlew && ./gradlew --no-daemon dependencies > /dev/null
COPY src src
RUN ./gradlew bootJar -x test --no-daemon
RUN test "$(ls build/libs/*.jar | grep -v -- '-plain\.jar$' | wc -l)" -eq 1 \
    && cp "$(ls build/libs/*.jar | grep -v -- '-plain\.jar$')" app.jar

FROM docker.io/library/eclipse-temurin:21-jre
RUN groupadd --system app && useradd --system --gid app --home-dir /app app \
    && mkdir -p /app /data && chown app:app /data
COPY --from=build /workspace/app.jar /app/app.jar
ENV JOBTRACKER_DB_PATH=/data/jobtracker.db
USER app
WORKDIR /app
EXPOSE 8081
VOLUME /data
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
