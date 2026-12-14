<?php
declare(strict_types=1);
header('Content-Type: text/html; charset=UTF-8');
?>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>FreshMarket - Panel de Prueba Web Server vs App Server</title>
    <style>
        body { font-family: system-ui, sans-serif; max-width: 820px; margin: 2rem auto; padding: 0 1rem; color: #1f2937; }
        .card { border: 1px solid #d1d5db; border-radius: 8px; padding: 1rem 1.25rem; margin-bottom: 1rem; background: #f9fafb; }
        button { padding: 0.55rem 1rem; border: none; border-radius: 6px; cursor: pointer; font-weight: 600; margin-right: 0.5rem; }
        .btn-ok { background: #15803d; color: #fff; }
        .btn-block { background: #b91c1c; color: #fff; }
        pre { background: #111827; color: #f3f4f6; padding: 1rem; border-radius: 6px; overflow-x: auto; font-size: 0.85rem; }
    </style>
</head>
<body>
    <h1>FreshMarket — Prueba de Arquitectura (Web Server vs App Server)</h1>
    <div class="card">
        <p><strong>Flujo permitido:</strong> App / Navegador (<code>usu_mvl</code>) → <strong>Web Server (:80)</strong> → <strong>App Server (:8080, <code>usu_api</code>)</strong> → <strong>MySQL (:3307, <code>usu_bbdd</code>)</strong>.</p>
        <button class="btn-ok" onclick="testViaWebServer('es')">1. Login + Catálogo vía Web Server (ES)</button>
        <button class="btn-ok" onclick="testViaWebServer('en')">2. Login + Catálogo vía Web Server (EN)</button>
        <button class="btn-block" onclick="testDirectAppServer()">3. Intentar acceso directo a App Server (:8080)</button>
    </div>
    <pre id="out">Pulsa un botón para probar la arquitectura...</pre>

    <script>
        const out = document.getElementById('out');

        async function testViaWebServer(lang) {
            out.textContent = 'Autenticando usu_mvl en Web Server...';
            try {
                const loginRes = await fetch('/freshmarket_web/login.php', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ username: 'usu_mvl', password: '1234' })
                });
                const loginData = await loginRes.json();
                if (!loginRes.ok) {
                    out.textContent = 'Error login: ' + JSON.stringify(loginData, null, 2);
                    return;
                }

                const prodRes = await fetch('/freshmarket_web/productos.php?lang=' + lang, {
                    headers: { 'Authorization': 'Bearer ' + loginData.token }
                });
                const prodData = await prodRes.json();
                out.textContent = 'HTTP ' + prodRes.status + ' (Vía Web Server, idioma=' + lang + ')\n' + JSON.stringify(prodData, null, 2);
            } catch (err) {
                out.textContent = 'Error: ' + err.message;
            }
        }

        async function testDirectAppServer() {
            out.textContent = 'Intentando conectar directamente a http://127.0.0.1:8080/productos.php ...';
            try {
                const res = await fetch('http://127.0.0.1:8080/productos.php');
                const txt = await res.text();
                out.textContent = 'HTTP ' + res.status + '\n' + txt;
            } catch (err) {
                out.textContent = 'BLOQUEADO (CORS / Acceso directo denegado al App Server desde navegador):\n' + err.message;
            }
        }
    </script>
</body>
</html>
