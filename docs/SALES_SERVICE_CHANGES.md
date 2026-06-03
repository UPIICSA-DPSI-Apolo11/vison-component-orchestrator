# 📋 Vision Sales Service - Especificaciones de Cambios LIMBO

**Fecha:** Mayo 26, 2026  
**Versión:** 1.0  
**Estado:** Cambios requeridos para integración con LIMBO

---

## 🔄 Cambios en la Integración

### Lo que CAMBIA

Anteriormente:
- Había tabla `Solicitud_Fabricacion` SEPARADA
- Sales Service creaba registros allí

Ahora:
- Las especificaciones están EN LA TABLA `Examen` (campo JSON)
- Sales Service CONSULTA este campo desde Optometry Service
- **NO crea** registros en tabla separada

---

## 💻 Cambios en Código Java

### 1. DTO `ExamenResumenDTO.java` - CREAR NUEVO

**Este DTO es lo que el Asesor verá:**

```java
package upiicsa.dev.serviciovendedor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamenResumenDTO {
    
    private Long idExamen;
    private Long idPaciente;
    private String tipoExamen;
    private LocalDateTime fecha;
    
    // Lo que el optometrista recomienda (read-only)
    private Map<String, Object> resultados;
    
    // LO MÁS IMPORTANTE: Especificaciones para fabricar
    private Map<String, Object> especificacionesLentes;
    
    private String optometristaAsignado;
    private LocalDateTime fechaCreacion;
}
```

---

### 2. Servicio `SalesLimboService.java` - MODIFICAR

**Agregar método para consultar especificaciones:**

```java
package upiicsa.dev.serviciovendedor.service;

import java.util.Map;

public interface SalesLimboService {
    
    // Métodos existentes
    Map<String, Object> obtenerAsesoresDisponibles();
    Map<String, Object> asignarAsesor(Map<String, Object> request);
    void actualizarEstadoAsesor(Long idAsesor, String estado);
    
    // ✅ NUEVO MÉTODO
    Map<String, Object> obtenerExamenConEspecificaciones(Long idExamen);
}
```

---

### 3. Implementación `SalesLimboServiceImpl.java` - MODIFICAR

**Agregar método que consume Optometry Service:**

```java
package upiicsa.dev.serviciovendedor.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Value;
import upiicsa.dev.serviciovendedor.service.SalesLimboService;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class SalesLimboServiceImpl implements SalesLimboService {

    @Value("${services.optometry.url}")
    private String optometryUrl;
    
    private final RestTemplate restTemplate;
    
    // ... constructor y otros métodos ...
    
    /**
     * ✅ NUEVO MÉTODO
     * Consulta a Optometry Service para obtener especificaciones de lentes
     */
    @Override
    public Map<String, Object> obtenerExamenConEspecificaciones(Long idExamen) {
        try {
            log.info("Consultando especificaciones para examen: {}", idExamen);
            
            // Llamar al endpoint de Optometry Service
            String url = optometryUrl + "/limbo/examen-especificaciones/" + idExamen;
            
            Map<String, Object> response = restTemplate.getForObject(
                url,
                Map.class
            );
            
            log.info("Especificaciones obtenidas exitosamente");
            return response;
            
        } catch (Exception e) {
            log.error("Error al obtener especificaciones del examen", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("exito", false);
            errorResponse.put("mensaje", "Error: " + e.getMessage());
            return errorResponse;
        }
    }
}
```

---

### 4. Endpoint REST en `SalesLimboController.java` - MODIFICAR

**Actualizar método existente y agregar nuevo:**

```java
package upiicsa.dev.serviciovendedor.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import upiicsa.dev.serviciovendedor.service.SalesLimboService;

@Slf4j
@RestController
@RequestMapping("/limbo")
public class SalesLimboController {
    
    private final SalesLimboService salesLimboService;
    
    // ... constructor ...
    
    /**
     * ✅ MÉTODO EXISTENTE - ACTUALIZAR
     * Ahora también consulta especificaciones del examen
     */
    @GetMapping("/examen-paciente/{idPaciente}")
    public ResponseEntity<?> obtenerExamenPaciente(
            @PathVariable Long idPaciente) {
        try {
            log.info("Obteniendo examen del paciente: {}", idPaciente);
            
            // Este método debe consultar a Optometry Service
            // y retornar el examen CON especificaciones
            return ResponseEntity.ok(
                salesLimboService.obtenerExamenConEspecificaciones(idPaciente)
            );
        } catch (Exception e) {
            log.error("Error al obtener examen", e);
            return ResponseEntity.status(500)
                .body(crearErrorResponse("Error: " + e.getMessage()));
        }
    }
    
    /**
     * ✅ NUEVO ENDPOINT
     * Para obtener especificaciones de un examen específico
     */
    @GetMapping("/examen-especificaciones/{idExamen}")
    public ResponseEntity<?> obtenerEspecificacionesExamen(
            @PathVariable Long idExamen) {
        try {
            log.info("Obteniendo especificaciones para examen: {}", idExamen);
            
            Map<String, Object> especificaciones = 
                salesLimboService.obtenerExamenConEspecificaciones(idExamen);
            
            return ResponseEntity.ok(especificaciones);
        } catch (Exception e) {
            log.error("Error al obtener especificaciones", e);
            return ResponseEntity.status(500)
                .body(crearErrorResponse("Error: " + e.getMessage()));
        }
    }
}
```

