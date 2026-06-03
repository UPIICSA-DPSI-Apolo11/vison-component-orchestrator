# 🔄 LIMBO - Adaptación al Schema SIGCAO Definitivo

**Fecha:** Mayo 26, 2026  
**Versión:** 2.0 - Adaptada a Schema Definitivo  
**Estado:** Análisis de Compatibilidad ✅

---

## 📊 Comparativa: Schema Anterior vs Schema Nuevo

### Schema Anterior (Nuestro Diseño)
```
Historial_Asignaciones (tabla única para TODO)
├── ID_Paciente
├── ID_Usuario_Asignado
├── Tipo_Asignacion: OPTOMETRISTA|ASESOR|TECNICO|ORDEN_TALLER
├── Estado_Asignacion: ACTIVA|COMPLETADA|CANCELADA
└── Auditoria: creado_por, fechas, etc.

Estado_Usuario (estado de disponibilidad)
├── ID_Sujeto
└── Estado: DISPONIBLE|OCUPADO|FUERA
```

### Schema Nuevo SIGCAO (Definitivo)
```
Asignacion_Paciente (específica para optometrista)
├── ID_Paciente
├── ID_Optometrista
├── Estado_Asignacion: ACTIVA|COMPLETADA|CANCELADA
└── Auditoria: creado_por, fechas, etc.

Estado_Usuario (estado de disponibilidad) ✅ IGUAL
├── ID_Sujeto
└── Estado: DISPONIBLE|OCUPADO|FUERA

Examen (ahora tiene Especificaciones_Lentes)
├── ID_Asignacion → Asignacion_Paciente.ID_Asignacion
├── Especificaciones_Lentes JSON ✅ YA ESTÁ
└── ...

Orden_Trabajo (vinculada a Examen)
├── ID_Examen → acceso a especificaciones
├── ID_Venta → vinculación a venta
└── ID_Tecnico
```

---

## ✅ Lo que FUNCIONA sin cambios

### 1. **Estado_Usuario**
✅ **IDÉNTICA** en ambos schemas
```java
// En LIMBO sigue funcionando igual
Estado_Usuario eu = estadoUsuarioRepository
    .findByIdSujeto(idOptometrista);
eu.setEstado("OCUPADO"); // OPTOMETRISTA ahora OCUPADO
estadoUsuarioRepository.save(eu);
```

### 2. **Especificaciones_Lentes JSON en Examen**
✅ **IDÉNTICA** en ambos schemas
```java
// En Optometry Service, sigue igual
Examen examen = new Examen();
examen.setEspecificacionesLentes(specs); // JSON
examenRepository.save(examen);

// En Sales/Workshop Service, consulta igual
String url = "http://localhost:8001/api/limbo/examen-especificaciones/{id}";
Map<String, Object> specs = restTemplate.getForObject(url, Map.class);
```

### 3. **Orden_Trabajo con ID_Examen**
✅ **YA ESTÁ** en el schema nuevo
```sql
Orden_Trabajo (
  ...
  ID_Examen INT NOT NULL,
  ID_Tecnico INT,
  ...
  FOREIGN KEY (ID_Examen) REFERENCES Examen(IDExamen)
)
```

---

## 🔄 Lo que CAMBIA en LIMBO

### Cambio Importante: Usar `Asignacion_Paciente` para Flujo 1

#### ANTES (Nuestro Diseño)
```java
// LIMBO guardaba en Historial_Asignaciones
Historial_Asignacion hist = new Historial_Asignacion();
hist.setIdPaciente(paciente);
hist.setIdUsuarioAsignado(optometrista);
hist.setTipoAsignacion("OPTOMETRISTA");
hist.setEstadoAsignacion("ACTIVA");
historialRepository.save(hist);
```

