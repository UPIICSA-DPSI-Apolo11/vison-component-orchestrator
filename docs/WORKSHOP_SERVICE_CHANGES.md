# 📋 Vision Workshop Service - Especificaciones de Cambios LIMBO

**Fecha:** Mayo 26, 2026  
**Versión:** 1.0  
**Estado:** Cambios requeridos para integración con LIMBO

---

## 🔄 Cambios en la Integración

### Lo que CAMBIA

Anteriormente:
- Workshop Service leía tabla `Solicitud_Fabricacion`
- Tenía que unir datos de varias tablas

Ahora:
- Las especificaciones técnicas están en `Examen.Especificaciones_Lentes`
- Workshop Service CONSULTA a Optometry Service
- Recibe datos completos en un JSON estructurado

---

## 💻 Cambios en Código Java

### 1. DTO `EspecificacionesFabricacionDTO.java` - CREAR NUEVO

**Lo que el Técnico vera en el taller:**

```java
package upiicsa.dev.serviciotallerbiselador.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EspecificacionesFabricacionDTO {
    
    // Identificadores
    private Long idExamen;
    private Long idOrden;
    private Long idPaciente;
    
    // Datos del paciente
    private String nombrePaciente;
    private String apellidoPaciente;
    
    // Especificaciones técnicas (JSON original del optometrista)
    private Map<String, Object> especificacionesLentes;
    
    // Desglose de especificaciones (para panel del técnico)
    private String material;
    private String tipoLente;
    private Double esferaOD;
    private Double cilindroOD;
    private Integer ejeOD;
    private Double esferaOI;
    private Double cilindroOI;
    private Integer ejeOI;
    private Integer distanciaPupilar;
    private String color;
    
    // Tratamientos especiales
    private List<String> tratamientos;
    
    // Notas y urgencia
    private String notas;
    private String urgencia;
    
    // Información de la orden
    private Integer prioridad;
    private String estadoTaller;
}
```

---

### 2. Servicio `WorkshopLimboService.java` - MODIFICAR

**Actualizar interfaz:**

```java
package upiicsa.dev.serviciotallerbiselador.service;

import java.util.Map;
import java.util.List;

public interface WorkshopLimboService {
    
    Map<String, Object> obtenerTecnicosDisponibles();
    Map<String, Object> crearOrdenCompartida(Map<String, Object> request);
    Map<String, Object> tecnicoSeleccionaOrden(Long idOrden, Long idTecnico);
    void actualizarEstadoTecnico(Long idTecnico, String estado);
    
    // ✅ NUEVOS MÉTODOS
    /**
     * Obtener especificaciones técnicas para fabricación
     */
    Map<String, Object> obtenerEspecificacionesFabricacion(Long idExamen);
    
    /**
     * Obtener datos completos de una orden para el técnico
     */
    Map<String, Object> obtenerDetalleOrdenPorTecnico(Long idOrden);
}
```

---

### 3. Implementación `WorkshopLimboServiceImpl.java` - MODIFICAR

**Agregar nuevos métodos:**

