

FROM maven:3.9-eclipse-temurin-17 AS construction

WORKDIR /app

# On copie d'abord uniquement le pom.xml pour profiter du cache Docker :
# si seul le code change (pas les dependances), cette etape n'est pas refaite.
COPY pom.xml .
RUN mvn dependency:go-offline -B

# On copie le reste du code source et on construit le .jar executable
COPY src ./src
RUN mvn clean package -DskipTests -B

# ==========================================================
# Etape 2 : image finale, legere, sans Maven ni le code source
# ==========================================================
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app
# On recupere uniquement le .jar construit a l'etape precedente
COPY --from=construction /app/target/tournoi-fecafoot-api-1.0.0.jar app.jar

# Le port est fourni par la plateforme d'hebergement (Render) via la variable PORT,
# deja geree dans application.properties (server.port=${PORT:8080})
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]