FROM eclipse-temurin:17-jdk-alpine AS runtime
WORKDIR /app

ARG JAR_FILE=./target/*.jar
ARG ELASTIC_APM_AGENT=elastic-apm-agent.jar

COPY ${JAR_FILE} app.jar
COPY ${ELASTIC_APM_AGENT} .
COPY run.sh .

EXPOSE 8080
ENTRYPOINT ["sh", "run.sh"]


