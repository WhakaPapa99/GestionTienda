<?php
declare(strict_types=1);

require_once __DIR__ . '/gateway.php';

if (($_SERVER['REQUEST_METHOD'] ?? '') !== 'POST') {
    emitJson(405, ['estado' => 'error', 'mensaje' => 'Método no permitido. Usa POST.']);
}

$rawBody = file_get_contents('php://input');
if ($rawBody === false || trim($rawBody) === '') {
    emitJson(400, ['estado' => 'error', 'mensaje' => 'Cuerpo JSON vacío.']);
}

[$statusCode, $data] = callAppServer('POST', '/auth_login.php', [], $rawBody);

if ($statusCode === 200 && ($data['estado'] ?? '') === 'ok' && isset($data['usuario'])) {
    $token = createAuthToken($data['usuario']);
    $data['token'] = $token;
}

emitJson($statusCode, $data);
