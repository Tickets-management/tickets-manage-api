# --- Construction ---
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
# dépendances d'abord : cette couche reste en cache tant que pom.xml ne change pas
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY src/ src/
RUN ./mvnw -B -q package -DskipTests

# --- Exécution ---
FROM eclipse-temurin:21-jre
WORKDIR /app
# l'application ne tourne pas en root
RUN useradd --system --uid 1001 spring
COPY --from=build /app/target/tickets-manage-api-*.jar app.jar
USER spring
EXPOSE 8080
# la JVM s'adapte à la mémoire du conteneur (ex. 512 Mo sur l'offre gratuite de Render)
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
