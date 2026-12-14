<?php
declare(strict_types=1);

require_once __DIR__ . '/config_db.php';

header('Content-Type: application/json; charset=UTF-8');

function sendJson(int $statusCode, array $payload): void
{
    http_response_code($statusCode);
    echo json_encode($payload, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

function getRequestedLang(): string
{
    $raw = $_GET['lang'] ?? ($_SERVER['HTTP_ACCEPT_LANGUAGE'] ?? 'es');
    $lang = strtolower(substr(trim((string) $raw), 0, 2));
    return in_array($lang, ['es', 'en'], true) ? $lang : 'es';
}

function readJsonBody(): array
{
    $raw = file_get_contents('php://input');
    if ($raw === false || trim($raw) === '') {
        return [];
    }
    $decoded = json_decode($raw, true);
    if (!is_array($decoded)) {
        sendJson(400, [
            'estado' => 'error',
            'mensaje' => 'El cuerpo de la petición no es un JSON válido.',
        ]);
    }
    return $decoded;
}

function extractBasicCredentials(): array
{
    if (isset($_SERVER['PHP_AUTH_USER'], $_SERVER['PHP_AUTH_PW'])) {
        return [(string) $_SERVER['PHP_AUTH_USER'], (string) $_SERVER['PHP_AUTH_PW']];
    }

    $authHeader = $_SERVER['HTTP_AUTHORIZATION']
        ?? $_SERVER['REDIRECT_HTTP_AUTHORIZATION']
        ?? '';

    if (stripos($authHeader, 'Basic ') === 0) {
        $decoded = base64_decode(substr($authHeader, 6), true);
        if ($decoded !== false && strpos($decoded, ':') !== false) {
            [$user, $pass] = explode(':', $decoded, 2);
            return [$user, $pass];
        }
    }

    return ['', ''];
}

/**
 * Protege el App Server aplicando:
 * 1) CORS estricto: solo permite el origen del Web Server (nunca '*').
 * 2) Restricción por IP del Web Server.
 * 3) Autenticación obligatoria del usuario técnico usu_api.
 */
function requireWebServerAccess(): void
{
    $origin = $_SERVER['HTTP_ORIGIN'] ?? '';
    $remoteIp = $_SERVER['REMOTE_ADDR'] ?? '';
    $method = $_SERVER['REQUEST_METHOD'] ?? 'GET';

    // 1. Validación de cabecera Origin (CORS)
    if ($origin !== '') {
        if (!in_array($origin, ALLOWED_WEB_ORIGINS, true)) {
            sendJson(403, [
                'estado' => 'error',
                'mensaje' => 'Acceso denegado por CORS: solo el Web Server está autorizado.',
            ]);
        }
        header('Access-Control-Allow-Origin: ' . $origin);
        header('Vary: Origin');
        header('Access-Control-Allow-Credentials: true');
        header('Access-Control-Allow-Methods: GET, POST, OPTIONS');
        header('Access-Control-Allow-Headers: Content-Type, Authorization, Accept-Language, X-App-User, X-App-User-Id');
    }

    if ($method === 'OPTIONS') {
        if ($origin === '') {
            sendJson(403, [
                'estado' => 'error',
                'mensaje' => 'Preflight CORS rechazado: origen ausente.',
            ]);
        }
        http_response_code(204);
        exit;
    }

    if ($origin === '') {
        sendJson(403, [
            'estado' => 'error',
            'mensaje' => 'Acceso directo bloqueado: solo el Web Server puede acceder al App Server.',
        ]);
    }

    // 2. Validación de IP origen
    if (!in_array($remoteIp, ALLOWED_WEB_IPS, true)) {
        sendJson(403, [
            'estado' => 'error',
            'mensaje' => 'IP no autorizada para acceder al App Server.',
        ]);
    }

    // 3. Autenticación con usu_api
    [$apiUser, $apiPass] = extractBasicCredentials();
    if (!hash_equals(API_USER, $apiUser) || !hash_equals(API_PASS, $apiPass)) {
        header('WWW-Authenticate: Basic realm="FreshMarket App Server"');
        sendJson(401, [
            'estado' => 'error',
            'mensaje' => 'Credenciales de API (usu_api) requeridas o inválidas.',
        ]);
    }
}
