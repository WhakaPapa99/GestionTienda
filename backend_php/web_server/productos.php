<?php
declare(strict_types=1);

require_once __DIR__ . '/gateway.php';

if (($_SERVER['REQUEST_METHOD'] ?? '') !== 'GET') {
    emitJson(405, ['estado' => 'error', 'mensaje' => 'Método no permitido. Usa GET.']);
}

$user = requireAppUser();

$query = ['lang' => getClientLang()];
if (isset($_GET['categoria']) && trim((string) $_GET['categoria']) !== '') {
    $query['categoria'] = trim((string) $_GET['categoria']);
}
if (isset($_GET['q']) && trim((string) $_GET['q']) !== '') {
    $query['q'] = trim((string) $_GET['q']);
}

[$statusCode, $data] = callAppServer(
    'GET',
    '/productos.php',
    $query,
    null,
    [
        'X-App-User: ' . $user['username'],
        'X-App-User-Id: ' . $user['id'],
    ]
);

emitJson($statusCode, $data);
