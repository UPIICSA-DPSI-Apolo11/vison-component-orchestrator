# 📋 Vision Optometry Service - Especificaciones de Cambios LIMBO

**Fecha:** Mayo 26, 2026  
**Versión:** 1.0  
**Estado:** Cambios requeridos para integración con LIMBO

---

## 🔄 Cambios en Base de Datos

### Tabla `Examen` - MODIFICADA

**Campo NUEVO agregado:**
```sql
Especificaciones_Lentes JSON COMMENT 'Datos técnicos requeridos para fabricación de lentes'
```

**Ubicación en tabla:**
```sql
CREATE TABLE Examen (
  IDExamen INT PRIMARY KEY AUTO_INCREMENT,
  ID_Sujeto INT NOT NULL,
  ID_Usuario_Captura INT NOT NULL,
  ID_Sucursal INT NOT NULL,
  ID_Asignacion INT,
  Tipo_Examen VARCHAR(50),
  Fecha DATETIME NOT NULL,
  Resultados JSON NOT NULL,
  Especificaciones_Lentes JSON,          ← NUEVO CAMPO
  Creado_Por VARCHAR(100),
  Fecha_Creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  Modificado_Por VARCHAR(100),
  Fecha_Modificacion TIMESTAMP NULL,
  ...
);
```

### Tabla `Solicitud_Fabricacion` - ELIMINADA

Esta tabla ya no existe. Las especificaciones ahora se guardan en `Examen.Especificaciones_Lentes`

---

## 💻 Cambios en Código Java

### 1. Entidad `Examen.java` - MODIFICAR

**Agregar nuevo campo:**

```java
@Entity
@Table(name = "Examen")
public class Examen {
    
    // ... campos existentes ...
    
    @Column(name = "Resultados", columnDefinition = "json")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> resultados;
    
    // ✅ NUEVO CAMPO A AGREGAR
    @Column(name = "Especificaciones_Lentes", columnDefinition = "json")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> especificacionesLentes;
    
    // ... resto del código ...
    
    // ✅ AGREGAR GETTER Y SETTER
    public Map<String, Object> getEspecificacionesLentes() {
        return especificacionesLentes;
    }
    
    public void setEspecificacionesLentes(Map<String, Object> especificacionesLentes) {
        this.especificacionesLentes = especificacionesLentes;
    }
}
```

---

### 2. DTO `ExamenResponseDTO.java` - MODIFICAR

**Agregar nuevo campo:**

```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamenResponseDTO {
    
    private Long idExamen;
    private Long idPaciente;
    private String tipoPaciente;
    private String tipoExamen;
    private LocalDateTime fecha;
    
    // Campo existente
    private Map<String, Object> resultados;
    
    // ✅ NUEVO CAMPO A AGREGAR
    private Map<String, Object> especificacionesLentes;
    
    private LocalDateTime fechaCreacion;
}
```

---

### 3. DTO `ExamenRequestDTO.java` - MODIFICAR

**Agregar nuevo campo:**

```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamenRequestDTO {
    
    private Long idPaciente;
    private Long idSucursal;
    private Long idAsignacion;
    private String tipoExamen;
    
    // Campo existente
    private Map<String, Object> resultados;
    
    // ✅ NUEVO CAMPO A AGREGAR
    private Map<String, Object> especificacionesLentes;
    
    private String creadoPor;
}
```

---

### 4. Servicio `OptometristaConsultaService.java` - MODIFICAR

**En el método que crea/guarda examen:**

```java
@Service
public class OptometristaConsultaService {
    
    // ... código existente ...
    
    public ExamenResponseDTO crearExamen(ExamenRequestDTO request) {
        
        // ... código existente ...
        
        Examen examen = Examen.builder()
            .paciente(paciente)
            .usuarioCaptura(usuarioCaptura)
            .idSucursal(request.getIdSucursal())
            .asignacion(asignacion)
            .tipoExamen(request.getTipoExamen())
            .fecha(LocalDateTime.now())
            .resultados(request.getResultados())
            
            // ✅ NUEVA LÍNEA A AGREGAR
            .especificacionesLentes(request.getEspecificacionesLentes())
            
            .creadoPor(request.getCreedoPor())
            .fechaCreacion(LocalDateTime.now())
            .build();
        
        examen = examenRepository.save(examen);
        
        return convertToDTO(examen);
    }
    
    // ✅ ACTUALIZAR MÉTODO DE CONVERSIÓN
    private ExamenResponseDTO convertToDTO(Examen examen) {
        return ExamenResponseDTO.builder()
            .idExamen(examen.getIdExamen())
            .idPaciente(examen.getPaciente().getIdSujeto())
            .tipoExamen(examen.getTipoExamen())
            .fecha(examen.getFecha())
            .resultados(examen.getResultados())
            .especificacionesLentes(examen.getEspecificacionesLentes())  // ← NUEVO
            .fechaCreacion(examen.getFechaCreacion())
            .build();
    }
}
```

