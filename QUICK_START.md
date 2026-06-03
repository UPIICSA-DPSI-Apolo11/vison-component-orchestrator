# ⚡ LIMBO - Quick Start Guide

## En 5 Minutos

### 1. Base de Datos
```bash
mysql -u root -p sigcao < docs/LIMBO_MIGRATIONS.sql
```

### 2. Compilar
```bash
mvn clean install -DskipTests
```

### 3. Ejecutar (4 terminales)
```bash
# Terminal 1
cd vision-optometry-service-develop && mvn spring-boot:run

# Terminal 2  
cd vision-sales-service && mvn spring-boot:run

# Terminal 3
cd vision-workshop-service && mvn spring-boot:run

# Terminal 4
mvn spring-boot:run
```

### 4. Probar
```bash
# Health check
curl http://localhost:8000/api/limbo/health

# Asignar optometrista
curl -X POST http://localhost:8000/api/limbo/asignar-optometrista \
  -H "Content-Type: application/json" \
  -d '{"idPaciente": 1, "nombrePaciente": "Juan", "apellidoPaciente": "Pérez", "creadoPor": "admin"}'
```

---

## Endpoints Principales

### LIMBO (Puerto 8000)
```
POST   /api/limbo/asignar-optometrista          → Flujo 1
POST   /api/limbo/procesar-consulta-finalizada → Flujo 2
POST   /api/limbo/procesar-venta-finalizada    → Flujo 3
GET    /api/limbo/historial/{idPaciente}       → Ver historial
GET    /api/limbo/health                       → Health check
```

### Optometry Service (Puerto 8001)
```
GET    /api/limbo/optometristas-disponibles
POST   /api/limbo/asignar-optometrista
POST   /api/limbo/actualizar-estado-optometrista
```

### Sales Service (Puerto 8002)
```
GET    /api/limbo/asesores-disponibles
POST   /api/limbo/asignar-asesor
GET    /api/limbo/examen-paciente/{id}
POST   /api/limbo/actualizar-estado-asesor
```

### Workshop Service (Puerto 8003)
```
GET    /api/limbo/tecnicos-disponibles
POST   /api/limbo/crear-orden-compartida
POST   /api/limbo/tecnico-selecciona-orden
POST   /api/limbo/actualizar-estado-tecnico
```

---

## Estados de Usuario
```
DISPONIBLE  → Puede recibir asignación
OCUPADO     → Tiene asignación activa
FUERA       → No disponible
```

---

## Tipos de Asignación
```
OPTOMETRISTA   → Paciente → Optometrista
ASESOR         → Paciente → Asesor de Ventas
TECNICO        → Orden → Todos los técnicos
ORDEN_TALLER   → Orden de fabricación
```

---

## Monitoreo

### Ver estados en la BD
```sql
-- Usuarios disponibles
SELECT * FROM Estado_Usuario WHERE Estado = 'DISPONIBLE';

-- Historial de paciente
SELECT * FROM Historial_Asignaciones WHERE ID_Paciente = 1;

-- Vista detallada
SELECT * FROM Historial_Asignaciones_Detallado;
```

---

## Archivos Importantes

- `LIMBO_IMPLEMENTATION_SUMMARY.md` - Descripción completa
- `LIMBO_INTEGRATION_GUIDE.md` - Detalles técnicos
- `LIMBO_INSTALLATION_GUIDE.md` - Instalación paso a paso
- `docs/LIMBO_MIGRATIONS.sql` - Script de base de datos

---

**¡Listo! LIMBO está funcionando.** ✨
