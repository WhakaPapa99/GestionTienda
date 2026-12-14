<?php
declare(strict_types=1);

require_once __DIR__ . '/cors_guard.php';
requireWebServerAccess();

if (($_SERVER['REQUEST_METHOD'] ?? '') !== 'POST') {
    sendJson(405, ['estado' => 'error', 'mensaje' => 'Método no permitido. Usa POST.']);
}

$body = readJsonBody();
$lang = in_array(strtolower((string) ($body['idioma'] ?? '')), ['es', 'en'], true)
    ? strtolower((string) $body['idioma'])
    : getRequestedLang();

$clienteNombre = trim((string) ($body['cliente_nombre'] ?? ''));
$direccion = trim((string) ($body['direccion'] ?? ''));
$notas = trim((string) ($body['notas'] ?? ''));
$usuarioId = isset($body['usuario_id']) && (int) $body['usuario_id'] > 0
    ? (int) $body['usuario_id']
    : (isset($_SERVER['HTTP_X_APP_USER_ID']) && (int) $_SERVER['HTTP_X_APP_USER_ID'] > 0
        ? (int) $_SERVER['HTTP_X_APP_USER_ID']
        : null);
$lineas = $body['lineas'] ?? [];

if ($clienteNombre === '' || $direccion === '' || !is_array($lineas) || count($lineas) === 0) {
    sendJson(400, [
        'estado' => 'error',
        'mensaje' => 'Faltan datos obligatorios del pedido (cliente, dirección o líneas).',
    ]);
}

try {
    $pdo = getDbConnection();
    $pdo->beginTransaction();

    $selectProd = $pdo->prepare(
        "SELECT
            p.id,
            p.precio,
            p.stock,
            COALESCE(pt_req.nombre, pt_es.nombre) AS nombre
         FROM productos p
         LEFT JOIN productos_traducciones pt_req
            ON pt_req.producto_id = p.id AND pt_req.idioma_codigo = :lang
         LEFT JOIN productos_traducciones pt_es
            ON pt_es.producto_id = p.id AND pt_es.idioma_codigo = 'es'
         WHERE p.id = :id AND p.activo = 1
         FOR UPDATE"
    );

    $updateStock = $pdo->prepare(
        'UPDATE productos SET stock = stock - :cantidad WHERE id = :id'
    );

    $lineasProcesadas = [];
    $totalCalculado = 0.0;

    foreach ($lineas as $linea) {
        $productoId = (int) ($linea['producto_id'] ?? 0);
        $cantidad = (int) ($linea['cantidad'] ?? 0);

        if ($productoId <= 0 || $cantidad <= 0) {
            $pdo->rollBack();
            sendJson(400, [
                'estado' => 'error',
                'mensaje' => 'Cada línea de pedido debe incluir producto_id y cantidad > 0.',
            ]);
        }

        $selectProd->execute([
            ':lang' => $lang,
            ':id' => $productoId,
        ]);
        $producto = $selectProd->fetch();

        if (!$producto) {
            $pdo->rollBack();
            sendJson(404, [
                'estado' => 'error',
                'mensaje' => 'Producto no encontrado o inactivo (ID ' . $productoId . ').',
            ]);
        }

        if ((int) $producto['stock'] < $cantidad) {
            $pdo->rollBack();
            sendJson(409, [
                'estado' => 'error',
                'mensaje' => sprintf(
                    'Stock insuficiente para "%s". Disponible: %d.',
                    $producto['nombre'],
                    (int) $producto['stock']
                ),
            ]);
        }

        $precioUnitario = (float) $producto['precio'];
        $totalCalculado += $precioUnitario * $cantidad;

        $lineasProcesadas[] = [
            'producto_id' => $productoId,
            'nombre_producto' => (string) $producto['nombre'],
            'cantidad' => $cantidad,
            'precio_unitario' => $precioUnitario,
        ];

        $updateStock->execute([
            ':cantidad' => $cantidad,
            ':id' => $productoId,
        ]);
    }

    $totalCalculado = round($totalCalculado, 2);

    $insertPedido = $pdo->prepare(
        'INSERT INTO pedidos (usuario_id, cliente_nombre, direccion, notas, idioma_codigo, total)
         VALUES (:usuario_id, :cliente_nombre, :direccion, :notas, :idioma_codigo, :total)'
    );
    $insertPedido->execute([
        ':usuario_id' => $usuarioId,
        ':cliente_nombre' => $clienteNombre,
        ':direccion' => $direccion,
        ':notas' => $notas,
        ':idioma_codigo' => $lang,
        ':total' => $totalCalculado,
    ]);

    $pedidoId = (int) $pdo->lastInsertId();

    $insertLinea = $pdo->prepare(
        'INSERT INTO lineas_pedido (pedido_id, producto_id, nombre_producto, cantidad, precio_unitario)
         VALUES (:pedido_id, :producto_id, :nombre_producto, :cantidad, :precio_unitario)'
    );

    foreach ($lineasProcesadas as $lp) {
        $insertLinea->execute([
            ':pedido_id' => $pedidoId,
            ':producto_id' => $lp['producto_id'],
            ':nombre_producto' => $lp['nombre_producto'],
            ':cantidad' => $lp['cantidad'],
            ':precio_unitario' => $lp['precio_unitario'],
        ]);
    }

    $pdo->commit();

    sendJson(201, [
        'estado' => 'ok',
        'mensaje' => 'Pedido registrado correctamente.',
        'pedido_id' => $pedidoId,
        'total' => $totalCalculado,
    ]);
} catch (Throwable $e) {
    if (isset($pdo) && $pdo instanceof PDO && $pdo->inTransaction()) {
        $pdo->rollBack();
    }
    sendJson(500, [
        'estado' => 'error',
        'mensaje' => 'Error al tramitar el pedido en el servidor.',
    ]);
}
