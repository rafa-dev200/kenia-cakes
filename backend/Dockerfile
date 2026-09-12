# Etapa 1: compila o projeto com Maven e gera o .jar executável
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Etapa 2: imagem final, só com o Java (sem o Maven), bem mais leve
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# O Render injeta a variável PORT e espera a aplicação escutar nela
# (server.port=${PORT:8080} no application.properties cuida disso)
ENTRYPOINT ["java", "-jar", "app.jar"]
