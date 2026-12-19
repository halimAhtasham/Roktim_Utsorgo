#!/usr/bin/env bash
# Starts or updates the public site on a Linux server with Docker. Asks for settings the first time only.
set -euo pipefail
cd "$(dirname "$0")"

docker compose version > /dev/null || { echo "Install Docker first: https://docs.docker.com/engine/install/"; exit 1; }

if [ ! -f .env ]; then
  read -rp "Domain that points to this server (for example donors.example.com): " domain
  [[ "$domain" =~ ^[A-Za-z0-9.-]+$ ]] || { echo "Enter only the domain, without https://"; exit 1; }
  read -rp "Gmail address that sends the emails: " mail
  [[ "$mail" =~ ^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+$ ]] || { echo "That is not an email address"; exit 1; }
  read -rsp "Gmail app password (hidden while you type): " mail_password; echo
  mail_password="${mail_password// /}"
  [[ "$mail_password" =~ ^[A-Za-z0-9]+$ ]] || { echo "An app password has only letters and digits"; exit 1; }
  admin_password="$(openssl rand -hex 12)"
  (umask 077; cat > .env <<EOF
SITE_DOMAIN=$domain
MAIL_USERNAME=$mail
MAIL_PASSWORD=$mail_password
DB_PASSWORD=$(openssl rand -hex 24)
ADMIN_USERNAME=admin
ADMIN_PASSWORD=$admin_password
EOF
  )
  echo "Saved settings in .env. Keep a private copy."
  echo "Admin login: admin / $admin_password"
fi

mkdir -p -m 700 backups
docker compose up -d --build
echo "Started. Open https://$(sed -n 's/^SITE_DOMAIN=//p' .env) in about a minute."
