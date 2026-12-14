# BGInventory — Requisitos y guía de despliegue en AWS EC2

Esta guía asume que todo el sistema (MySQL + 11 microservicios + gateway + frontend)
corre en **contenedores Docker** dentro de una sola instancia EC2, usando el
`docker-compose.yml` de la raíz del repositorio.

---

## 1. Requisitos de la instancia EC2

| Concepto | Recomendación | Mínimo viable |
|---|---|---|
| **Sistema Operativo** | Ubuntu 24.04 LTS (ami-0) o Amazon Linux 2023 | Ubuntu 22.04 LTS |
| **Tipo de instancia** | **t3.large** (2 vCPU · 8 GiB RAM) | t3.medium (2 vCPU · 4 GiB) — justo, ajusta `JAVA_TOOL_OPTIONS=-Xmx384m` en `.env` |
| **Almacenamiento** | **gp3 de 30 GB** | 20 GB |
| **Tipo de almacenamiento** | gp3 (SSD) | gp2 |

> ⚠️ **No uses t2.micro / t3.micro (free tier):** levanta 13 procesos JVM + MySQL.
> Con 1 GB de RAM no hay forma. Incluso t3.medium queda justo: cada contenedor Java
> tiene un techo de heap configurable con `JAVA_TOOL_OPTIONS` (por defecto `-Xmx512m`).

### Puerto/Security Group (SG) de entrada

| Puerto | Protocolo | Origen | Para qué |
|---|---|---|---|
| 22 | TCP | **Solo tu IP** (no 0.0.0.0/0) | SSH |
| 80 | TCP | 0.0.0.0/0 | Frontend (HTTP) |
| 443 | TCP | 0.0.0.0/0 | HTTPS (opcional, con dominio) |
| 8080 | TCP | 0.0.0.0/0 *(o solo tu IP mientras pruebas)* | Gateway / Swagger directo |

**No abras el 3306 al mundo.** MySQL solo se publica en `127.0.0.1:3306` dentro de
la propia instancia; los microservicios se conectan por la red interna de Docker.

### Cuenta AWS
- Cuenta AWS con límite de vCPU suficiente (por defecto se puede lanzar t3.large).
- **No necesitas** RDS, EKS, Load Balancer ni ECR para esta arquitectura.

---

## 2. Requisitos de software en la instancia

```bash
# Ubuntu 24.04 — Docker Engine + Compose v2
sudo apt-get update
sudo apt-get install -y ca-certificates curl git
sudo install -m 0755 -d /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg
echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo $VERSION_CODENAME) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null
sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
sudo usermod -aG docker $USER   # y vuelve a entrar por SSH
```

Verificación:
```bash
docker --version        # Docker version 27+
docker compose version  # Docker Compose version v2.29+
```

> Java, Maven y MySQL **no** se instalan en la instancia: todo vive dentro de las imágenes.

---

## 3. Pasos de despliegue

```bash
# 1. Clonar el repo
git clone https://github.com/thomyconhachedev/BGInventory.git
cd BGInventory

# 2. Configurar variables de entorno
cp .env.example .env
nano .env            # revisa contraseñas, JWT_SECRET y JAVA_TOOL_OPTIONS

# 3. Construir y levantar todo (primera vez: ~10-20 min por las 12 imágenes Maven)
docker compose up -d --build

# 4. Ver estado
docker compose ps
docker compose logs -f api-gateway     # Ctrl+C para salir

# 5. Probar
curl -s http://localhost:8080/swagger-ui.html | head -5
```

### Verificación desde tu navegador
- **Swagger agregado:** `http://<IP_PUBLICA>:8080/swagger-ui.html`
- **Frontend:** `http://<IP_PUBLICA>:3000`
- Login/registro de prueba: `POST http://<IP_PUBLICA>:8080/api/v1/auth/register`

### Frontend
Ya está integrado en `frontend/` (React + Vite + Tailwind). El propio compose lo
compila dentro de Docker (multi-stage: `node:20` → `nginx`) y el nginx del contenedor
hace de proxy de `/api/**` hacia el gateway, así que **no hay problemas de CORS**.
La app usa `axios` con `baseURL=/api/v1` (relativa, sin IPs hardcodeadas).

Si modificas el frontend: `docker compose up -d --build frontend`.

---

## 4. Comandos útiles del día a día