---

### 5. Endpoint para LIMBO - NUEVO

**En `OptometryLimboService`:**

```java
/**
 * Obtener especificaciones de lentes del examen
 * Usado por Vision Sales Service para mostrar al asesor
 */
public Map<String, Object> obtenerEspecificacionesLentes(Long idExamen) {
    return examenRepository.findById(idExamen)
        .map(Examen::getEspecificacionesLentes)
        .orElse(new HashMap<>());
}
```

---

### 6. Endpoint REST - NUEVO

**Agregar a `OptometryLimboController`:**

```java
/**
 * GET /api/limbo/examen-especificaciones/{idExamen}
 * Obtener especificaciones de lentes para el asesor
 */
@GetMapping("/examen-especificaciones/{idExamen}")
public ResponseEntity<?> obtenerEspecificaciones(
        @PathVariable Long idExamen) {
    try {
        log.info("Obteniendo especificaciones para examen: {}", idExamen);
        
        Map<String, Object> especificaciones = 
            optometryLimboService.obtenerEspecificacionesLentes(idExamen);
        
        Map<String, Object> response = new HashMap<>();
        response.put("exito", true);
        response.put("idExamen", idExamen);
        response.put("especificacionesLentes", especificaciones);
        
        return ResponseEntity.ok(response);
    } catch (Exception e) {
        log.error("Error al obtener especificaciones", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(crearErrorResponse("Error: " + e.getMessage()));
    }
}
```

---

## 📊 Estructura de JSON - `Especificaciones_Lentes`

**Ejemplo de estructura esperada:**

```json
{
  "material": "Policarbonato",
  "tipo_lente": "BIFOCAL",
  "esfera_od": -2.5,
  "cilindro_od": -0.75,
  "eje_od": 180,
  "esfera_oi": -2.0,
  "cilindro_oi": -0.50,
  "eje_oi": 175,
  "distancia_pupilar": 64,
  "altura_bifocal": 22,
  "tratamientos": ["antirreflejante", "protección_uv"],
  "color": "TRANSPARENTE",
  "urgencia": "NORMAL",
  "notas": "Paciente miope con astigmatismo leve"
}
```

---

## 🔗 Integración con LIMBO

### Flujo 2: Cuando Optometrista Finaliza Examen

1. ✅ Optometrista guarda examen CON `Especificaciones_Lentes`
2. ✅ LIMBO recibe `ConsultaFinalizadaRequestDTO`
3. ✅ LIMBO busca asesor disponible
4. ✅ Sales Service consulta especificaciones a Optometry Service
5. ✅ Asesor ve especificaciones en su panel

---

## 📋 Checklist de Cambios

- [ ] Actualizar entidad `Examen.java` con nuevo campo
- [ ] Actualizar `ExamenRequestDTO.java`
- [ ] Actualizar `ExamenResponseDTO.java`
- [ ] Modificar método en `OptometristaConsultaService.java`
- [ ] Agregar método en `OptometryLimboService.java`
- [ ] Agregar endpoint en `OptometryLimboController.java`
- [ ] Actualizar `application.yaml` si es necesario
- [ ] Ejecutar migraciones de BD
- [ ] Compilar y probar

---

## 🔧 Migraciones de Base de Datos

**Para servicios que YA tienen tabla Examen, ejecutar:**

```sql
-- Agregar columna si no existe
ALTER TABLE Examen 
ADD COLUMN Especificaciones_Lentes JSON 
COMMENT 'Datos técnicos requeridos para fabricación de lentes' 
AFTER Resultados;

-- Agregar índice si lo deseas (opcional)
CREATE INDEX idx_examen_especificaciones 
ON Examen(ID_Asignacion);
```

---

## 📝 Notas Importantes

1. **Compatibilidad Backwards:** El campo es OPCIONAL (puede ser NULL)
2. **Formato:** JSON flexible - ajusta estructura según necesites
3. **LIMBO:** No accede directamente a este campo, solo coordina
4. **Sales Service:** Consultará este endpoint cuando lo necesite

---

**Próximo:** Vision Sales Service debe agregar consulta a este endpoint
