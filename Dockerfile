# syntax=docker/dockerfile:1

# ============================================================
#  Stage 1 — build du jar avec Maven + JDK 17
# ============================================================
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# Couche de cache dependances : ne re-telecharge que si pom.xml change
COPY pom.xml .
RUN mvn -B -q dependency:go-offline || true

COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ============================================================
#  Stage 2 — image d'execution, JRE seul (legere), utilisateur non-root
# ============================================================
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Utilisateur applicatif dedie (pas de root en execution)
RUN addgroup -S spring && adduser -S spring -G spring \
    && mkdir -p /app/data /app/uploads

# Images deja presentes dans le depot (actualites, etc.) : incluses dans
# l'image. En production, /app/uploads est monte en volume nomme ; Docker
# recopie automatiquement ce contenu initial dans un volume vide au premier
# demarrage (comportement standard des named volumes).
COPY uploads ./uploads
COPY --from=build /build/target/eva-compta-*.jar app.jar

RUN chown -R spring:spring /app
USER spring

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=40s --retries=3 \
    CMD wget -qO- http://127.0.0.1:8080/login > /dev/null 2>&1 || exit 1

# JAVA_OPTS est optionnel (ex: -Xmx256m), defini via .env / docker-compose
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
