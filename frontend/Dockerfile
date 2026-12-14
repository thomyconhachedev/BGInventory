# ===== BUILD (Vite) =====
FROM node:20-alpine AS builder

WORKDIR /app

COPY package*.json ./
RUN npm ci

COPY . .
RUN npm run build

# ===== RUN (nginx) =====
FROM nginx:1.27-alpine

# Config: sirve SPA + proxy /api -> gateway
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Estaticos del build
COPY --from=builder /app/dist /usr/share/nginx/html

EXPOSE 80

HEALTHCHECK --interval=30s --timeout=5s --retries=5 \
  CMD wget -q --spider http://localhost:80/ || exit 1
