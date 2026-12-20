# ---------- Étape 1 : compilation avec Maven et Java 21 ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# Copier d'abord le pom.xml pour profiter du cache des couches
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Copier les sources puis produire le JAR
# (les tests sont exécutés dans le pipeline CI, pas pendant la construction de l'image)
COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- Étape 2 : image d'exécution légère (JRE seulement) ----------
FROM eclipse-temurin:21-jre-jammy AS runtime
WORKDIR /app

# Utilisateur non privilégié
RUN useradd --system --uid 10001 appuser

# Copier uniquement le JAR produit par l'étape de compilation
COPY --from=build --chown=10001:10001 /build/target/*.jar /app/app.jar

USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