#### AHORA (Schema Nuevo)
```java
// LIMBO debe guardar TAMBIÉN en Asignacion_Paciente
Asignacion_Paciente asignacion = new Asignacion_Paciente();
asignacion.setIdPaciente(paciente);
asignacion.setIdOptometrista(optometrista);
asignacion.setEstadoAsignacion("ACTIVA");
asignacionRepository.save(asignacion);

// Luego guardar en Historial_Asignaciones para auditoría
Historial_Asignacion hist = new Historial_Asignacion();
hist.setIdPaciente(paciente);
hist.setIdUsuarioAsignado(optometrista);
hist.setTipoAsignacion("OPTOMETRISTA");
hist.setIdAsignacion(asignacion.getId()); // NUEVA: referencia cruzada
hist.setEstadoAsignacion("ACTIVA");
historialRepository.save(hist);
```

### ¿Por qué dos tablas?

| Aspecto | Asignacion_Paciente | Historial_Asignaciones |
|--------|---------------------|----------------------|
| **Propósito** | Registro ACTUAL de asignación | AUDITORÍA completa |
| **Scope** | Solo optometrista | Todas: optometrista + asesor + técnico |
| **Uso en Examen** | `Examen.ID_Asignacion` referencia aquí | Solo para logs |
| **Quién consulta** | Servicios externos | Reportes/auditoría |

---

## 🔀 Flujos Completos con Schema Nuevo

### FLUJO 1: Asignar Optometrista

```
INPUT: AsignarOptometristaRequestDTO
  - idPaciente
  - nombrePaciente
  - ...

STEP 1: Crear Asignacion_Paciente
┌─────────────────────────────────────┐
│ INSERT INTO Asignacion_Paciente      │
│ (ID_Paciente, ID_Optometrista,      │
│  Estado_Asignacion, Fecha_Asignacion) │
│ VALUES (...)                         │
└────────────┬────────────────────────┘
             │ RETORNA: id_asignacion
             ▼

STEP 2: Actualizar Estado_Usuario
┌─────────────────────────────────────┐
│ UPDATE Estado_Usuario                │
│ SET Estado = 'OCUPADO'               │
│ WHERE ID_Sujeto = optometrista_id    │
└────────────┬────────────────────────┘
             │
             ▼

STEP 3: Registrar en Historial (Auditoría)
┌─────────────────────────────────────┐
│ INSERT INTO Historial_Asignaciones   │
│ (ID_Paciente, ID_Usuario_Asignado,  │
│  Tipo_Asignacion, Estado,            │
│  ID_Asignacion)  ← NUEVA REFERENCIA  │
└────────────┬────────────────────────┘
             │
             ▼

STEP 4: Llamar OptometryClient
┌─────────────────────────────────────┐
│ POST http://8001/api/optometrista/   │
│      asignar-optometrista            │
│ Body: asignarRequest                 │
└────────────┬────────────────────────┘
             │ Si OK
             ▼

RESPONSE: AsignarOptometristaResponseDTO
  - idAsignacion (de Asignacion_Paciente)
  - idOptometrista
  - exito: true
```

### FLUJO 2: Procesar Consulta Finalizada

