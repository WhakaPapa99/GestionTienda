<?php
declare(strict_types=1);

// ============================================================================
// Configuración del Web Server (Capa Pública / Gateway hacia el App Server)
// ============================================================================

const APP_SERVER_URL = 'http://127.0.0.1:8080';
const WEB_ORIGIN = 'http://localhost';

// Credenciales máquina-a-máquina del usuario de API (usu_api)
const API_USER = 'usu_api';
const API_PASS = 'PassApi2026!';

// Secreto HMAC para tokens de sesión del usuario móvil (usu_mvl)
const TOKEN_SECRET = 'FreshMarket_WebServer_Secret_2026!';
const TOKEN_TTL_SECONDS = 86400; // 24 horas
