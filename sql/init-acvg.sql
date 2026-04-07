-- Création des schémas nécessaires
-- Schéma pour manage-service
CREATE SCHEMA IF NOT EXISTS acvg_schema;

-- Schéma pour war-victims-service
CREATE SCHEMA IF NOT EXISTS warvictims;

-- Assigner le propriétaire si nécessaire (l'utilisateur de la base est POSTGRES_USER)
-- ALTER SCHEMA warvictims OWNER TO admin_serv_acvg;
