# 🟣 BG Inventory Pro — Frontend

SPA de **Inventario General** construida con **React 18 + Vite + Tailwind CSS**, diseñada para
consumir el backend **Spring Boot 4.x** (microservicios a través del **API Gateway** en el puerto `8080`).

Tema **Dark Mode** con paleta morado oscuro profundo / negros / grises muy oscuros.

---

## 🚀 Puesta en marcha

```bash
cd Frontend
npm install
npm run dev        # http://localhost:5173
```

**Prerrequisito:** el backend debe estar levantado (API Gateway + microservicios en `localhost:8080`).

> En desarrollo, `vite.config.js` crea un **proxy** de `/api/**` hacia `http://localhost:8080`,
> lo que evita problemas de CORS/preflight con Spring Cloud Gateway.
> Para producción, configura `VITE_API_URL` (ver `.env.example`).

```bash
npm run build      # build de producción en dist/
npm run preview    # sirve dist/ en :4173
```

---

## 📁 Estructura del proyecto

```
Frontend/
├── index.html
├── package.json
├── vite.config.js              # Proxy /api -> gateway :8080
├── tailwind.config.js          # Paleta morado/negro + animaciones
├── postcss.config.js
├── .env.example                # VITE_API_URL
└── src/
    ├── main.jsx                # Punto de entrada (Router + Toast + Auth)
    ├── App.jsx                 # Rutas públicas/privadas
    ├── index.css               # Tailwind + componentes base (inputs, botones, cards)
    ├── api/                    # 🧩 Servicios / cliente HTTP
    │   ├── client.js           # Axios + interceptor Bearer + 401/403 globales
    │   ├── auth.service.js     # login / register / me
    │   ├── productos.service.js# CRUD productos (+ helper HATEOAS unwrap)
    │   └── inventario.service.js # categorías, proveedores, bodegas, stock
    ├── context/
    │   └── AuthContext.jsx     # Sesión JWT, restauración, logout
    ├── components/
    │   ├── guards/PrivateRoute.jsx   # Rutas protegidas + pública exclusiva
    │   ├── layout/             # Layout, Sidebar, Topbar (estado API real)
    │   ├── ui/                 # Modal, ConfirmDialog, Toast, StatCard, Pagination, Spinner, Icon
    │   └── products/           # ProductTable, ProductFormModal, StockAdjustModal
    ├── pages/
    │   ├── Login.jsx           # Inicio de sesión con validaciones
    │   ├── Register.jsx        # Creación de cuenta
    │   ├── Dashboard.jsx       # KPIs + filtros + tabla + CRUD
    │   └── NotFound.jsx
    └── utils/format.js         # Moneda CLP, fechas, SKU, estados de stock
```

---

## 🔐 Autenticación (JWT)

| Paso | Implementación |
|---|---|
| Login / Registro | `POST /api/v1/auth/login` y `/register` → `{ token }` |
| Almacenamiento | `localStorage` (`bg_inventory_token`) |
| Envío | **Request interceptor** de Axios: `Authorization: Bearer <token>` en cada petición |
| Restauración | Al cargar la app, `GET /api/v1/auth/me` revalida el token |
| Error global | **Response interceptor**: en `401/403` limpia el token y redirige a `/login` |
| Rutas | `<PrivateRoute>` bloquea el panel; `<PublicOnlyRoute>` evita volver a Login con sesión activa |
| Logout | Botón en el Sidebar → limpia storage + estado + redirige |

---

## 🌐 Endpoints consumidos

| Método | Ruta | Uso |
|---|---|---|
| POST | `/api/v1/auth/login` | Login |
| POST | `/api/v1/auth/register` | Registro (devuelve token → auto-login) |
| GET | `/api/v1/auth/me` | Perfil del usuario autenticado |
| GET | `/api/v1/productos/obtenerProductos` | Lista de productos (HATEOAS `content[]`) |
| POST | `/api/v1/productos/crear` | Crear producto |
| PUT | `/api/v1/productos/actualizar/{id}` | Editar / ajuste rápido de stock |
| DELETE | `/api/v1/productos/eliminarProducto/{id}` | Baja lógica |
| GET | `/api/v1/categorias/obtenerCategorias` | Select de categorías |
| GET | `/api/v1/proveedores/obtenerProveedores` | Select de proveedores |
| GET | `/api/v1/bodegas/allBodegasActivas` | Select de bodegas |
| GET | `/api/v1/stock/idBodega/{id}/idProducto/{id}` | Stock por bodega |
| PATCH | `/api/v1/stock/ajustar` | Ajuste `+/-` por bodega |
| POST | `/api/v1/stock/create` | Crea registro de stock si no existe (404) |

---

## 🖥️ Funcionalidades

- **Login / Registro** con validaciones en cliente y mensajes del backend.
- **Dashboard con KPIs:** productos totales, stock bajo, categorías, valor de inventario.
- **Búsqueda en tiempo real** (debounce 300 ms) por nombre, código/SKU, descripción o id.
- **Filtros:** categoría, estado de stock (disponible / bajo / agotado) y estado (activo/inactivo).
- **Paginación** del lado del cliente con selector de tamaño de página.
- **CRUD completo** en modales: crear, editar, eliminar con confirmación.
- **Gestión de stock:**
  - Botones `−1` / `+1` directos en cada fila.
  - Modal con ajuste preciso del stock total del producto.
  - Modal con ajuste por bodega (`PATCH /stock/ajustar` con delta +/-).
- **Toasts** flotantes para éxito/error, hover states, dark mode total.

---

## ⚠️ Notas sobre el backend actual

1. **Paginación:** el MS de productos no expone paginado (`Pageable`), por lo que la paginación
   es *client-side* sobre la lista completa.
2. **`codigo` (SKU):** el `ProductoRequestDTO` actual no incluye el campo; el frontend lo envía
   como extra (Jackson lo ignora) y, si no vuelve, muestra `SKU-{id}`.
3. **`estado`:** el alta/baja lógica la gestiona el backend (`activo`); el formulario lo muestra
   como lectura porque el DTO no lo acepta en escritura.
4. **CORS:** el gateway no tiene CORS configurado; se usa el proxy de Vite para evitarlo.
   Si se apunta directo a `http://localhost:8080`, hay que agregar CORS en el gateway.
5. **Códigos HTTP:** `register` responde 200, `crear` producto 201, `eliminar` 204 — el cliente
   los maneja de forma tolerante.

---

## 🧰 Stack

React 18 · Vite 5 · Tailwind CSS 3 · Axios 1 · React Router 6