```java
package upiicsa.dev.serviciotallerbiselador.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import upiicsa.dev.serviciotallerbiselador.service.WorkshopLimboService;
import upiicsa.dev.serviciotallerbiselador.repository.OrdenTrabajoRepository;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class WorkshopLimboServiceImpl implements WorkshopLimboService {

    @Value("${services.optometry.url}")
    private String optometryUrl;
    
    @Value("${services.sales.url}")
    private String salesUrl;
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private OrdenTrabajoRepository ordenTrabajoRepository;
    
    // ... métodos existentes ...
    
    /**
     * ✅ NUEVO MÉTODO
     * Obtener especificaciones de lentes desde Optometry Service
     */
    @Override
    public Map<String, Object> obtenerEspecificacionesFabricacion(Long idExamen) {
        try {
            log.info("Obteniendo especificaciones de fabricación para examen: {}", idExamen);
            
            // Llamar a Optometry Service
            String url = optometryUrl + "/limbo/examen-especificaciones/" + idExamen;
            
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            
            if (response != null && (Boolean) response.getOrDefault("exito", false)) {
                log.info("Especificaciones obtenidas exitosamente");
                return response;
            } else {
                log.warn("No se pudieron obtener las especificaciones");
                return crearErrorMap("No hay especificaciones disponibles");
            }
            
        } catch (Exception e) {
            log.error("Error al obtener especificaciones", e);
            return crearErrorMap("Error: " + e.getMessage());
        }
    }
    
    /**
     * ✅ NUEVO MÉTODO
     * Obtener todos los datos que necesita el técnico para una orden
     */
    @Override
    public Map<String, Object> obtenerDetalleOrdenPorTecnico(Long idOrden) {
        try {
            log.info("Obteniendo detalle de orden para técnico: {}", idOrden);
            
            // Obtener orden de la BD local
            var ordenOpt = ordenTrabajoRepository.findById(idOrden);
            
            if (ordenOpt.isEmpty()) {
                return crearErrorMap("Orden no encontrada");
            }
            
            var orden = ordenOpt.get();
            Long idExamen = orden.getIdExamen();
            
            // Obtener especificaciones del examen
            Map<String, Object> especificaciones = 
                obtenerEspecificacionesFabricacion(idExamen);
            
            if (!(Boolean) especificaciones.getOrDefault("exito", false)) {
                return especificaciones;
            }
            
            // Construir respuesta completa para el técnico
            Map<String, Object> respuesta = new HashMap<>();
            respuesta.put("exito", true);
            respuesta.put("idOrden", idOrden);
            respuesta.put("idExamen", idExamen);
            respuesta.put("estado", orden.getEstadoTaller());
            respuesta.put("prioridad", orden.getPrioridad());
            respuesta.put("especificaciones", 
                especificaciones.get("especificacionesLentes"));
            respuesta.put("notas", orden.getComentarios());
            
            return respuesta;
            
        } catch (Exception e) {
            log.error("Error al obtener detalle de orden", e);
            return crearErrorMap("Error: " + e.getMessage());
        }
    }
    
    private Map<String, Object> crearErrorMap(String mensaje) {
        Map<String, Object> map = new HashMap<>();
        map.put("exito", false);
        map.put("mensaje", mensaje);
        return map;
    }
}
```

---

### 4. Endpoints REST en `WorkshopLimboController.java` - MODIFICAR

**Agregar nuevos endpoints:**

```java
package upiicsa.dev.serviciotallerbiselador.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import upiicsa.dev.serviciotallerbiselador.service.WorkshopLimboService;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/limbo")
public class WorkshopLimboController {
    
    private final WorkshopLimboService workshopLimboService;
    
    // ... constructor ...
    
    // ... métodos existentes ...
    
    /**
     * ✅ NUEVO ENDPOINT
     * GET /api/limbo/especificaciones-fabricacion/{idExamen}
     * Obtener especificaciones técnicas para fabricar lentes
     */
    @GetMapping("/especificaciones-fabricacion/{idExamen}")
    public ResponseEntity<?> obtenerEspecificacionesFabricacion(
            @PathVariable Long idExamen) {
        try {
            log.info("Obteniendo especificaciones para examen: {}", idExamen);
            
            Map<String, Object> especificaciones = 
                workshopLimboService.obtenerEspecificacionesFabricacion(idExamen);
            
            if ((Boolean) especificaciones.getOrDefault("exito", false)) {
                return ResponseEntity.ok(especificaciones);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(especificaciones);
            }
        } catch (Exception e) {
            log.error("Error al obtener especificaciones", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(crearErrorResponse("Error: " + e.getMessage()));
        }
    }
    
    /**
     * ✅ NUEVO ENDPOINT
     * GET /api/limbo/orden-detalle/{idOrden}
     * Obtener todos los datos de una orden para que el técnico trabaje
     */
    @GetMapping("/orden-detalle/{idOrden}")
    public ResponseEntity<?> obtenerDetalleOrden(
            @PathVariable Long idOrden) {
        try {
            log.info("Obteniendo detalle de orden: {}", idOrden);
            
            Map<String, Object> detalle = 
                workshopLimboService.obtenerDetalleOrdenPorTecnico(idOrden);
            
            if ((Boolean) detalle.getOrDefault("exito", false)) {
                return ResponseEntity.ok(detalle);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(detalle);
            }
        } catch (Exception e) {
            log.error("Error al obtener detalle de orden", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(crearErrorResponse("Error: " + e.getMessage()));
        }
    }
    
    private Map<String, Object> crearErrorResponse(String mensaje) {
        Map<String, Object> response = new HashMap<>();
        response.put("exito", false);
        response.put("mensaje", mensaje);
        return response;
    }
}
```