```
INPUT: ConsultaFinalizadaRequestDTO
  - idExamen
  - idPaciente
  - resultados
  - especificacionesLentes (JSON)

STEP 1: Obtener Asignacion_Paciente
┌─────────────────────────────────────┐
│ SELECT * FROM Asignacion_Paciente    │
│ WHERE ID_Paciente = idPaciente       │
│   AND Estado = 'ACTIVA'              │
└────────────┬────────────────────────┘
             │ RETORNA: asignacion
             ▼

STEP 2: Actualizar Estado Asignación
┌─────────────────────────────────────┐
│ UPDATE Asignacion_Paciente           │
│ SET Estado_Asignacion = 'COMPLETADA' │
│ WHERE ID_Asignacion = asignacion.id  │
└────────────┬────────────────────────┘
             │
             ▼

STEP 3: Actualizar Estado_Usuario (Optometrista)
┌─────────────────────────────────────┐
│ UPDATE Estado_Usuario                │
│ SET Estado = 'DISPONIBLE'            │
│ WHERE ID_Sujeto = optometrista_id    │
└────────────┬────────────────────────┘
             │
             ▼

STEP 4: Registrar en Historial
┌─────────────────────────────────────┐
│ INSERT INTO Historial_Asignaciones   │
│ (ID_Paciente, ID_Usuario_Asignado,  │
│  Tipo_Asignacion: 'ASESOR',          │
│  Estado: 'ACTIVA')                   │
└────────────┬────────────────────────┘
             │
             ▼

STEP 5: Llamar SalesClient
┌─────────────────────────────────────┐
│ POST http://8002/api/limbo/          │
│     asignar-asesor                   │
│ Body: {idPaciente, ...}              │
└────────────┬────────────────────────┘
             │ Si OK, asesor asignado
             ▼

RESPONSE: AsignarAsesorResponseDTO
  - idAsignacion (nueva para ASESOR)
  - idAsesor
  - exito: true
```

### FLUJO 3: Procesar Venta Finalizada

```
INPUT: VentaFinalizadaRequestDTO
  - idVenta
  - idPaciente
  - idAsesor

STEP 1: Obtener Historial de ASESOR
┌─────────────────────────────────────┐
│ SELECT * FROM Historial_Asignaciones │
│ WHERE ID_Paciente = idPaciente       │
│   AND Tipo_Asignacion = 'ASESOR'     │
│   AND Estado = 'ACTIVA'              │
└────────────┬────────────────────────┘
             │ RETORNA: historial_asesor
             ▼

STEP 2: Marcar Asesor como COMPLETADO
┌─────────────────────────────────────┐
│ UPDATE Historial_Asignaciones        │
│ SET Estado = 'COMPLETADA'            │
│ WHERE ID_Historial = historial_id    │
└────────────┬────────────────────────┘
             │
             ▼

STEP 3: Actualizar Estado_Usuario
┌─────────────────────────────────────┐
│ UPDATE Estado_Usuario                │
│ SET Estado = 'DISPONIBLE'            │
│ WHERE ID_Sujeto = asesor_id          │
└────────────┬────────────────────────┘
             │
             ▼

STEP 4: Obtener Examen (para ID_Examen)
┌─────────────────────────────────────┐
│ SELECT * FROM Examen                 │
│ WHERE ID_Sujeto = idPaciente         │
│   AND ID_Asignacion = asignacion_opt │
│ ORDER BY Fecha DESC LIMIT 1          │
└────────────┬────────────────────────┘
             │ RETORNA: examen (con ID_Examen)
             ▼

STEP 5: Crear Orden_Trabajo
┌─────────────────────────────────────┐
│ INSERT INTO Orden_Trabajo            │
│ (ID_Venta, ID_Examen, Estado_Taller)│
│ VALUES (idVenta, examen.idExamen,    │
│         'PENDIENTE')                 │
└────────────┬────────────────────────┘
             │ RETORNA: id_orden
             ▼

STEP 6: Registrar en Historial (TÉCNICO)
┌─────────────────────────────────────┐
│ INSERT INTO Historial_Asignaciones   │
│ (ID_Paciente, Tipo_Asignacion:       │
│  'TECNICO', Estado: 'ACTIVA')        │
└────────────┬────────────────────────┘
             │
             ▼

STEP 7: Llamar WorkshopClient
┌─────────────────────────────────────┐
│ POST http://8003/api/limbo/          │
│     asignar-orden-taller             │
│ Body: {idOrden, idExamen, ...}       │
└────────────┬────────────────────────┘
             │ Si OK, orden asignada
             ▼

RESPONSE: AsignarOrdenTallerResponseDTO
  - idOrden
  - totalTecnicos
  - exito: true
```

---

## 🗄️ Cambios en Repositorios LIMBO

### Nueva Interface Necesaria

