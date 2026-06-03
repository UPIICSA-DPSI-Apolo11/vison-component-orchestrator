# 📑 CAMBIOS EN SERVICIOS - Documento Índice

**Fecha:** Mayo 26, 2026  
**Proyecto:** SIGCAO - LIMBO Integration  
**Estado:** Especificaciones Completas

---

## 📋 Resumen de Cambios en Base de Datos

### Principal Cambio:

| Antes | Ahora |
|-------|-------|
| Tabla `Solicitud_Fabricacion` (separada) | Campo `Especificaciones_Lentes` JSON en tabla `Examen` |
| Las especificaciones estaban aisladas | Las especificaciones están EN la tabla Examen |
| Difícil de sincronizar | Sincronizado automáticamente con examen |

### Tabla Modificada: `Examen`

**Nuevo campo agregado:**
```sql
Especificaciones_Lentes JSON
COMMENT 'Datos técnicos requeridos para fabricación de lentes'
```

---

## 🔄 Documentos de Especificación por Servicio

### 1. 📄 Vision Optometry Service
**Archivo:** `docs/OPTOMETRY_SERVICE_CHANGES.md`

**Cambios Principales:**
- ✅ Entidad `Examen.java` - Agregar campo `especificacionesLentes`
- ✅ DTOs - Actualizar `ExamenRequestDTO` y `ExamenResponseDTO`
- ✅ Servicio - Método para guardar especificaciones
- ✅ Nuevo Endpoint: `GET /api/limbo/examen-especificaciones/{idExamen}`

**Lo que hace:**
- Guarda las especificaciones de lentes cuando el optometrista finaliza examen
- Proporciona acceso read-only a las especificaciones
- Endpoint para consultas de otros servicios

**Checklist:**
- [ ] Modificar entidad Examen
- [ ] Actualizar DTOs
- [ ] Agregar método en servicio
- [ ] Agregar endpoint REST
- [ ] Ejecutar migraciones BD

---

### 2. 📄 Vision Sales Service
**Archivo:** `docs/SALES_SERVICE_CHANGES.md`

**Cambios Principales:**
- ✅ DTO `ExamenResumenDTO` - Crear nuevo
- ✅ DTO `PacienteParcialDTO` - Crear nuevo
- ✅ Servicio - Método para consultar especificaciones
- ✅ Nuevo Endpoint: `GET /api/limbo/examen-especificaciones/{idExamen}`

**Lo que hace:**
- Consulta las especificaciones de lentes desde Optometry Service
- El asesor VE las especificaciones en su panel (READ-ONLY)
- Facilita que el asesor entienda qué debe vender

**Importante:**
- ❌ NO crea registros en tabla separada
- ❌ NO modifica especificaciones
- ✅ Solo CONSULTA (read-only)

**Checklist:**
- [ ] Crear DTOs nuevos
- [ ] Agregar método de consulta en servicio
- [ ] Configurar RestTemplate para llamar a Optometry
- [ ] Agregar endpoints en controlador
- [ ] Verificar application.yaml

---

### 3. 📄 Vision Workshop Service
**Archivo:** `docs/WORKSHOP_SERVICE_CHANGES.md`

**Cambios Principales:**
- ✅ DTO `EspecificacionesFabricacionDTO` - Crear nuevo
- ✅ Servicio - Dos nuevos métodos de consulta
- ✅ Nuevo Endpoint: `GET /api/limbo/especificaciones-fabricacion/{idExamen}`
- ✅ Nuevo Endpoint: `GET /api/limbo/orden-detalle/{idOrden}`

**Lo que hace:**
- Consulta las especificaciones de lentes desde Optometry Service
- El técnico VE exactamente qué debe fabricar (READ-ONLY)
- Facilita la fabricación de lentes con datos exactos

**Importante:**
- ❌ NO modifica especificaciones
- ✅ Solo CONSULTA (read-only)
- ✅ Obtiene JSON completo del examen

