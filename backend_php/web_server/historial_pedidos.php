<?php
declare(strict_types=1);

require_once __DIR__ . '/gateway.php';

if (($_SERVER['REQUEST_METHOD'] ?? '') !== 'GET') {
    emitJson(405, ['estado' => 'error', 'mensaje' => 'Método no permitido. Usa GET.']);
}

$user = requireAppUser();

$query = [
    'lang' => getClientLang(),
    'usuario_id' => (int) $user['id'],
];
if (isset($_GET['cliente']) && trim((string) $_GET['cliente']) !== '') {
    $query['cliente'] = trim((string) $_GET['cliente']);
}

[$statusCode, $data] = callAppServer(
    'GET',
    '/historial_pedidos.php',
    $query,
    null,
    [
        'X-App-User: ' . $user['username'],
        'X-App-User-Id: ' . $user['id'],
    ]
);

emitJson($statusCode, $data);
