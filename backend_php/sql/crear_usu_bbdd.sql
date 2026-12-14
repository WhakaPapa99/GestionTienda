-- ============================================================================
-- Creación del usuario técnico de Base de Datos: usu_bbdd
-- Ejecutar en phpMyAdmin (como root) después de importar freshmarket_db.sql
-- ============================================================================

CREATE USER IF NOT EXISTS 'usu_bbdd'@'localhost' IDENTIFIED BY 'PassBbdd2026!';
CREATE USER IF NOT EXISTS 'usu_bbdd'@'127.0.0.1' IDENTIFIED BY 'PassBbdd2026!';

-- Mínimo privilegio: solo operaciones DML sobre freshmarket_db
GRANT SELECT, INSERT, UPDATE, DELETE ON freshmarket_db.* TO 'usu_bbdd'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON freshmarket_db.* TO 'usu_bbdd'@'127.0.0.1';

FLUSH PRIVILEGES;
