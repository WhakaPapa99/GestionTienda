<?php
declare(strict_types=1);

// ============================================================================
// Configuración del App Server (API REST interna)
// Conexión a MySQL (puerto 3307 en XAMPP) usando exclusivamente: usu_bbdd
// ============================================================================

const DB_HOST = '127.0.0.1';
const DB_PORT = 3307;
const DB_NAME = 'freshmarket_db';
const DB_USER = 'usu_bbdd';
const DB_PASS = 'PassBbdd2026!';

// Usuario técnico autorizado para consumir la API desde el Web Server
const API_USER = 'usu_api';
const API_PASS = 'PassApi2026!';

// Orígenes CORS permitidos (SOLO el Web Server, nunca '*')
const ALLOWED_WEB_ORIGINS = [
    'http://localhost',
    'http://127.0.0.1',
    'http://localhost:80',
];

// IPs permitidas del Web Server
const ALLOWED_WEB_IPS = [
    '127.0.0.1',
    '::1',
];

function getDbConnection(): PDO
{
    static $pdo = null;
    if ($pdo instanceof PDO) {
        return $pdo;
    }

    $dsn = sprintf('mysql:host=%s;port=%d;dbname=%s;charset=utf8mb4', DB_HOST, DB_PORT, DB_NAME);
    $options = [
        PDO::ATTR_ERRMODE            => PDO::ERRMODE_EXCEPTION,
        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
        PDO::ATTR_EMULATE_PREPARES   => false,
    ];

    $pdo = new PDO($dsn, DB_USER, DB_PASS, $options);
    return $pdo;
}
