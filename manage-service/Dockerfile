# Utiliser une image de base avec OpenJDK 17
FROM maven:3.8.1-openjdk-17-slim AS build

# Installer wget
RUN apt-get update && apt-get install -y wget

# Définir le répertoire de travail
WORKDIR /app

# Copier le fichier pom.xml et télécharger les dépendances
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copier le code source
COPY src ./src/

# Packager l'application
RUN mvn clean package -DskipTests

# Utiliser une image de base OpenJDK 17 pour le runtime
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# Spécifier la commande à exécuter au démarrage du conteneur
CMD ["java", "-jar", "app.jar"]