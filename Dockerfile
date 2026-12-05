FROM maven:3.9.11-eclipse-temurin-21

WORKDIR /app

COPY pom.xml .

RUN mvn -B dependency:go-offline

COPY src ./src

RUN mvn -B clean verify

CMD ["mvn", "-B", "clean", "verify"]
