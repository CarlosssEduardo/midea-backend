# Estagio de construcao
FROM maven:3.8.5-openjdk-17 AS build
COPY . .
RUN mvn clean package -DskipTests -e

# Estagio de execucao
FROM openjdk:17.0.1-jdk-slim
COPY --from=build /target/*.jar api.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","api.jar"]