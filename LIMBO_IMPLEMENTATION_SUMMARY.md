# 🎯 LIMBO - Sistema de Orquestación Completado

## ✅ ¿Qué se ha implementado?

### 1. **Servicio Principal LIMBO** (ServicioLimbo)
- **Entidades:**
  - `HistorialAsignacion` - Rastreo completo de asignaciones (para auditoría)
  - `EstadoUsuario` - Estado actual de cada usuario
  - `Sujeto` - Mirror de la tabla de usuarios

- **Repositorios:**
  - `HistorialAsignacionRepository` - Acceso a historial
  - `EstadoUsuarioRepository` - Acceso a estados
  - `SujetoRepository` - Acceso a usuarios

- **Servicio (LimboService + LimboServiceImpl):**
  - `asignarOptometrista()` - Busca optometrista disponible y lo asigna
  - `procesarConsultaFinalizada()` - OP termina, busca AS disponible
  - `procesarVentaFinalizada()` - AS termina, crea orden para todos los técnicos
  - `obtenerHistorialPorPaciente()` - Consulta historial completo
  - `obtenerDetalleAsignacion()` - Detalle de una asignación
  - `actualizarEstadoUsuario()` - Cambia estado (DISPONIBLE/OCUPADO/FUERA)

- **Controlador (LimboController):**
  - POST `/limbo/asignar-optometrista` - Flujo 1
  - POST `/limbo/procesar-consulta-finalizada` - Flujo 2
  - POST `/limbo/procesar-venta-finalizada` - Flujo 3
  - GET `/limbo/historial/{idPaciente}` - Ver historial
  - GET `/limbo/asignacion/{idHistorial}` - Ver detalle
  - GET `/limbo/estado-usuario/{idSujeto}` - Ver estado
  - GET `/limbo/health` - Health check

- **Clientes HTTP:**
  - `OptometryClient` - Comunica con servicio de Optometría
  - `SalesClient` - Comunica con servicio de Ventas
  - `WorkshopClient` - Comunica con servicio de Taller

- **DTOs:**
  - `AsignarOptometristaRequestDTO/ResponseDTO`
  - `ConsultaFinalizadaRequestDTO`
  - `AsignarAsesorResponseDTO`
  - `VentaFinalizadaRequestDTO`
  - `AsignarOrdenTallerResponseDTO`
  - `HistorialAsignacionDTO`
  - `PacienteDTO`

---

## 📦 Endpoints Creados en Otros Servicios

### Vision Optometry Service
- **Controlador:** `OptometryLimboController`
- **Servicio:** `OptometryLimboService + OptometryLimboServiceImpl`

Endpoints:
```
GET  /limbo/optometristas-disponibles
POST /limbo/asignar-optometrista
POST /limbo/actualizar-estado-optometrista
```

### Vision Sales Service
- **Controlador:** `SalesLimboController`
- **Servicio:** `SalesLimboService + SalesLimboServiceImpl`

Endpoints:
```
GET  /limbo/asesores-disponibles
POST /limbo/asignar-asesor
GET  /limbo/examen-paciente/{idPaciente}
POST /limbo/actualizar-estado-asesor
```

### Vision Workshop Service
- **Controlador:** `WorkshopLimboController`
- **Servicio:** `WorkshopLimboService + WorkshopLimboServiceImpl`

Endpoints:
```
GET  /limbo/tecnicos-disponibles
POST /limbo/crear-orden-compartida
POST /limbo/tecnico-selecciona-orden
POST /limbo/actualizar-estado-tecnico
```

---

## 🔄 Flujos Implementados

### **FLUJO 1: Asignación de Optometrista**
```
1. Asesor de Ventas registra paciente
2. AS presiona botón "Enviar a Limbo"
3. LIMBO busca Optometrista DISPONIBLE
4. LIMBO asigna paciente al Optometrista
5. Optometrista recibe notificación
6. LIMBO registra en Historial_Asignaciones
7. Estado del Optometrista cambia a OCUPADO
```

### **FLUJO 2: Derivación a Asesor**
```
1. Optometrista termina examen
2. OP presiona "Consulta Finalizada"
3. LIMBO recibe consulta finalizada
4. Asignación Optometrista se marca como COMPLETADA
5. Optometrista vuelve a DISPONIBLE
6. LIMBO busca Asesor DISPONIBLE
7. LIMBO asigna Asesor al paciente
8. LIMBO le envía datos del examen (read-only)
9. LIMBO registra en historial
10. Estado del Asesor cambia a OCUPADO
```

