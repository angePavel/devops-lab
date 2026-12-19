# ── Stage 1 : Build ─────────────────────────────────────────
# On utilise une image Maven avec JDK 17 pour compiler
FROM maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /build

# Copier le pom.xml en premier pour profiter du cache Docker
# Si le pom ne change pas, Maven ne re-télécharge pas les dépendances
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Copier les sources et builder
COPY src ./src
RUN mvn package -DskipTests -q

# ── Stage 2 : Runtime ────────────────────────────────────────
# Image JRE minimale (pas besoin du JDK complet en prod)
FROM eclipse-temurin:17-jre-alpine

# Bonne pratique : ne pas tourner en root
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

WORKDIR /app

# Copier uniquement le jar depuis le stage builder
COPY --from=builder /build/target/*.jar app.jar

# Variables d'environnement par défaut (surchargées en prod)
ENV SERVER_PORT=8080
ENV JAVA_OPTS="-Xmx512m -Xms256m"

EXPOSE 8080

# Health check Docker natif
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
