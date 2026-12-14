# ---------- Build ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY services/ms-transferencias/pom.xml ./pom.xml
COPY services/ms-transferencias/src ./src
RUN mvn -B -DskipTests package
RUN JAR=$(ls target/*.jar | head -n 1) && cp "$JAR" /app/app.jar

# ---------- Runtime ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
ENV JAVA_TOOL_OPTIONS="-Xmx512m"
COPY --from=build /app/app.jar ./app.jar
EXPOSE 8090
ENTRYPOINT ["java", "-jar", "app.jar"]