```java
package upiicsa.dev.ServicioLimbo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import upiicsa.dev.ServicioLimbo.entity.AsignacionPaciente;
import java.util.Optional;

public interface AsignacionPacienteRepository 
    extends JpaRepository<AsignacionPaciente, Long> {
    
    @Query("SELECT a FROM AsignacionPaciente a " +
           "WHERE a.idPaciente = :idPaciente " +
           "AND a.estadoAsignacion = 'ACTIVA' " +
           "ORDER BY a.fechaAsignacion DESC")
    Optional<AsignacionPaciente> findActivaPorPaciente(
        @Param("idPaciente") Long idPaciente
    );
    
    @Query("SELECT a FROM AsignacionPaciente a " +
           "WHERE a.idOptometrista = :idOptometrista " +
           "AND a.estadoAsignacion = 'ACTIVA'")
    Integer countActivasPorOptometrista(
        @Param("idOptometrista") Long idOptometrista
    );
}
```

### Nueva Entidad Necesaria

```java
package upiicsa.dev.ServicioLimbo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Asignacion_Paciente")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AsignacionPaciente {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_Asignacion")
    private Long id;
    
    @Column(name = "ID_Paciente", nullable = false)
    private Long idPaciente;
    
    @Column(name = "ID_Optometrista", nullable = false)
    private Long idOptometrista;
    
    @Column(name = "Estado_Asignacion", nullable = false)
    private String estadoAsignacion; // ACTIVA|COMPLETADA|CANCELADA
    
    @Column(name = "Fecha_Asignacion", nullable = false)
    private LocalDateTime fechaAsignacion;
    
    @Column(name = "Fecha_Fin")
    private LocalDateTime fechaFin;
    
    @Column(name = "Creado_Por")
    private String creadoPor;
    
    @Column(name = "Fecha_Creacion", nullable = false, 
            updatable = false, insertable = false,
            columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime fechaCreacion;
}
```

---

## 📝 Cambios en LimboServiceImpl

### Método: asignarOptometrista()

```java
@Transactional
@Override
public Map<String, Object> asignarOptometrista(
    AsignarOptometristaRequestDTO request) {
    
    try {
        Long idPaciente = request.getIdPaciente();
        Long idOptometrista = request.getIdOptometrista();
        
        // PASO 1: Crear Asignacion_Paciente (NUEVA)
        AsignacionPaciente asignacion = AsignacionPaciente.builder()
            .idPaciente(idPaciente)
            .idOptometrista(idOptometrista)
            .estadoAsignacion("ACTIVA")
            .fechaAsignacion(LocalDateTime.now())
            .creadoPor(request.getCreadoPor())
            .build();
        AsignacionPaciente asignacionGuardada = 
            asignacionPacienteRepository.save(asignacion);
        
        // PASO 2: Actualizar Estado_Usuario
        EstadoUsuario estado = estadoUsuarioRepository
            .findByIdSujeto(idOptometrista)
            .orElse(new EstadoUsuario());
        estado.setIdSujeto(idOptometrista);
        estado.setEstado("OCUPADO");
        estado.setFechaActualizacion(LocalDateTime.now());
        estadoUsuarioRepository.save(estado);
        
        // PASO 3: Registrar en Historial (auditoría)
        HistorialAsignacion historial = HistorialAsignacion.builder()
            .idPaciente(idPaciente)
            .idUsuarioAsignado(idOptometrista)
            .tipoAsignacion("OPTOMETRISTA")
            .estadoAsignacion("ACTIVA")
            .idAsignacion(asignacionGuardada.getId()) // NUEVA: referencia
            .fechaAsignacion(LocalDateTime.now())
            .rolUsuario("OPTOMETRISTA")
            .motivo(request.getMotivo())
            .creadoPor(request.getCreadoPor())
            .build();
        historialAsignacionRepository.save(historial);
        
        // PASO 4: Llamar a Optometry Service
        AsignarOptometristaRequestDTO optRequest = 
            new AsignarOptometristaRequestDTO();
        optRequest.setIdPaciente(idPaciente);
        optRequest.setNombrePaciente(request.getNombrePaciente());
        // ... más campos
        
        AsignarOptometristaResponseDTO optResponse = 
            optometryClient.asignarOptometrista(optRequest);
        
        // RESPUESTA
        return Map.of(
            "exito", optResponse.isExito(),
            "idAsignacion", asignacionGuardada.getId(),
            "idOptometrista", idOptometrista,
            "mensaje", optResponse.getMensaje()
        );
        
    } catch (Exception e) {
        return Map.of(
            "exito", false,
            "mensaje", "Error: " + e.getMessage()
        );
    }
}
```

