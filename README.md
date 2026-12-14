# FreshMarket App (`GestionTienda`)

Aplicación móvil nativa para Android (Java) de tienda online y gestión de pedidos con persistencia local **SQLite**, comunicación asíncrona mediante **Retrofit + Gson**, carga de imágenes con **Glide**, soporte **multi-idioma (`es` / `en`)** y arquitectura backend **PHP 8 + MySQL/MariaDB (XAMPP)** dividida en **Web Server** y **App Server** con **CORS estricto** y separación de usuarios por capa.

---

## 1. Arquitectura de Seguridad y Capas

```text
[App Android (Java)]
   │  Usuario: usu_mvl (Login + Bearer Token)
   │  URL emulador: http://10.0.2.2/freshmarket_web/
   ▼
[Web Server - Apache Puerto 80]  (backend_php/web_server/)
   │  Valida sesión de usu_mvl y reenvía con:
   │  - Origin autorizado (CORS)
   │  - Auth Basic: usu_api
   ▼
[App Server - Apache Puerto 8080]  (backend_php/app_server/)
   │  Bloquea acceso directo (CORS + filtro IP + usu_api)
   │  Conecta por PDO usando: usu_bbdd
   ▼
[MySQL / MariaDB - Puerto 3307]  (freshmarket_db Multi-idioma)
```

### Usuarios del sistema

| Usuario | Capa | Rol |
| :--- | :--- | :--- |
| **`usu_mvl`** | App Android → Web Server | Usuario de la aplicación móvil (`usuarios_app`). Contraseña de prueba: `1234`. |
| **`usu_api`** | Web Server → App Server | Credencial máquina-a-máquina (HTTP Basic Auth) exigida por el App Server para aceptar peticiones del Web Server. |
| **`usu_bbdd`** | App Server → MySQL/MariaDB | Usuario técnico de base de datos con permisos limitados (`SELECT, INSERT, UPDATE, DELETE`) exclusivamente sobre `freshmarket_db.*`. |

---

## 2. Estructura del Proyecto

```text
GestionTienda/
├── app/
│   └── src/main/
│       ├── AndroidManifest.xml          # INTERNET, ACCESS_LOCAL_NETWORK, usesCleartextTraffic
│       ├── java/com/example/gestiontienda/
│       │   ├── MainActivity.java        # FragmentContainerView + BottomNavigationView + Badge + cambio idioma
│       │   ├── database/                # FreshMarketDbHelper (freshmarket_local.db), CarritoDao, FavoritosDao
│       │   ├── model/                   # Producto, CategoriaItem, ItemCarrito, FavoritoItem, Pedido, Usuario...
│       │   ├── network/                 # ApiService, RetrofitClient, SessionManager, LocaleHelper
│       │   └── ui/
│       │       ├── login/LoginActivity.java
│       │       ├── fragments/           # CatalogoFragment, CarritoFragment, PedidosFragment, FavoritosFragment
│       │       └── adapters/            # ProductoAdapter, CarritoAdapter, PedidoAdapter, FavoritoAdapter
│       └── res/
│           ├── values/strings.xml       # Textos en Español
│           ├── values-en/strings.xml    # Textos en Inglés
│           └── xml/network_security_config.xml
└── backend_php/
    ├── sql/
    │   ├── freshmarket_db.sql           # Esquema multi-idioma + 15 productos (es/en) + usu_mvl
    │   └── crear_usu_bbdd.sql           # Creación y permisos mínimos de usu_bbdd
    ├── web_server/                      # Capa pública (Gateway PHP + panel index.php + imagenes/)
    └── app_server/                      # API REST interna (cors_guard.php, config_db.php, endpoints)
```

---

## 3. Funcionalidades Implementadas

- **Pantalla de Login (`LoginActivity`)**:
  - Autenticación con `usu_mvl` contra el Web Server (`POST login.php`).
  - Selector de idioma (`ES` / `EN`) y URL del Web Server configurable (`http://10.0.2.2/freshmarket_web/` por defecto para el emulador).
  - Solicitud del permiso `ACCESS_LOCAL_NETWORK` en tiempo de ejecución para Android 17 (API 37).
  - Modo sin conexión para consultar el carrito y favoritos guardados en SQLite aunque el servidor esté apagado.
- **Catálogo (`CatalogoFragment`)**:
  - Consulta asíncrona (`GET productos.php?lang=es|en`), buscador en tiempo real (`SearchView`) y filtros por categoría (`ChipGroup`).
  - Carga de imágenes con **Glide**, selector `-`/`+`, botón **Añadir** (con `Snackbar` y actualización del badge del carrito) y botón de favorito.
- **Carrito Offline-First (`CarritoFragment`)**:
  - Lectura y persistencia inmediata en SQLite (`carrito_local`), modificación de cantidades, borrado por ítem y cálculo de Base imponible, IVA (10 %) y Total a pagar.
  - Tramitación de pedido (`AlertDialog` → `POST crear_pedido.php`) mediante transacción SQL con verificación/descuento de stock y vaciado automático del carrito tras éxito.
- **Historial de Pedidos (`PedidosFragment`)**:
  - Listado remoto (`GET historial_pedidos.php`) con `BottomSheetDialog` de detalle al pulsar cualquier pedido.
- **Mis Favoritos (`FavoritosFragment`)**:
  - Gestión local en SQLite (`favoritos_local`) con añadido directo al carrito en un toque (`Snackbar`).

---

## 4. Guía de Instalación y Ejecución (XAMPP + Android Studio)

1. **Base de datos (MySQL / MariaDB en XAMPP)**:
   - Arranca **Apache** y **MySQL** en XAMPP. *(En la configuración actual del proyecto MySQL escucha en el puerto `3307`; si usas el `3306` estándar, actualiza `DB_PORT` en `backend_php/app_server/config_db.php`.)*
   - En phpMyAdmin (o consola MySQL), importa en este orden:
     1. `backend_php/sql/freshmarket_db.sql`
     2. `backend_php/sql/crear_usu_bbdd.sql`
2. **Apache (separación Web Server / App Server)**:
   - Publica `backend_php/web_server/` como `freshmarket_web` dentro de `htdocs/` (puerto `80`).
   - Añade `Listen 8080` en `httpd.conf` y configura un `<VirtualHost *:8080>` en `httpd-vhosts.conf` apuntando a `backend_php/app_server/` con `AllowOverride All` y `Require ip 127.0.0.1 ::1`.
   - Reinicia Apache. Puedes verificar el flujo permitido (`ES`/`EN`) y el bloqueo directo al puerto `:8080` abriendo `http://localhost/freshmarket_web/` en tu navegador.
3. **Aplicación Android**:
   - Abre la carpeta raíz `GestionTienda` en **Android Studio**, sincroniza Gradle y ejecuta la app en el emulador.
   - Si Android solicita acceso a la red local, pulsa **Permitir** e inicia sesión con usuario **`usu_mvl`** y contraseña **`1234`**.
