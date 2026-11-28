FROM eclipse-temurin:26-jdk AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN ./mvnw -q -B dependency:go-offline
COPY src src
RUN ./mvnw -q -B -DskipTests package \
    && cp target/iti-bm-be-capstone-project-*.jar app.jar

FROM eclipse-temurin:26-jre
RUN useradd --create-home --uid 10001 copilot \
    && mkdir -p /models /data/uploads \
    && chown -R copilot:copilot /models /data
WORKDIR /app
COPY --from=build /app/app.jar app.jar
COPY corpus /corpus
USER copilot
ENV MODEL_CACHE_DIR=/models \
    UPLOADS_DIR=/data/uploads \
    CORPUS_DIR=/corpus
EXPOSE 8081
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "--enable-native-access=ALL-UNNAMED", "-jar", "/app/app.jar"]
