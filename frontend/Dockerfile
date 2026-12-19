# ── Stage 1 : Build React ───────────────────────────────────
FROM node:20-alpine AS builder

WORKDIR /app

# Copier package.json en premier pour le cache Docker
COPY package.json ./
RUN npm install

COPY . .
RUN npm run build

# ── Stage 2 : Serve avec Nginx ───────────────────────────────
FROM nginx:alpine

# Copier le build React dans le dossier servi par Nginx
COPY --from=builder /app/dist /usr/share/nginx/html

# Config Nginx pour React Router (SPA)
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

HEALTHCHECK --interval=30s --timeout=5s \
  CMD wget -qO- http://localhost:80 || exit 1