```bash
docker compose ps                          # estado de los contenedores
docker compose logs -f ms-productos        # logs de un servicio
docker compose restart ms-auth             # reiniciar un servicio
docker compose up -d --build               # redeploy tras git pull
docker compose down                         # parar todo (los datos MySQL persisten)
docker compose down -v                      # parar y BORRAR la base de datos
docker stats                               # CPU/RAM en vivo
```

**Backup de la base de datos:**
```bash
docker exec bginventory-mysql sh -c 'exec mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" --all-databases' > backup_$(date +%F).sql
```

**Restaurar:**
```bash
docker exec -i bginventory-mysql sh -c 'exec mysql -uroot -p"$MYSQL_ROOT_PASSWORD"' < backup_2026-01-01.sql
```

---

## 5. Opciones opcionales (recomendadas para "probar en serio")

| Opción | Esfuerzo | Beneficio |
|---|---|---|
| **Elastic IP** | 5 min | La IP pública no cambia al parar/arrancar la instancia |
| **Dominio + HTTPS** (Route53 + Caddy/Let's Encrypt o ALB+ACM) | 30-60 min | URL amigable y certificado SSL — sin esto todo es `http://IP:puerto` |
| **ECR + build en CI** (GitHub Actions) | 1 h | Builds fuera de la instancia (la instancia no gasta CPU compilando) |
| **docker compose --profile** o instancia separada para BD | 1 h | MySQL aislado en RDS/otra instancia si necesitas escalar |

---

## 6. Costos estimados (us-east-1, sin free tier)

| Recurso | Costo aprox. |
|---|---|
| t3.large (8 GB) corriendo 24/7 | ≈ USD 68 / mes |
| EBS gp3 30 GB | ≈ USD 2.4 / mes |
| Tráfico de salida (100 GB/mes) | ≈ USD 9 / mes |
| **Total** | **≈ USD 80 / mes** |

Para pruebas cortas: usa **Spot Instance** (hasta ~70% más barato) o para en la
noche (`docker compose stop` libera CPU pero la instancia sigue cobrándose).

---

## 7. Problemas comunes

| Síntoma | Causa / solución |
|---|---|
| `docker: permission denied` | Falta `usermod -aG docker $USER` + re-login |
| Un servicio en `Restarting` | `docker compose logs <servicio>` — casi siempre es la BD (aún inicializando) o RAM llena |
| `Communications link failure` al conectar a MySQL | Esperar a que `db` esté `healthy`: `docker compose ps` |
| `OutOfMemoryError` / contenedores matados | Baja el heap: `JAVA_TOOL_OPTIONS=-Xmx384m` en `.env`, o sube de instancia |
| El build Maven se queda sin memoria | Es transitorio (solo al construir); si falla, cierra otros procesos o usa swap: `fallocate -l 2G /swapfile && chmod 600 /swapfile && mkswap /swapfile && swapon /swapfile` |
| El frontend no conecta con la API | Debe llamar a rutas relativas `/api/v1/...`; si usa otra IP/puerto, agrégala en `CORS_ORIGINS` de `.env` |
| Frontend con datos viejos / cambios no aplican | `docker compose up -d --build` reconstruye; `docker compose build --no-cache <svc>` si caché sospechosa |

---

## 8. Arquitectura resultante

```
Internet ──► SG (80/443/8080/22)
              │
              ▼
        ┌──────────────────────────────── EC2 (Ubuntu + Docker) ───────────────────────────────┐
        │                                                                                      │
        │  frontend:3000 (nginx) ──proxy──► api-gateway:8080 ──┬──► ms-auth:8081               │
        │  (expuesto en :3000)      (único entry del backend) ├──► ms-usuarios:8082           │
        │                                                     ├──► ms-stock:8083             │
        │  Swagger: :8080/swagger-ui.html                     ├──► ms-productos:8084 ──┐      │
        │                                                     ├──► ms-categorias:8085  │      │
        │                                                     ├──► ms-bodegas:8086     ├─► ms-│
        │                                                     ├──► ms-proveedores:8087 │      │
        │                                                     ├──► ms-entradas:8088    │      │
        │                                                     ├──► ms-salidas:8089     │      │
        │                                                     ├──► ms-transferencias:  │      │
        │                                                     └──► ms-reportes:8091    │      │
        │                                                                                │      │
        │  db (MySQL 8.4, solo red interna, publicado en 127.0.0.1:3306) ◄───────────────┘      │
        │  11 bases: authdb · usersdb · stockdb · productosdb · categoriasdb · bodegasdb ·      │
        │            proveedoresdb · entradasdb · salidasdb · transferenciasdb · reportesdb     │
        └──────────────────────────────────────────────────────────────────────────────────────┘
```
