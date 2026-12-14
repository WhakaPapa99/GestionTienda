<?php
declare(strict_types=1);

require_once __DIR__ . '/cors_guard.php';
requireWebServerAccess();

if (($_SERVER['REQUEST_METHOD'] ?? '') !== 'GET') {
    sendJson(405, ['estado' => 'error', 'mensaje' => 'Método no permitido. Usa GET.']);
}

$lang = getRequestedLang();
$cliente = trim((string) ($_GET['cliente'] ?? ''));
$usuarioId = isset($_GET['usuario_id']) && (int) $_GET['usuario_id'] > 0
    ? (int) $_GET['usuario_id']
    : (isset($_SERVER['HTTP_X_APP_USER_ID']) && (int) $_SERVER['HTTP_X_APP_USER_ID'] > 0
        ? (int) $_SERVER['HTTP_X_APP_USER_ID']
        : null);

try {
    $pdo = getDbConnection();

    $sql = 'SELECT id, usuario_id, cliente_nombre, direccion, notas, idioma_codigo, total, fecha_pedido
            FROM pedidos
            WHERE 1=1';
    $params = [];

    if ($usuarioId !== null) {
        $sql .= ' AND (usuario_id = :usuario_id OR usuario_id IS NULL)';
        $params[':usuario_id'] = $usuarioId;
    }

    if ($cliente !== '') {
        $sql .= ' AND cliente_nombre LIKE :cliente';
        $params[':cliente'] = '%' . $cliente . '%';
    }

    $sql .= ' ORDER BY fecha_pedido DESC, id DESC';

    $stmt = $pdo->prepare($sql);
    $stmt->execute($params);
    $pedidosRaw = $stmt->fetchAll();

    $lineasStmt = $pdo->prepare(
        "SELECT
            lp.id,
            lp.producto_id,
            COALESCE(pt_req.nombre, pt_es.nombre, lp.nombre_producto) AS nombre_producto,
            lp.cantidad,
            lp.precio_unitario
         FROM lineas_pedido lp
         LEFT JOIN productos_traducciones pt_req
            ON pt_req.producto_id = lp.producto_id AND pt_req.idioma_codigo = :lang
         LEFT JOIN productos_traducciones pt_es
            ON pt_es.producto_id = lp.producto_id AND pt_es.idioma_codigo = 'es'
         WHERE lp.pedido_id = :pedido_id
         ORDER BY lp.id ASC"
    );

    $pedidos = [];
    foreach ($pedidosRaw as $p) {
        $lineasStmt->execute([
            ':lang' => $lang,
            ':pedido_id' => (int) $p['id'],
        ]);
        $lineasRaw = $lineasStmt->fetchAll();

        $totalArticulos = 0;
        $lineas = [];
        foreach ($lineasRaw as $l) {
            $cant = (int) $l['cantidad'];
            $totalArticulos += $cant;
            $lineas[] = [
                'producto_id' => (int) $l['producto_id'],
                'nombre_producto' => $l['nombre_producto'],
                'cantidad' => $cant,
                'precio_unitario' => (float) $l['precio_unitario'],
            ];
        }

        $pedidos[] = [
            'id' => (int) $p['id'],
            'cliente_nombre' => $p['cliente_nombre'],
            'direccion' => $p['direccion'],
            'notas' => $p['notas'],
            'idioma_codigo' => $p['idioma_codigo'],
            'total' => (float) $p['total'],
            'fecha_pedido' => $p['fecha_pedido'],
            'num_articulos' => $totalArticulos,
            'lineas' => $lineas,
        ];
    }

    sendJson(200, [
        'estado' => 'ok',
        'idioma' => $lang,
        'pedidos' => $pedidos,
    ]);
} catch (Throwable $e) {
    sendJson(500, [
        'estado' => 'error',
        'mensaje' => 'Error al consultar el historial de pedidos.',
    ]);
}
