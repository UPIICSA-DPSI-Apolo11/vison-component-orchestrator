-- ======================================================
-- SCRIPT DE MIGRACIONES PARA LIMBO
-- Sistema de Orquestación de Componentes
-- ======================================================

-- ======================================================
-- TABLA: Historial_Asignaciones (NUEVA)
-- Propósito: Rastrear todas las asignaciones para auditoría
-- ======================================================

CREATE TABLE IF NOT EXISTS Historial_Asignaciones (
  ID_Historial INT PRIMARY KEY AUTO_INCREMENT,
  ID_Paciente INT NOT NULL,
  ID_Usuario_Asignado INT,
  Tipo_Asignacion VARCHAR(50) NOT NULL COMMENT 'OPTOMETRISTA|ASESOR|TECNICO|ORDEN_TALLER',
  Estado_Asignacion VARCHAR(20) NOT NULL DEFAULT 'ACTIVA' COMMENT 'ACTIVA|COMPLETADA|CANCELADA',
  Fecha_Asignacion DATETIME NOT NULL,
  Fecha_Finalizacion DATETIME,
  Rol_Usuario VARCHAR(50) COMMENT 'OPTOMETRISTA|ASESOR_VENTAS|TECNICO_TALLER',
  Motivo TEXT,
  Notas TEXT,
  Creado_Por VARCHAR(100),
  Fecha_Creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  Modificado_Por VARCHAR(100),
  Fecha_Modificacion TIMESTAMP NULL,
  
  KEY idx_id_paciente (ID_Paciente),
  KEY idx_id_usuario_asignado (ID_Usuario_Asignado),
  KEY idx_tipo_asignacion (Tipo_Asignacion),
  KEY idx_estado_asignacion (Estado_Asignacion),
  KEY idx_fecha_asignacion (Fecha_Asignacion),
  KEY idx_rol_usuario (Rol_Usuario)
);

-- ======================================================
-- VERIFICAR/ACTUALIZAR: Estado_Usuario (YA DEBE EXISTIR)
-- Si falta, crear la tabla
-- ======================================================

CREATE TABLE IF NOT EXISTS Estado_Usuario (
  ID_Estado_Usuario INT PRIMARY KEY AUTO_INCREMENT,
  ID_Sujeto INT NOT NULL UNIQUE,
  Estado VARCHAR(20) NOT NULL DEFAULT 'DISPONIBLE' COMMENT 'DISPONIBLE|OCUPADO|FUERA',
  Fecha_Actualizacion DATETIME DEFAULT CURRENT_TIMESTAMP,
  
  KEY idx_id_sujeto (ID_Sujeto),
  KEY idx_estado (Estado)
);

-- ======================================================
-- ÍNDICES ADICIONALES PARA RENDIMIENTO
-- ======================================================

CREATE INDEX IF NOT EXISTS idx_historial_paciente_tipo 
ON Historial_Asignaciones(ID_Paciente, Tipo_Asignacion);

CREATE INDEX IF NOT EXISTS idx_historial_usuario_estado 
ON Historial_Asignaciones(ID_Usuario_Asignado, Estado_Asignacion);

CREATE INDEX IF NOT EXISTS idx_estado_usuario_estado 
ON Estado_Usuario(Estado);

-- ======================================================
-- DATOS INICIALES (Opcional)
-- Catálogos para LIMBO
-- ======================================================

-- Insertar roles si no existen (en tabla Cat_Roles)
INSERT IGNORE INTO Cat_Roles (Nombre_Rol, Descripcion, Creado_Por, Fecha_Creacion)
VALUES 
('LIMBO_ADMIN', 'Administrador del sistema de orquestación', 'SYSTEM', NOW()),
('OPTOMETRISTA', 'Profesional que realiza exámenes oftalmológicos', 'SYSTEM', NOW()),
('ASESOR_VENTAS', 'Asesor que realiza ventas y atención al cliente', 'SYSTEM', NOW()),
('TECNICO_TALLER', 'Técnico que fabrica y moldea lentes', 'SYSTEM', NOW());