---

## 🔗 Integración en Optometry Service

### En Examen, la asignación ahora viene de Asignacion_Paciente

```java
@Entity
@Table(name = "Examen")
@Data
public class Examen {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDExamen")
    private Long idExamen;
    
    @Column(name = "ID_Sujeto", nullable = false)
    private Long idSujeto;
    
    @Column(name = "ID_Asignacion")  // ← Referencia a Asignacion_Paciente
    private Long idAsignacion;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "Especificaciones_Lentes", 
            columnDefinition = "json")
    private Map<String, Object> especificacionesLentes;
    
    // ... más campos
}
```

### Al crear Examen, usar idAsignacion de Asignacion_Paciente

```java
// En OptometryLimboServiceImpl
@Override
public ExamenResponseDTO crearExamenConEspecificaciones(
    ExamenRequestDTO request) {
    
    // Obtener asignacion actual del paciente
    Long idAsignacion = obtenerAsignacionActiva(
        request.getIdPaciente()
    );
    
    Examen examen = new Examen();
    examen.setIdSujeto(request.getIdSujeto());
    examen.setIdAsignacion(idAsignacion); // Del request
    examen.setEspecificacionesLentes(
        request.getEspecificacionesLentes()
    );
    
    examenRepository.save(examen);
    return new ExamenResponseDTO(examen);
}
```

---

## 🔄 Tablas que Usa LIMBO Ahora

| Tabla | Operaciones | Propósito |
|-------|-------------|----------|
| **Asignacion_Paciente** | INSERT, UPDATE | Asignación optometrista actual |
| **Historial_Asignaciones** | INSERT, UPDATE | Auditoría COMPLETA |
| **Estado_Usuario** | SELECT, UPDATE | Disponibilidad de personal |
| **Sujeto** | SELECT | Datos de personas |
| **Examen** | SELECT | Obtener especificaciones |
| **Orden_Trabajo** | INSERT | Crear órdenes de taller |
| **Venta_Encabezado** | SELECT | Validar ventas |

---

## ✅ Verificación de Compatibilidad

### LIMBO ↔ SIGCAO Schema

- ✅ Tabla `Asignacion_Paciente` - NUEVA en LIMBO
- ✅ Tabla `Historial_Asignaciones` - LIMBO AGREGA (no está en schema base)
- ✅ Tabla `Estado_Usuario` - YA EXISTE en schema
- ✅ Campo `Especificaciones_Lentes` JSON - YA EXISTE
- ✅ Campo `ID_Examen` en `Orden_Trabajo` - YA EXISTE
- ✅ Campo `ID_Asignacion` en `Examen` - YA EXISTE

### Tablas Requeridas por Schema

```sql
-- LIMBO necesita estas tablas (todas en schema nuevo)
✅ Sujeto
✅ Estado_Usuario
✅ Asignacion_Paciente
✅ Examen (con ID_Asignacion)
✅ Orden_Trabajo (con ID_Examen)
✅ Venta_Encabezado

-- LIMBO agrega (para auditoría)
+ Historial_Asignaciones (CREATE TABLE)
```

---

## 🚀 Pasos para Adaptación

