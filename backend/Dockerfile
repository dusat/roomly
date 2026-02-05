FROM maven:3.9.11-eclipse-temurin-25 AS build
WORKDIR /workspace
COPY pom.xml ./
RUN mvn -B -ntp -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -B -ntp -DskipTests clean package

FROM eclipse-temurin:25-jre-jammy AS runtime
ENV APP_HOME=/opt/app \
    JAVA_OPTS="" \
    SPRING_PROFILES_ACTIVE=dev
WORKDIR ${APP_HOME}
RUN useradd -r -s /usr/sbin/nologin appuser
COPY --from=build /workspace/target/*-SNAPSHOT.jar app.jar
RUN apt-get update \
  && apt-get install -y --no-install-recommends curl \
  && rm -rf /var/lib/apt/lists/*
HEALTHCHECK --interval=30s --timeout=3s --retries=5 \
  CMD curl -fsS http://localhost:8080/api/actuator/health || exit 1
EXPOSE 8080
USER appuser
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar app.jar"]