---

### 5. Actualizar Entidad `Orden_Trabajo.java` - VERIFICAR

**Los campos que ya debería tener:**

```java
@Entity
@Table(name = "Orden_Trabajo")
public class OrdenTrabajo {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_Orden")
    private Long idOrden;
    
    @Column(name = "ID_Venta")
    private Long idVenta;
    
    @Column(name = "ID_Examen")
    private Long idExamen;  // ← Importante: referencia al examen
    
    @Column(name = "ID_Tecnico")
    private Long idTecnico;
    
    @Column(name = "Estado_Taller")
    private String estadoTaller;
    
    @Column(name = "Prioridad")
    private Integer prioridad;
    
    @Column(name = "Comentarios")
    private String comentarios;
    
    // ... resto del código ...
}
```

---

## 📊 Flujo en Taller

```
┌──────────────────────────────────────────────────────┐
│ 1. Asesor finaliza venta y envía a taller           │
│    → LIMBO crea orden para TODOS los técnicos       │
└───────────────────┬────────────────────────────────┘
                    │
┌───────────────────▼────────────────────────────────┐
│ 2. Técnico ve orden en su lista                    │
│    → Panel muestra órdenes disponibles             │
└───────────────────┬────────────────────────────────┘
                    │
┌───────────────────▼────────────────────────────────┐
│ 3. Técnico selecciona orden                        │
│    POST /api/limbo/tecnico-selecciona-orden        │
│    → Se quita de otros técnicos                    │
└───────────────────┬────────────────────────────────┘
                    │
┌───────────────────▼────────────────────────────────┐
│ 4. Técnico consulta detalles                       │
│    GET /api/limbo/orden-detalle/{idOrden}         │
│    → Obtiene especificaciones_lentes              │
│    → Obtiene todos los datos para fabricar        │
└───────────────────┬────────────────────────────────┘
                    │
┌───────────────────▼────────────────────────────────┐
│ 5. Técnico FABRICA lentes según especificaciones  │
│    → Las especificaciones son READ-ONLY           │
└──────────────────────────────────────────────────────┘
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
}
```

---

## 📋 Estructura de Datos Esperada

### En Panel de Técnico:

```json
{
  "exito": true,
  "idOrden": 1,
  "idExamen": 1,
  "estado": "PENDIENTE",
  "prioridad": 1,
  "especificaciones": {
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
    "urgencia": "NORMAL"
  },
  "notas": "Cliente especial - confirmar calidad"
}
```

---

## 🔧 Configuración Necesaria

**En `application.yaml`:**

```yaml
services:
  optometry:
    url: http://localhost:8001/api
    timeout: 5000
  sales:
    url: http://localhost:8002/api
    timeout: 5000
```

---

## 📋 Checklist de Cambios

- [ ] Crear `EspecificacionesFabricacionDTO.java`
- [ ] Actualizar `WorkshopLimboService.java` (interfaz)
- [ ] Implementar nuevos métodos en `WorkshopLimboServiceImpl.java`
- [ ] Agregar nuevos endpoints en `WorkshopLimboController.java`
- [ ] Verificar RestTemplate configurado
- [ ] Verificar campo `ID_Examen` en `OrdenTrabajo`
- [ ] Compilar y probar
- [ ] Probar integración con Optometry Service

---

## 🚨 Importante

### Lo que el Técnico VE:
- ✅ Especificaciones técnicas (JSON completo)
- ✅ Material a usar
- ✅ Tipo de lente
- ✅ Graduaciones exactas
- ✅ Tratamientos especiales
- ✅ Urgencia
- ✅ Notas del optometrista

### Lo que el Técnico NO PUEDE hacer:
- ❌ Modificar especificaciones
- ❌ Cambiar material
- ❌ Alterar graduaciones
- ❌ Acceder a datos clínicos completos

---

## 🔗 Integración Completa

```
Optometry Service
       ↓
   Guarda Examen
   + Especificaciones_Lentes
       ↓
   LIMBO
       ↓
   Sales Service         Workshop Service
   (read-only)          (read-only)
   + datos asesor       + datos técnico
```

---

**Fin de especificaciones para Workshop Service**