-- Insertar estados si no existen (en tabla Cat_Estatus)
INSERT IGNORE INTO Cat_Estatus (Nombre, Modulo, Creado_Por, Fecha_Creacion)
VALUES 
('ACTIVO', 'General', 'SYSTEM', NOW()),
('INACTIVO', 'General', 'SYSTEM', NOW()),
('DISPONIBLE', 'Estado_Usuario', 'SYSTEM', NOW()),
('OCUPADO', 'Estado_Usuario', 'SYSTEM', NOW()),
('FUERA', 'Estado_Usuario', 'SYSTEM', NOW()),
('ACTIVA', 'Asignaciones', 'SYSTEM', NOW()),
('COMPLETADA', 'Asignaciones', 'SYSTEM', NOW()),
('CANCELADA', 'Asignaciones', 'SYSTEM', NOW());

-- ======================================================
-- VISTA: Historial_Asignaciones_Detallado (Opcional)
-- Para reportes
-- ======================================================

CREATE OR REPLACE VIEW Historial_Asignaciones_Detallado AS
SELECT 
  h.ID_Historial,
  h.ID_Paciente,
  p.Nombre AS Paciente_Nombre,
  p.Apellido_Paterno AS Paciente_Apellido,
  h.ID_Usuario_Asignado,
  u.Nombre AS Usuario_Nombre,
  u.Apellido_Paterno AS Usuario_Apellido,
  h.Tipo_Asignacion,
  h.Estado_Asignacion,
  h.Rol_Usuario,
  h.Fecha_Asignacion,
  h.Fecha_Finalizacion,
  DATEDIFF(h.Fecha_Finalizacion, h.Fecha_Asignacion) AS Dias_Asignacion,
  h.Motivo,
  h.Creado_Por,
  h.Fecha_Creacion
FROM Historial_Asignaciones h
LEFT JOIN Sujeto p ON h.ID_Paciente = p.ID_Sujeto
LEFT JOIN Sujeto u ON h.ID_Usuario_Asignado = u.ID_Sujeto;

-- ======================================================
-- PROCEDIMIENTO ALMACENADO: Obtener Disponibles (Opcional)
-- ======================================================

DELIMITER $$

CREATE PROCEDURE IF NOT EXISTS sp_ObtenerDisponibles(
  IN p_Rol VARCHAR(50)
)
BEGIN
  SELECT 
    s.ID_Sujeto,
    s.Nombre,
    s.Apellido_Paterno,
    s.Apellido_Materno,
    eu.Estado,
    pl.ID_Rol,
    cr.Nombre_Rol,
    pl.Matricula
  FROM Estado_Usuario eu
  INNER JOIN Sujeto s ON eu.ID_Sujeto = s.ID_Sujeto
  INNER JOIN Perfil_Laboral pl ON s.ID_Sujeto = pl.ID_Sujeto
  INNER JOIN Cat_Roles cr ON pl.ID_Rol = cr.ID_Rol
  WHERE eu.Estado = 'DISPONIBLE'
    AND cr.Nombre_Rol = p_Rol
  ORDER BY s.Nombre;
END$$

DELIMITER ;

-- ======================================================
-- PROCEDIMIENTO ALMACENADO: Registrar Asignación
-- ======================================================

DELIMITER $$

CREATE PROCEDURE IF NOT EXISTS sp_RegistrarAsignacion(
  IN p_ID_Paciente INT,
  IN p_ID_Usuario INT,
  IN p_Tipo_Asignacion VARCHAR(50),
  IN p_Rol_Usuario VARCHAR(50),
  IN p_Motivo TEXT,
  IN p_Creado_Por VARCHAR(100)
)
BEGIN
  INSERT INTO Historial_Asignaciones (
    ID_Paciente,
    ID_Usuario_Asignado,
    Tipo_Asignacion,
    Estado_Asignacion,
    Fecha_Asignacion,
    Rol_Usuario,
    Motivo,
    Creado_Por,
    Fecha_Creacion
  ) VALUES (
    p_ID_Paciente,
    p_ID_Usuario,
    p_Tipo_Asignacion,
    'ACTIVA',
    NOW(),
    p_Rol_Usuario,
    p_Motivo,
    p_Creado_Por,
    NOW()
  );
END$$

DELIMITER ;

-- ======================================================
-- SCRIPT COMPLETADO
-- Nueva tabla creada: Historial_Asignaciones
-- Vistas creadas: Historial_Asignaciones_Detallado
-- Procedimientos: sp_ObtenerDisponibles, sp_RegistrarAsignacion
-- ======================================================

COMMIT;
