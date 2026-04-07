ATEJO – Démarrer l’environnement de développement

Prérequis
- Docker Desktop (actif)
- Node.js 18+ (npm ou yarn)
- Ports libres: 5431, 5433, 5050, 8080, 8761, 9999, 8888, 8084

Backend + DB + Keycloak
- Depuis la racine du projet:
  - docker compose -f docker-compose-dev.yml up -d --build
  - docker compose -f docker-compose-dev.yml ps
  - docker compose -f docker-compose-dev.yml logs -f (suivi des logs)

Points de contrôle
- Eureka: http://localhost:8761
- Config Service: http://localhost:9999/actuator/health
- Gateway: http://localhost:8888/actuator/health
- Keycloak (admin/admin): http://localhost:8080
- PGAdmin (admin@sedcacvg.com/admin): http://localhost:5050
- War Victims API: http://localhost:8084

UI (Nuxt 3)
- Variables d’environnement (PowerShell):
  - $env:API_BACKEND_URL_DEFAULT="http://localhost:8084"
  - $env:API_KEYCLOAK_URL="http://localhost:8080"
  - $env:REALM="cacvg"
  - $env:CLIENT_ID="atejo"
  - $env:CLIENT_SECRET="<client_secret_keycloak>"
- Installation et démarrage:
  - cd ui-service
  - npm install
  - npm run dev

Keycloak (si nécessaire)
- Se connecter: http://localhost:8080 (admin/admin)
- Créer le realm "cacvg"
- Créer le client "atejo" avec Client Credentials, récupérer le client_secret (mettez-le dans CLIENT_SECRET)

Commandes utiles
- Arrêter: docker compose -f docker-compose-dev.yml down
- Rebuild un service: docker compose -f docker-compose-dev.yml up -d --build war-victims-service
- Logs d’un service: docker compose -f docker-compose-dev.yml logs -f war-victims-service

