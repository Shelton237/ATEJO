# Utiliser une image JDK pour construire l'application
FROM maven:3.9.6-eclipse-temurin-17 AS builder

# Définir le répertoire de travail
WORKDIR /app

# Copier le fichier pom.xml et télécharger les dépendances
COPY pom.xml ./
RUN mvn dependency:go-offline -B

# Copier le reste de l'application et construire
COPY src ./src
RUN mvn package -DskipTests

# Lister les fichiers pour vérifier le nom du JAR
RUN ls -l target

# Utiliser une image JRE pour exécuter l'application
FROM eclipse-temurin:17-jre

# Copier l'artefact du constructeur
COPY --from=builder /app/target/*.jar /config-service.jar

# Exposer le port 9999
EXPOSE 9999

# Commande pour exécuter l'application
ENTRYPOINT ["java", "-jar", "/config-service.jar"]