---

### 5. DTOs para Panel del Asesor - CREAR

**`PacienteParcialDTO.java` - Lo que ve el Asesor:**

```java
package upiicsa.dev.serviciovendedor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PacienteParcialDTO {
    
    private Long idPaciente;
    private String nombrePaciente;
    private String apellidoPaterno;
    private String apellidoMaterno;
    
    // Recomendaciones del optometrista
    private Map<String, Object> recomendacionesOptometrista;
    
    // Especificaciones técnicas para fabricar lentes
    private Map<String, Object> especificacionesLentes;
    
    // Estado
    private String estadoAsignacion;
    private String nombreOptometristaAsignado;
}
```

---

## 📊 Flujo de Datos - READ ONLY

```
┌─────────────────────────────────────────────────────┐
│ 1. Optometrista finaliza examen                    │
│    → Guarda Resultados + Especificaciones_Lentes   │
└──────────────────┬──────────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────────┐
│ 2. LIMBO busca Asesor disponible                    │
│    → Lo asigna al paciente                          │
└──────────────────┬──────────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────────┐
│ 3. Sales Service consulta Optometry Service        │
│    GET /api/limbo/examen-especificaciones/{id}     │
│    → Obtiene datos read-only                       │
└──────────────────┬──────────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────────┐
│ 4. Asesor VE especificaciones en su panel          │
│    (no puede modificar, solo leer)                 │
│    → Termina con el paciente                       │
│    → Envía a taller                                │
└─────────────────────────────────────────────────────┘
```

---

## 🌐 Endpoints que CONSULTA

### A Optometry Service:

```bash
# Obtener especificaciones de un examen
GET /api/limbo/examen-especificaciones/{idExamen}

Response:
{
  "exito": true,
  "idExamen": 1,
  "especificacionesLentes": {
    "material": "Policarbonato",
    "tipo_lente": "BIFOCAL",
    "esfera_od": -2.5,
    ...
  }
}
```

---

## 📝 Lo que NO Cambió

✅ Sigue habiendo tabla `Venta_Encabezado`
✅ Sigue habiendo tabla `Venta_Detalle`
✅ Sigue habiendo tabla `Pago_Transaccion`
✅ El flujo de ventas es el mismo
✅ El inventario es el mismo

---

## 📝 Lo que SÍ Cambió

❌ **NO existe** tabla `Solicitud_Fabricacion`
✅ Las especificaciones están EN `Examen.Especificaciones_Lentes`
✅ Sales Service CONSULTA (no crea) especificaciones
✅ Las especificaciones son READ-ONLY para el Asesor

---

## 🔧 Configuración Necesaria

**En `application.yaml`:**

```yaml
services:
  optometry:
    url: http://localhost:8001/api
    timeout: 5000
```

---

## 📋 Checklist de Cambios

- [ ] Crear `ExamenResumenDTO.java`
- [ ] Crear `PacienteParcialDTO.java`
- [ ] Actualizar `SalesLimboService.java` (agregar interfaz)
- [ ] Implementar en `SalesLimboServiceImpl.java`
- [ ] Agregar endpoint en `SalesLimboController.java`
- [ ] Verificar RestTemplate configurado
- [ ] Compilar y probar
- [ ] Probar integración con Optometry Service

---

## 🚨 Importante

### Lo que el Asesor VE:
- ✅ Nombre del paciente
- ✅ Recomendaciones del optometrista
- ✅ Especificaciones de lentes (read-only)
- ✅ Datos de la venta

### Lo que el Asesor NO PUEDE hacer:
- ❌ Modificar especificaciones
- ❌ Cambiar recomendaciones
- ❌ Acceder a historial clínico completo

---

**Próximo:** Vision Workshop Service necesita consultar especificaciones para fabricación
