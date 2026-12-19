# DevOps Lab — Task Manager

Ton projet fil rouge pour apprendre le DevOps étape par étape.
Une API Java 17 Spring Boot (architecture hexagonale) + un frontend React,
conçus pour progresser de Docker jusqu'au cloud.

---

## Architecture applicative

```
devops-lab/
├── backend/                         # Spring Boot 3 — Java 17
│   ├── src/main/java/com/devopslab/
│   │   ├── domain/                  # Cœur métier pur (aucune dépendance)
│   │   │   ├── model/               #   Task, TaskStatus, TaskPriority
│   │   │   └── port/
│   │   │       ├── in/              #   TaskUseCase (port entrant)
│   │   │       └── out/             #   TaskRepository (port sortant)
│   │   ├── application/             # Orchestration métier
│   │   │   └── usecase/             #   TaskService
│   │   └── infrastructure/          # Détails techniques
│   │       ├── persistence/         #   JPA, PostgreSQL, adaptateur
│   │       └── web/                 #   REST Controller, DTOs
│   └── Dockerfile                   # Multi-stage build
│
├── frontend/                        # React 18 + Vite
│   ├── src/
│   │   ├── App.jsx                  # Kanban board complet
│   │   ├── api/taskApi.js           # Couche appels HTTP
│   │   └── index.css                # Design system dark
│   ├── nginx.conf                   # Config Nginx pour SPA
│   └── Dockerfile                   # Multi-stage build
│
├── monitoring/
│   ├── prometheus.yml               # Scrape Spring Boot Actuator
│   └── grafana/provisioning/        # Datasources auto-configurées
│
├── k8s/
│   └── base/                        # Manifests Kubernetes
│       ├── namespace.yml
│       ├── configmap.yml
│       ├── postgres.yml
│       ├── backend.yml              # Deployment + Service + probes
│       ├── frontend.yml
│       ├── ingress.yml              # Routing + TLS
│       └── hpa.yml                  # Autoscaling
│
├── .github/workflows/ci-cd.yml      # Pipeline GitHub Actions complet
└── docker-compose.yml               # Stack locale complète
```

---

## Roadmap DevOps — étape par étape

### Phase 2 — Docker (commence ici)

```bash
# Prérequis : Docker Desktop installé

# 1. Lancer toute la stack en une commande
docker compose up --build

# URLs disponibles :
# Frontend  → http://localhost:3000
# API       → http://localhost:8080/api/tasks
# Swagger   → http://localhost:8080/swagger-ui.html
# Prometheus→ http://localhost:9090
# Grafana   → http://localhost:3001  (admin / admin)

# 2. Voir les logs en temps réel
docker compose logs -f backend

# 3. Voir les containers actifs
docker ps

# 4. Entrer dans le container backend
docker exec -it devopslab-backend sh

# 5. Arrêter
docker compose down

# 6. Arrêter + supprimer les volumes (repart de zéro)
docker compose down -v
```

**Ce que tu apprends ici :** Dockerfile multi-stage, docker-compose,
healthchecks, volumes, variables d'environnement, networking entre services.

---

### Phase 3 — CI/CD avec GitHub Actions

```bash
# 1. Pusher le code sur GitHub
git init
git add .
git commit -m "feat: initial devops lab setup"
git remote add origin https://github.com/TON_COMPTE/devops-lab.git
git push -u origin main

# 2. Le pipeline se déclenche automatiquement :
#    - Tests Java (Maven)
#    - Lint React
#    - Build images Docker
#    - Push sur GitHub Container Registry
#    - Deploy sur Kubernetes (si configuré)

# 3. Voir les secrets à configurer dans GitHub :
#    Settings → Secrets → Actions
#    KUBECONFIG → contenu de ~/.kube/config
```

**Ce que tu apprends ici :** Pipeline CI/CD, GitHub Actions, Docker registry,
rolling deployments, secrets management.