### **FLUJO 3: Orden de Taller**
```
1. Asesor termina la venta
2. AS presiona "Enviar a Taller"
3. LIMBO recibe venta finalizada
4. Asignación Asesor se marca como COMPLETADA
5. Asesor vuelve a DISPONIBLE
6. LIMBO crea Orden de Trabajo
7. LIMBO la asigna a TODOS los Técnicos
8. Todos los Técnicos ven la orden
9. Cuando un Técnico selecciona: se quita de los demás
10. Orden se marca asignada al Técnico seleccionado
```

---

## 📊 Base de Datos

### Nueva Tabla (en LIMBO)
```sql
CREATE TABLE Historial_Asignaciones (
    ID_Historial INT PRIMARY KEY AUTO_INCREMENT,
    ID_Paciente INT,
    ID_Usuario_Asignado INT,
    Tipo_Asignacion VARCHAR(50), -- OPTOMETRISTA, ASESOR, TECNICO
    Estado_Asignacion VARCHAR(20), -- ACTIVA, COMPLETADA, CANCELADA
    Fecha_Asignacion DATETIME,
    Fecha_Finalizacion DATETIME,
    Rol_Usuario VARCHAR(50), -- OPTOMETRISTA, ASESOR_VENTAS, TECNICO_TALLER
    Motivo TEXT,
    Notas TEXT,
    Creado_Por VARCHAR(100),
    Fecha_Creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    Modificado_Por VARCHAR(100),
    Fecha_Modificacion TIMESTAMP NULL
);
```

### Tablas Existentes Utilizadas
- `Sujeto` - Datos de usuarios
- `Estado_Usuario` - Estado actual (DISPONIBLE/OCUPADO/FUERA)
- `Asignacion_Paciente` - Relación paciente-optometrista
- `Examen` - Exámenes realizados
- `Orden_Trabajo` - Órdenes del taller

---

## 🚀 Configuración

### application.yaml (LIMBO)
```yaml
server:
  port: 8000

services:
  optometry:
    url: http://localhost:8001/api
  sales:
    url: http://localhost:8002/api
  workshop:
    url: http://localhost:8003/api
```

### Dependencias (pom.xml)
```xml
- Spring Boot 4.0.5
- Spring Data JPA
- MySQL Connector
- Lombok
- Spring Web
```

---

## 🔒 Control de Auditoría

Cada asignación registra:
- **idHistorial** - ID único
- **idPaciente** - Quién es el paciente
- **idUsuarioAsignado** - A quién se le asigna
- **tipoAsignacion** - Tipo (OPTOMETRISTA/ASESOR/TECNICO)
- **estadoAsignacion** - Estado actual
- **fechaAsignacion** - Cuándo se asignó
- **fechaFinalizacion** - Cuándo terminó
- **rolUsuario** - Rol del usuario
- **motivo** - Por qué se hizo
- **creadoPor** - Quién inició la acción
- **Fecha_Creacion** - Cuándo se registró

**Esto permite rastrear COMPLETA responsabilidad de quién hizo qué y cuándo.**

---

## 📝 TODO (Completar en otros servicios)

Los servicios de Optometría, Ventas y Taller tienen estructura lista pero necesitan:

### En OptometryLimboServiceImpl:
- [ ] Inyectar `SujetoRepository`
- [ ] Inyectar `EstadoUsuarioRepository`
- [ ] Completar `obtenerOptometristasDisponibles()`
- [ ] Completar `asignarOptometrista()`

### En SalesLimboServiceImpl:
- [ ] Inyectar repositorios necesarios
- [ ] Completar `obtenerAsesoresDisponibles()`
- [ ] Completar `asignarAsesor()`
- [ ] Completar `obtenerExamenPaciente()`

### En WorkshopLimboServiceImpl:
- [ ] Inyectar repositorios necesarios
- [ ] Completar `obtenerTecnicosDisponibles()`
- [ ] Completar `crearOrdenCompartida()`
- [ ] Completar `tecnicoSeleccionaOrden()`

---

## 📚 Documentos de Referencia

- `LIMBO_INTEGRATION_GUIDE.md` - Guía detallada de endpoints requeridos
- `application.yaml` - Configuración del servicio
- Este documento - Resumen general

---

## ✨ Características Clave

✅ **Orquestación automática** - LIMBO gestiona todos los flujos
✅ **Auditoría completa** - Rastreo de responsabilidades
✅ **Estados en tiempo real** - Cada usuario tiene estado actual
✅ **Comunicación inter-servicios** - A través de HTTP REST
✅ **Asignación inteligente** - Busca disponibles automáticamente
✅ **Órdenes compartidas** - Todos ven, uno selecciona
✅ **Historial persistente** - Para análisis y reportes

---

**Estado:** Implementado y listo para integración
**Próximo paso:** Completar métodos TODO en servicios satélites