**Checklist:**
- [ ] Crear DTO nuevo
- [ ] Agregar métodos en servicio
- [ ] Configurar RestTemplate
- [ ] Agregar endpoints en controlador
- [ ] Verificar application.yaml
- [ ] Verificar campo ID_Examen en OrdenTrabajo

---

## 🔗 Flujo Completo de Datos

```
┌─────────────────────────────────────────────────────────────────┐
│ OPTOMETRY SERVICE - Guarda                                       │
├─────────────────────────────────────────────────────────────────┤
│ POST /optometrista/examen                                        │
│ Body: {                                                          │
│   resultados: {...},                                            │
│   especificacionesLentes: {                                      │
│     material: "Policarbonato",                                   │
│     tipo_lente: "BIFOCAL",                                       │
│     esfera_od: -2.5,                                             │
│     ... más datos ...                                            │
│   }                                                              │
│ }                                                                │
│                                                                  │
│ Tabla Examen: guardada completa                                 │
└────────────────────┬────────────────────────────────────────────┘
                     │
        ┌────────────┴────────────┐
        │                         │
        ▼                         ▼
┌────────────────────┐  ┌────────────────────┐
│  SALES SERVICE     │  │  WORKSHOP SERVICE  │
│   Consulta:        │  │   Consulta:        │
│ GET /limbo/examen- │  │ GET /limbo/orden-  │
│ especificaciones/  │  │ detalle/{idOrden}  │
│ {idExamen}         │  │                    │
│                    │  │ → Obtiene JSON     │
│ → Obtiene JSON     │  │ → Lo procesa       │
│ → Lo muestra       │  │ → Técnico fabrica  │
│   al asesor        │  │                    │
└────────────────────┘  └────────────────────┘
        ▲                         ▲
        │                         │
        └────────────┬────────────┘
                     │
              Consultan a Optometry
              GET /api/limbo/examen-
              especificaciones/{id}
```

---

## 📊 Estados de Acceso

### Optometry Service
- ✅ CREA especificaciones
- ✅ ALMACENA en Examen.Especificaciones_Lentes
- ✅ PROPORCIONA acceso read-only

### Sales Service
- ❌ NO CREA
- ✅ CONSULTA read-only
- ✅ MUESTRA al asesor
- ❌ NO MODIFICA

### Workshop Service
- ❌ NO CREA
- ✅ CONSULTA read-only
- ✅ MUESTRA al técnico
- ❌ NO MODIFICA

---

## 🔧 Configuración Necesaria en Todos

**En `application.yaml` de cada servicio (si no está):**

```yaml
services:
  optometry:
    url: http://localhost:8001/api
    timeout: 5000
  sales:
    url: http://localhost:8002/api
    timeout: 5000
  workshop:
    url: http://localhost:8003/api
    timeout: 5000
```

---

## 📋 Orden Recomendado de Implementación

### Paso 1: Vision Optometry Service
1. Modificar entidad Examen
2. Actualizar DTOs
3. Agregar endpoint
4. Ejecutar migraciones

**Resultado:** Las especificaciones se guardan en BD

### Paso 2: Vision Sales Service
1. Crear DTOs nuevos
2. Agregar método de consulta
3. Agregar endpoint
4. Verificar configuración

**Resultado:** El asesor ve especificaciones

### Paso 3: Vision Workshop Service
1. Crear DTO nuevo
2. Agregar métodos de consulta
3. Agregar endpoints
4. Verificar configuración

**Resultado:** El técnico ve especificaciones

### Paso 4: Probar Integración
1. Completar Optometry → Sales
2. Completar Optometry → Workshop
3. Ejecutar flujo completo de LIMBO

---

## 🗂️ Archivos a Modificar por Servicio

