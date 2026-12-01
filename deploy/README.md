# Déploiement — EVA Compta Consulting (VPS Hostinger, Docker)

## 1. Installation initiale sur le VPS (une seule fois)

Connexion SSH en root sur le VPS (Ubuntu 24.04, Docker + Compose v2 déjà installés) :

```bash
mkdir -p /opt/app
cd /opt/app
```

Copier `deploy/docker-compose.yml` de ce dépôt vers `/opt/app/docker-compose.yml` sur le VPS
(depuis votre machine, en remplaçant `VPS_IP` par l'IP du serveur) :

```bash
scp deploy/docker-compose.yml root@VPS_IP:/opt/app/docker-compose.yml
```

Créer le fichier `.env` sur le VPS à partir du modèle, puis le compléter :

```bash
scp deploy/.env.example root@VPS_IP:/opt/app/.env
ssh root@VPS_IP "nano /opt/app/.env"   # ajuster les valeurs (JAVA_OPTS, etc.)
```

Se connecter une première fois à GHCR sur le VPS (nécessaire car le paquet
`evacomptable` est privé par défaut — remplacer `GHCR_TOKEN` par un token
GitHub avec le scope `read:packages`, ou le même token que le secret
`GHCR_TOKEN`) :

```bash
echo "<GHCR_TOKEN>" | docker login ghcr.io -u evaristebitumbila --password-stdin
```

Premier démarrage :

```bash
cd /opt/app
docker compose pull
docker compose up -d
docker compose logs -f app   # vérifier que l'appli démarre correctement
```

L'application écoute sur le port **8080** (`http://VPS_IP:8080`).

Si un pare-feu est actif (ufw) :

```bash
ufw allow 8080/tcp
```

## 2. Déploiements suivants

Automatiques : chaque `push` sur `main` déclenche `.github/workflows/deploy.yml`,
qui build l'image, la pousse sur GHCR, puis se connecte en SSH au VPS pour
exécuter :

```bash
cd /opt/app && docker login ghcr.io ... && docker compose pull && docker compose up -d && docker image prune -f
```

Pour déclencher un déploiement manuellement sans push, utiliser l'onglet
*Actions* du dépôt GitHub → workflow *Déploiement EVA Compta* → *Run workflow*.

## 3. Secrets GitHub à configurer

Dans **Settings → Secrets and variables → Actions** du dépôt :

| Secret         | Description                                                                 |
|----------------|------------------------------------------------------------------------------|
| `VPS_HOST`     | Adresse IP (ou domaine) du VPS Hostinger                                    |
| `VPS_USER`     | Utilisateur SSH (ex : `root`)                                               |
| `VPS_SSH_KEY`  | Clé privée SSH (format PEM) ayant accès au VPS, sans phrase de passe        |
| `GHCR_TOKEN`   | Personal Access Token GitHub (scope `write:packages`/`read:packages`) utilisé par le VPS pour `docker login ghcr.io` |

`GITHUB_TOKEN` (build + push de l'image vers GHCR) est fourni automatiquement
par GitHub Actions — rien à configurer.

### Générer la clé SSH dédiée au déploiement

```bash
ssh-keygen -t ed25519 -C "deploy-evacompta" -f deploy_key -N ""
# -> copier deploy_key.pub dans /root/.ssh/authorized_keys sur le VPS
# -> copier le contenu de deploy_key (clé privée) dans le secret VPS_SSH_KEY
```

## 4. Sauvegarde des données

Les données persistantes (base H2 et images uploadées) vivent dans deux
volumes Docker nommés, montés par `docker-compose.yml` :

- `app_data` → `/app/data` (fichier H2 `evacompta.mv.db`)
- `app_uploads` → `/app/uploads` (images téléversées via le back office)

Sauvegarde ponctuelle :

```bash
docker run --rm -v app_app_data:/data -v $(pwd):/backup alpine \
  tar czf /backup/app_data-$(date +%F).tar.gz -C /data .
```

(Le préfixe `app_` dépend du nom du dossier `/opt/app` — vérifier avec
`docker volume ls`.)
