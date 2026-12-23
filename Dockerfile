# Etapa 1: Build da aplicação com Maven e JDK 27
FROM maven:3-eclipse-temurin-27-alpine AS build
WORKDIR /app

# Copia o pom.xml e baixa as dependências primeiro (aproveita o cache do Docker)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copia o código-fonte e gera o arquivo .jar (pulando testes aqui pois já rodam no CI/local)
COPY src ./src
RUN mvn clean package -DskipTests

# Etapa 2: Imagem final leve apenas com o Java Runtime (JRE 27)
FROM eclipse-temurin:27-jre-alpine
WORKDIR /app

# Cria um usuário não-root por segurança
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copia o .jar compilado da etapa anterior
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