### Vision Optometry Service
```
src/main/java/upiicsa/dev/serviciooptometria/
├── entity/
│   └── Examen.java                    ← MODIFICAR
├── dto/
│   ├── ExamenRequestDTO.java          ← MODIFICAR
│   └── ExamenResponseDTO.java         ← MODIFICAR
├── service/
│   ├── OptometryLimboService.java     ← MODIFICAR (agregar método)
│   └── impl/
│       └── OptometryLimboServiceImpl.java ← MODIFICAR
└── controller/
    └── OptometryLimboController.java  ← MODIFICAR (agregar endpoint)
```

### Vision Sales Service
```
src/main/java/upiicsa/dev/serviciovendedor/
├── dto/
│   ├── ExamenResumenDTO.java          ← CREAR
│   └── PacienteParcialDTO.java        ← CREAR
├── service/
│   ├── SalesLimboService.java         ← MODIFICAR (agregar método)
│   └── impl/
│       └── SalesLimboServiceImpl.java  ← MODIFICAR
└── controller/
    └── SalesLimboController.java      ← MODIFICAR (agregar endpoint)
```

### Vision Workshop Service
```
src/main/java/upiicsa/dev/serviciotallerbiselador/
├── dto/
│   └── EspecificacionesFabricacionDTO.java ← CREAR
├── service/
│   ├── WorkshopLimboService.java      ← MODIFICAR (agregar métodos)
│   └── impl/
│       └── WorkshopLimboServiceImpl.java ← MODIFICAR
└── controller/
    └── WorkshopLimboController.java   ← MODIFICAR (agregar endpoints)
```

---

## 🚨 Notas Importantes

### 1. Seguridad (Read-Only)
```
Las especificaciones se CONSULTAN (HTTP GET), NUNCA se MODIFICAN
↓
Sales Service NO puede cambiar especificaciones
Workshop Service NO puede cambiar especificaciones
↓
Solo Optometry Service puede crear/guardar
```

### 2. JSON Flexible
```
El formato de Especificaciones_Lentes es flexible
Puedes agregar más campos según necesites
Ejemplo estructura mínima:
{
  "material": "...",
  "tipo_lente": "...",
  "esfera_od": ...,
  "esfera_oi": ...,
  ...
}
```

### 3. Sin Tabla Separada
```
❌ Antes: Tabla Solicitud_Fabricacion separada
✅ Ahora: Campo JSON en Examen
↓
Más simple, menos duplicación, más confiable
```

---

## ✅ Verificación Final

**Cuando termines TODO, verifica que:**

- [ ] Optometry Service guarda especificaciones en Examen
- [ ] Sales Service consulta y muestra especificaciones (read-only)
- [ ] Workshop Service consulta y muestra especificaciones (read-only)
- [ ] RestTemplate está configurado en todos
- [ ] application.yaml tiene URLs correctas
- [ ] Migraciones de BD ejecutadas
- [ ] Todos los servicios compilan sin errores
- [ ] LIMBO puede coordinar los 3 flujos

---

## 📞 En Caso de Duda

Revisa el documento específico del servicio:

1. **¿Preguntas sobre Optometry?** → `OPTOMETRY_SERVICE_CHANGES.md`
2. **¿Preguntas sobre Sales?** → `SALES_SERVICE_CHANGES.md`
3. **¿Preguntas sobre Workshop?** → `WORKSHOP_SERVICE_CHANGES.md`

Cada documento tiene:
- ✅ Cambios en BD
- ✅ Cambios en código Java (paso a paso)
- ✅ DTOs nuevos/modificados
- ✅ Endpoints nuevos/modificados
- ✅ Ejemplos de JSON
- ✅ Checklist de cambios

---

**Documentos Creados en `/docs/`:**
1. `OPTOMETRY_SERVICE_CHANGES.md`
2. `SALES_SERVICE_CHANGES.md`
3. `WORKSHOP_SERVICE_CHANGES.md`

**Estado:** ✅ Listos para implementación

¡Adelante! 🚀
