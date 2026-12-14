<?php
declare(strict_types=1);

require_once __DIR__ . '/gateway.php';

if (($_SERVER['REQUEST_METHOD'] ?? '') !== 'POST') {
    emitJson(405, ['estado' => 'error', 'mensaje' => 'Método no permitido. Usa POST.']);
}

$user = requireAppUser();

$rawBody = file_get_contents('php://input');
$decoded = json_decode((string) $rawBody, true);
if (!is_array($decoded)) {
    emitJson(400, ['estado' => 'error', 'mensaje' => 'Cuerpo JSON inválido.']);
}

$decoded['usuario_id'] = (int) $user['id'];
if (!isset($decoded['idioma']) || trim((string) $decoded['idioma']) === '') {
    $decoded['idioma'] = getClientLang();
}

[$statusCode, $data] = callAppServer(
    'POST',
    '/crear_pedido.php',
    ['lang' => getClientLang()],
    (string) json_encode($decoded, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES),
    [
        'X-App-User: ' . $user['username'],
        'X-App-User-Id: ' . $user['id'],
    ]
);

emitJson($statusCode, $data);
