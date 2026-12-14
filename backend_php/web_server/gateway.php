<?php
declare(strict_types=1);

require_once __DIR__ . '/config_web.php';

header('Content-Type: application/json; charset=UTF-8');

function emitJson(int $statusCode, array $payload): void
{
    http_response_code($statusCode);
    echo json_encode($payload, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

function base64UrlEncode(string $data): string
{
    return rtrim(strtr(base64_encode($data), '+/', '-_'), '=');
}

function base64UrlDecode(string $data): string
{
    $remainder = strlen($data) % 4;
    if ($remainder !== 0) {
        $data .= str_repeat('=', 4 - $remainder);
    }
    $decoded = base64_decode(strtr($data, '-_', '+/'), true);
    return $decoded === false ? '' : $decoded;
}

function createAuthToken(array $usuario): string
{
    $payload = [
        'id' => (int) $usuario['id'],
        'username' => (string) $usuario['username'],
        'nombre_completo' => (string) $usuario['nombre_completo'],
        'exp' => time() + TOKEN_TTL_SECONDS,
    ];
    $encodedPayload = base64UrlEncode((string) json_encode($payload));
    $signature = hash_hmac('sha256', $encodedPayload, TOKEN_SECRET, true);
    return $encodedPayload . '.' . base64UrlEncode($signature);
}

function verifyAuthToken(string $token): ?array
{
    $parts = explode('.', trim($token));
    if (count($parts) !== 2) {
        return null;
    }

    [$encodedPayload, $encodedSig] = $parts;
    $expectedSig = base64UrlEncode(hash_hmac('sha256', $encodedPayload, TOKEN_SECRET, true));
    if (!hash_equals($expectedSig, $encodedSig)) {
        return null;
    }

    $payloadJson = base64UrlDecode($encodedPayload);
    $payload = json_decode($payloadJson, true);
    if (!is_array($payload) || !isset($payload['id'], $payload['username'], $payload['exp'])) {
        return null;
    }

    if ((int) $payload['exp'] < time()) {
        return null;
    }

    return $payload;
}

function getBearerToken(): string
{
    $header = $_SERVER['HTTP_AUTHORIZATION']
        ?? $_SERVER['REDIRECT_HTTP_AUTHORIZATION']
        ?? '';

    if (stripos($header, 'Bearer ') === 0) {
        return trim(substr($header, 7));
    }

    return '';
}

function requireAppUser(): array
{
    $token = getBearerToken();
    $user = $token !== '' ? verifyAuthToken($token) : null;
    if ($user === null) {
        emitJson(401, [
            'estado' => 'error',
            'mensaje' => 'Sesión no válida o expirada. Inicia sesión con usu_mvl.',
        ]);
    }
    return $user;
}

function getClientLang(): string
{
    $raw = $_GET['lang'] ?? ($_SERVER['HTTP_ACCEPT_LANGUAGE'] ?? 'es');
    $lang = strtolower(substr(trim((string) $raw), 0, 2));
    return in_array($lang, ['es', 'en'], true) ? $lang : 'es';
}

/**
 * Envía una petición HTTP al App Server adjuntando:
 * - Origin: WEB_ORIGIN (requerido por la política CORS del App Server)
 * - Authorization: Basic usu_api:PassApi2026!
 * Retorna [statusCode, decodedArrayOrRawBody].
 */
function callAppServer(
    string $method,
    string $endpoint,
    array $query = [],
    ?string $rawBody = null,
    array $extraHeaders = []
): array {
    $url = rtrim(APP_SERVER_URL, '/') . '/' . ltrim($endpoint, '/');
    if (count($query) > 0) {
        $url .= '?' . http_build_query($query);
    }

    $headers = [
        'Origin: ' . WEB_ORIGIN,
        'Authorization: Basic ' . base64_encode(API_USER . ':' . API_PASS),
        'Accept: application/json',
        'Accept-Language: ' . getClientLang(),
    ];

    if ($rawBody !== null) {
        $headers[] = 'Content-Type: application/json; charset=UTF-8';
    }

    foreach ($extraHeaders as $h) {
        $headers[] = $h;
    }

    if (function_exists('curl_init')) {
        $ch = curl_init($url);
        curl_setopt_array($ch, [
            CURLOPT_RETURNTRANSFER => true,
            CURLOPT_CUSTOMREQUEST => strtoupper($method),
            CURLOPT_HTTPHEADER => $headers,
            CURLOPT_TIMEOUT => 10,
        ]);

        if ($rawBody !== null) {
            curl_setopt($ch, CURLOPT_POSTFIELDS, $rawBody);
        }

        $response = curl_exec($ch);
        $statusCode = (int) curl_getinfo($ch, CURLINFO_HTTP_CODE);
        $curlError = curl_error($ch);
        curl_close($ch);

        if ($response === false) {
            return [502, ['estado' => 'error', 'mensaje' => 'No se pudo conectar con el App Server: ' . $curlError]];
        }

        $decoded = json_decode($response, true);
        return [$statusCode > 0 ? $statusCode : 502, is_array($decoded) ? $decoded : ['estado' => 'error', 'mensaje' => $response]];
    }

    // Fallback sin cURL
    $context = stream_context_create([
        'http' => [
            'method' => strtoupper($method),
            'header' => implode("\r\n", $headers),
            'content' => $rawBody ?? '',
            'ignore_errors' => true,
            'timeout' => 10,
        ],
    ]);

    $response = @file_get_contents($url, false, $context);
    $statusCode = 502;
    if (isset($http_response_header[0]) && preg_match('/\s(\d{3})\s/', $http_response_header[0], $m)) {
        $statusCode = (int) $m[1];
    }

    if ($response === false) {
        return [502, ['estado' => 'error', 'mensaje' => 'No se pudo conectar con el App Server.']];
    }

    $decoded = json_decode($response, true);
    return [$statusCode, is_array($decoded) ? $decoded : ['estado' => 'error', 'mensaje' => $response]];
}
