<?php
declare(strict_types=1);

require_once __DIR__ . '/cors_guard.php';
requireWebServerAccess();

if (($_SERVER['REQUEST_METHOD'] ?? '') !== 'POST') {
    sendJson(405, ['estado' => 'error', 'mensaje' => 'Método no permitido. Usa POST.']);
}

$body = readJsonBody();
$username = trim((string) ($body['username'] ?? ''));
$password = (string) ($body['password'] ?? '');

if ($username === '' || $password === '') {
    sendJson(400, [
        'estado' => 'error',
        'mensaje' => 'Debe indicar usuario y contraseña.',
    ]);
}

try {
    $pdo = getDbConnection();
    $stmt = $pdo->prepare(
        'SELECT id, username, password_hash, nombre_completo, direccion_defecto, activo
         FROM usuarios_app
         WHERE username = :username
         LIMIT 1'
    );
    $stmt->execute([':username' => $username]);
    $user = $stmt->fetch();

    if (!$user || (int) $user['activo'] !== 1 || !password_verify($password, (string) $user['password_hash'])) {
        sendJson(401, [
            'estado' => 'error',
            'mensaje' => 'Usuario o contraseña incorrectos.',
        ]);
    }

    sendJson(200, [
        'estado' => 'ok',
        'usuario' => [
            'id' => (int) $user['id'],
            'username' => $user['username'],
            'nombre_completo' => $user['nombre_completo'],
            'direccion_defecto' => $user['direccion_defecto'],
        ],
    ]);
} catch (Throwable $e) {
    sendJson(500, [
        'estado' => 'error',
        'mensaje' => 'Error interno al autenticar el usuario.',
    ]);
}
