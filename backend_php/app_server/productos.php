<?php
declare(strict_types=1);

require_once __DIR__ . '/cors_guard.php';
requireWebServerAccess();

if (($_SERVER['REQUEST_METHOD'] ?? '') !== 'GET') {
    sendJson(405, ['estado' => 'error', 'mensaje' => 'Método no permitido. Usa GET.']);
}

$lang = getRequestedLang();
$categoriaFiltro = trim((string) ($_GET['categoria'] ?? ''));
$queryFiltro = trim((string) ($_GET['q'] ?? ''));

try {
    $pdo = getDbConnection();

    $sql = "
        SELECT
            p.id,
            c.codigo AS categoria_codigo,
            COALESCE(ct_req.nombre, ct_es.nombre) AS categoria,
            COALESCE(pt_req.nombre, pt_es.nombre) AS nombre,
            COALESCE(pt_req.descripcion, pt_es.descripcion) AS descripcion,
            p.precio,
            p.stock,
            p.imagen_url
        FROM productos p
        INNER JOIN categorias c ON c.id = p.categoria_id
        LEFT JOIN categorias_traducciones ct_req
            ON ct_req.categoria_id = c.id AND ct_req.idioma_codigo = :lang_cat
        LEFT JOIN categorias_traducciones ct_es
            ON ct_es.categoria_id = c.id AND ct_es.idioma_codigo = 'es'
        LEFT JOIN productos_traducciones pt_req
            ON pt_req.producto_id = p.id AND pt_req.idioma_codigo = :lang_prod
        LEFT JOIN productos_traducciones pt_es
            ON pt_es.producto_id = p.id AND pt_es.idioma_codigo = 'es'
        WHERE p.activo = 1
          AND p.stock > 0
    ";

    $params = [
        ':lang_cat' => $lang,
        ':lang_prod' => $lang,
    ];

    if ($categoriaFiltro !== '' && strtolower($categoriaFiltro) !== 'all' && strtolower($categoriaFiltro) !== 'todas') {
        $sql .= " AND (LOWER(c.codigo) = LOWER(:cat_code) OR LOWER(COALESCE(ct_req.nombre, ct_es.nombre)) = LOWER(:cat_name)) ";
        $params[':cat_code'] = $categoriaFiltro;
        $params[':cat_name'] = $categoriaFiltro;
    }

    if ($queryFiltro !== '') {
        $sql .= " AND (
            COALESCE(pt_req.nombre, pt_es.nombre) LIKE :q_name
            OR COALESCE(pt_req.descripcion, pt_es.descripcion) LIKE :q_desc
        ) ";
        $like = '%' . $queryFiltro . '%';
        $params[':q_name'] = $like;
        $params[':q_desc'] = $like;
    }

    $sql .= " ORDER BY p.id ASC ";

    $stmt = $pdo->prepare($sql);
    $stmt->execute($params);
    $rows = $stmt->fetchAll();

    $productos = array_map(static function (array $r): array {
        return [
            'id' => (int) $r['id'],
            'categoria_codigo' => $r['categoria_codigo'],
            'categoria' => $r['categoria'],
            'nombre' => $r['nombre'],
            'descripcion' => $r['descripcion'],
            'precio' => (float) $r['precio'],
            'stock' => (int) $r['stock'],
            'imagen_url' => $r['imagen_url'],
        ];
    }, $rows);

    $catStmt = $pdo->prepare(
        "SELECT c.codigo, COALESCE(ct_req.nombre, ct_es.nombre) AS nombre
         FROM categorias c
         LEFT JOIN categorias_traducciones ct_req
            ON ct_req.categoria_id = c.id AND ct_req.idioma_codigo = :lang
         LEFT JOIN categorias_traducciones ct_es
            ON ct_es.categoria_id = c.id AND ct_es.idioma_codigo = 'es'
         ORDER BY c.id ASC"
    );
    $catStmt->execute([':lang' => $lang]);
    $categorias = $catStmt->fetchAll();

    sendJson(200, [
        'estado' => 'ok',
        'idioma' => $lang,
        'productos' => $productos,
        'categorias' => $categorias,
    ]);
} catch (Throwable $e) {
    sendJson(500, [
        'estado' => 'error',
        'mensaje' => 'Error al consultar el catálogo de productos.',
    ]);
}
