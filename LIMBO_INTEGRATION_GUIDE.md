# Guía de Integración LIMBO - Endpoints Requeridos

## 📋 Flujos de Orquestación LIMBO

### Flujo 1: Asignación de Optometrista
**Activador:** Asesor de Ventas registra paciente
**Proceso:** LIMBO busca optometrista disponible y lo asigna

```
AS → LIMBO → Optometry Service
           → Buscar disponibles
           → Asignar y notificar
```

---

## 📌 Endpoints Requeridos en Vision Optometry Service

### 1. Buscar Optometristas Disponibles
```
GET /limbo/optometristas-disponibles
Response: List<OptometristaDisponibleDTO>
```

### 2. Asignar Optometrista
```
POST /limbo/asignar-optometrista
Body: AsignarOptometristaRequestDTO
Response: AsignarOptometristaResponseDTO {
  idOptometrista,
  nombreOptometrista,
  apellidoOptometrista,
  exito,
  mensaje
}
```

### 3. Actualizar Estado Optometrista
```
POST /limbo/actualizar-estado-optometrista
Body: {idOptometrista, estado}
Estados: DISPONIBLE, OCUPADO, FUERA
```

---

## 📌 Endpoints Requeridos en Vision Sales Service

### 1. Buscar Asesores Disponibles
```
GET /limbo/asesores-disponibles
Response: List<AsesorDisponibleDTO>
```

### 2. Asignar Asesor a Paciente
```
POST /limbo/asignar-asesor
Body: {idPaciente, idExamen}
Response: AsignarAsesorResponseDTO {
  idAsesor,
  nombreAsesor,
  apellidoAsesor,
  exito,
  mensaje
}
```

### 3. Obtener Examen del Paciente (read-only)
```
GET /limbo/examen-paciente/{idPaciente}
Response: ExamenResumenDTO {
  idExamen,
  resultados,
  tipoExamen,
  especificaciones
}
```

### 4. Actualizar Estado Asesor
```
POST /limbo/actualizar-estado-asesor
Body: {idAsesor, estado}
Estados: DISPONIBLE, OCUPADO, FUERA
```

---

## 📌 Endpoints Requeridos en Vision Workshop Service

### 1. Buscar Técnicos Disponibles
```
GET /limbo/tecnicos-disponibles
Response: List<TecnicoDisponibleDTO>
```

### 2. Crear Orden Compartida para Todos los Técnicos
```
POST /limbo/crear-orden-compartida
Body: {idVenta, idExamen, especificaciones}
Response: AsignarOrdenTallerResponseDTO {
  idOrden,
  totalTecnicos,
  exito,
  mensaje
}
```

### 3. Marcar Orden como Seleccionada (Quitar de otros)
```
POST /limbo/tecnico-selecciona-orden
Body: {idOrden, idTecnico}
Response: {exito, mensaje}
```

### 4. Actualizar Estado Técnico
```
POST /limbo/actualizar-estado-tecnico
Body: {idTecnico, estado}
Estados: DISPONIBLE, OCUPADO, FUERA
```

---

## 🔄 Entidades Necesarias en la Base de Datos

### Ya existen:
- `Sujeto` - Tabla de usuarios/personas
- `Estado_Usuario` - Estado actual de cada usuario
- `Asignacion_Paciente` - Asignación paciente-optometrista
- `Orden_Trabajo` - Órdenes del taller

### Nueva (en LIMBO):
- `Historial_Asignaciones` - Auditoría completa de quién hizo qué y cuándo

---

## 📊 Estados de Usuario en LIMBO

```
DISPONIBLE   → Puede recibir asignación
OCUPADO      → Tiene paciente/orden asignada
FUERA        → No puede recibir asignaciones
```

---

## 🔔 Notificaciones Necesarias

Cada servicio debe notificar a sus usuarios cuando se les asigna trabajo:

1. **Optometrista:** Notificación cuando se le asigna paciente
2. **Asesor:** Notificación cuando se le asigna paciente
3. **Técnico:** Notificación cuando hay nueva orden disponible

---

## 📝 Auditoría en LIMBO

Se registra:
- **Quién:** ID del usuario que inició la acción (ej: AS registra paciente)
- **Qué:** Tipo de asignación (OPTOMETRISTA, ASESOR, TECNICO)
- **Cuándo:** Fecha y hora exacta
- **Estado:** ACTIVA → COMPLETADA → CANCELADA
- **Motivo:** Por qué se hizo la asignación

Esto permite rastrear responsabilidades completas.