---

### Phase 4 — Kubernetes

```bash
# Prérequis : minikube ou kind installé

# 1. Démarrer un cluster local
minikube start --cpus=2 --memory=4g
# ou
kind create cluster --name devopslab

# 2. Déployer toute l'application
kubectl apply -f k8s/base/

# 3. Vérifier que tout tourne
kubectl get all -n devopslab

# 4. Voir les logs d'un pod
kubectl logs -f deployment/task-api -n devopslab

# 5. Exposer le service en local (minikube)
minikube service task-ui-service -n devopslab

# 6. Scaler manuellement
kubectl scale deployment task-api --replicas=3 -n devopslab

# 7. Simuler une mise à jour
kubectl set image deployment/task-api \
  task-api=ghcr.io/TON_COMPTE/devops-lab/task-api:nouvelle-version \
  -n devopslab

# 8. Rollback si problème
kubectl rollout undo deployment/task-api -n devopslab
```

**Ce que tu apprends ici :** Pods, Deployments, Services, Ingress,
ConfigMaps, Secrets, HPA, rolling updates, rollbacks.

---

### Phase 5 — Monitoring (Prometheus + Grafana)

L'app expose déjà ses métriques sur `/actuator/prometheus`.
Prometheus les collecte toutes les 10 secondes.

```bash
# 1. Ouvrir Grafana : http://localhost:3001
#    Login : admin / admin

# 2. La datasource Prometheus est déjà configurée automatiquement

# 3. Importer le dashboard Spring Boot officiel
#    Dashboards → Import → ID : 12900

# 4. Requêtes PromQL utiles à tester dans Prometheus :
#    http://localhost:9090

# Nombre de requêtes HTTP par seconde
rate(http_server_requests_seconds_count[1m])

# Latence P99 de l'API
histogram_quantile(0.99, rate(http_server_requests_seconds_bucket[5m]))

# Mémoire JVM utilisée
jvm_memory_used_bytes{area="heap"}

# Nombre de connexions actives à la BDD
hikaricp_connections_active
```

**Ce que tu apprends ici :** Métriques Micrometer, PromQL,
dashboards Grafana, alerting, SLIs/SLOs.

---

### Phase 6 — Cloud (AWS / GCP / Azure)

Une fois à l'aise avec les phases précédentes :

```bash
# Option 1 : AWS EKS (Kubernetes managé)
eksctl create cluster --name devopslab --region eu-west-3 --nodes 2
aws ecr create-repository --repository-name task-api
kubectl apply -f k8s/base/

# Option 2 : Google Cloud Run (serverless containers, plus simple)
gcloud run deploy task-api \
  --image gcr.io/TON_PROJECT/task-api:latest \
  --platform managed \
  --region europe-west1

# Option 3 : Terraform (Infrastructure as Code)
# Voir le dossier terraform/ (à créer lors de cette phase)
```

---

## Développement local (sans Docker)

```bash
# Prérequis : Java 17, Maven, Node 20, PostgreSQL

# Backend
cd backend
mvn spring-boot:run

# Frontend
cd frontend
npm install
npm run dev
# → http://localhost:5173 (proxy vers backend :8080 automatique)

# Tests
cd backend
mvn test
```

## Endpoints API

| Méthode | URL | Description |
|---------|-----|-------------|
| GET | /api/tasks | Liste toutes les tâches |
| GET | /api/tasks/:id | Récupère une tâche |
| POST | /api/tasks | Crée une tâche |
| PUT | /api/tasks/:id | Met à jour une tâche |
| PATCH | /api/tasks/:id/start | Démarre (TODO→IN_PROGRESS) |
| PATCH | /api/tasks/:id/complete | Termine (IN_PROGRESS→DONE) |
| DELETE | /api/tasks/:id | Supprime une tâche |
| GET | /actuator/health | Health check |
| GET | /actuator/prometheus | Métriques Prometheus |