### Paso 1: Actualizar LIMBO (Antes de cambiar servicios)

1. Agregar Entity: `AsignacionPaciente.java`
2. Agregar Repository: `AsignacionPacienteRepository.java`
3. Inyectar en `LimboServiceImpl`
4. Modificar método `asignarOptometrista()` (como se muestra arriba)
5. Compilar y probar

### Paso 2: Ejecutar SQL de Adaptación

```sql
-- Si no existe, crear tabla Historial_Asignaciones
CREATE TABLE IF NOT EXISTS Historial_Asignaciones (
  ID_Historial INT PRIMARY KEY AUTO_INCREMENT,
  ID_Paciente INT NOT NULL,
  ID_Usuario_Asignado INT,
  Tipo_Asignacion VARCHAR(50),
  Estado_Asignacion VARCHAR(20),
  ID_Asignacion INT,  -- ← NUEVA: referencia a Asignacion_Paciente
  Fecha_Asignacion DATETIME,
  Fecha_Finalizacion DATETIME,
  Creado_Por VARCHAR(100),
  Fecha_Creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  
  KEY idx_id_paciente (ID_Paciente),
  KEY idx_tipo_asignacion (Tipo_Asignacion),
  KEY idx_id_asignacion (ID_Asignacion)
);

-- Agregar columna ID_Asignacion si falta
ALTER TABLE Historial_Asignaciones 
ADD COLUMN IF NOT EXISTS ID_Asignacion INT;

ALTER TABLE Historial_Asignaciones 
ADD FOREIGN KEY fk_id_asignacion 
(ID_Asignacion) REFERENCES Asignacion_Paciente(ID_Asignacion);
```

### Paso 3: Actualizar Servicios (Optometry/Sales/Workshop)

**No necesitan cambios grandes**, solo confirmar:
- ✅ Examen tiene `ID_Asignacion`
- ✅ Examen tiene `Especificaciones_Lentes`
- ✅ Orden_Trabajo tiene `ID_Examen`

### Paso 4: Probar Flujos

1. Flujo 1: Asignar optometrista → verifica Asignacion_Paciente e Historial
2. Flujo 2: Consulta finalizada → verifica estado actualizado
3. Flujo 3: Venta finalizada → verifica Orden_Trabajo creada

---

## 📋 Resumen de Cambios

| Componente | Cambio | Impacto |
|-----------|--------|--------|
| **LimboServiceImpl** | Inyectar AsignacionPacienteRepository | MEDIO |
| **LimboServiceImpl.asignarOptometrista()** | Crear AsignacionPaciente + Historial | ALTO |
| **LIMBO Entities** | Agregar AsignacionPaciente.java | NUEVO |
| **LIMBO Repositories** | Agregar AsignacionPacienteRepository | NUEVO |
| **SQL Migrations** | Agregar Historial_Asignaciones si falta | MEDIO |
| **Optometry/Sales/Workshop** | Ninguno (usan Examen ya existente) | NINGUNO |

---

## 🎯 Conclusión

**LIMBO funciona COMPLETAMENTE con el schema SIGCAO definitivo:**

✅ Usa tablas que ya existen (Sujeto, Estado_Usuario, Examen, Orden_Trabajo)
✅ Agrega Historial_Asignaciones para auditoría completa
✅ Se adapta a Asignacion_Paciente como tabla de asignación actual
✅ Mantiene los 3 flujos sin cambios de lógica
✅ Los servicios satélites NO necesitan cambios
✅ Especificaciones_Lentes JSON funciona igual

**Cambios mínimos necesarios en LIMBO:**
- Agregar 1 entidad (`AsignacionPaciente`)
- Agregar 1 repositorio
- Modificar 1 método en `LimboServiceImpl`
- Ejecutar SQL de Historial_Asignaciones

**Tiempo estimado:** 30 minutos para adaptación completa

---

**Status:** ✅ LIMBO Adaptado y Listo para Implementación
