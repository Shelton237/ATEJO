#!/bin/bash
set -e

DOMAIN="atejo.diginova.cm"
APP_DIR="/opt/atejo"
REPO_URL="https://github.com/Shelton237/ATEJO.git"
EMAIL="admin@diginova.cm"

echo "======================================"
echo "  ATEJO — Déploiement Production"
echo "  Domaine : https://$DOMAIN"
echo "======================================"

# ─── 1. Mise à jour système ────────────────────────────────────────────────
echo "[1/7] Mise à jour des paquets système..."
apt-get update -qq

# ─── 2. Installation Nginx + Certbot ──────────────────────────────────────
echo "[2/7] Installation Nginx + Certbot..."
apt-get install -y nginx certbot python3-certbot-nginx git -qq

# ─── 3. Clone ou pull du projet ───────────────────────────────────────────
echo "[3/7] Récupération du code source..."
if [ -d "$APP_DIR/.git" ]; then
  echo "    → Mise à jour du dépôt existant..."
  cd "$APP_DIR"
  git pull origin main
else
  echo "    → Clonage du dépôt..."
  git clone "$REPO_URL" "$APP_DIR"
  cd "$APP_DIR"
fi

# ─── 4. Configuration Nginx (HTTP d'abord pour Certbot) ───────────────────
echo "[4/7] Configuration Nginx (HTTP)..."
cat > /etc/nginx/sites-available/atejo << 'NGINX_CONF'
server {
    listen 80;
    server_name atejo.diginova.cm;

    # Pour la vérification Certbot
    location /.well-known/acme-challenge/ {
        root /var/www/certbot;
    }

    # Redirection temporaire — sera remplacée par HTTPS après certbot
    location / {
        proxy_pass http://127.0.0.1:3000;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # Proxy API Gateway → port 8888
    location /api/ {
        proxy_pass http://127.0.0.1:8888/war-victims-service/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_read_timeout 300s;
    }

    # Proxy Keycloak → port 8080
    location /auth/ {
        proxy_pass http://127.0.0.1:8080/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto https;
        proxy_buffer_size 128k;
        proxy_buffers 4 256k;
        proxy_busy_buffers_size 256k;
        proxy_read_timeout 300s;
    }
}
NGINX_CONF

ln -sf /etc/nginx/sites-available/atejo /etc/nginx/sites-enabled/atejo
rm -f /etc/nginx/sites-enabled/default
mkdir -p /var/www/certbot

nginx -t && systemctl reload nginx
echo "    ✓ Nginx configuré et rechargé"

# ─── 5. Certificat SSL Let's Encrypt ──────────────────────────────────────
echo "[5/7] Obtention du certificat SSL..."
certbot --nginx -d "$DOMAIN" --non-interactive --agree-tos -m "$EMAIL" --redirect
echo "    ✓ Certificat SSL obtenu"

# ─── 6. Build et démarrage des containers Docker ──────────────────────────
echo "[6/7] Build et démarrage des services Docker..."
cd "$APP_DIR"

# Arrêter les anciens containers si présents
docker compose -f docker-compose.prod.yml down --remove-orphans 2>/dev/null || true

# Build et démarrage
docker compose -f docker-compose.prod.yml up -d --build

echo "    ✓ Containers démarrés"

# ─── 7. Vérification ──────────────────────────────────────────────────────
echo "[7/7] Vérification des services..."
sleep 10
docker compose -f docker-compose.prod.yml ps

echo ""
echo "======================================"
echo "  ✅ Déploiement terminé !"
echo "  🌍 https://$DOMAIN"
echo "======================================"
