FROM eclipse-temurin:17-jre-alpine

COPY ${JAR_FILE} /deploy/app.jar

ENTRYPOINT exec java -jar $JAVA_OPT /deploy/app.jar
