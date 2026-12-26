#!/usr/bin/env bash
set -euo pipefail
# Docker DNS résout les services entre conteneurs. Le navigateur hôte a besoin
# d'une correspondance DNS locale vers le port publié.
if awk '$1=="127.0.0.1" {for(i=2;i<=NF;i++) if($i=="stagepilot") found=1} END{exit !found}' /etc/hosts; then
    echo 'Nom stagepilot déjà configuré.'
elif awk '{for(i=2;i<=NF;i++) if($i=="stagepilot") found=1} END{exit !found}' /etc/hosts; then
    echo 'Une entrée stagepilot existe avec une autre adresse. Corrigez-la dans /etc/hosts (127.0.0.1 stagepilot).' >&2
    exit 1
else
    printf '\n127.0.0.1 stagepilot\n' | sudo tee -a /etc/hosts >/dev/null
    echo 'Nom stagepilot configuré.'
fi
getent hosts stagepilot
echo 'Accès : http://stagepilot:8080/'
