-- Création du schéma pour Keycloak
CREATE SCHEMA IF NOT EXISTS keycloak_schema;

-- Exemple de table dans le schéma keycloak_schema
CREATE TABLE IF NOT EXISTS keycloak_schema.user_sessions (
                                                             id SERIAL PRIMARY KEY,
                                                             session_id VARCHAR(255) NOT NULL,
    user_id VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );
