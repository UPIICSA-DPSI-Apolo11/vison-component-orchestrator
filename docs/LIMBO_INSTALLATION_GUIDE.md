# 🚀 Guía de Instalación y Prueba de LIMBO

## 1️⃣ Prerequisitos

### Base de Datos
```bash
# Verificar que MySQL está corriendo
# Base de datos: sigcao
# Usuario: root
# Contraseña: root
```

### Java
```bash
Java 17 o superior
Maven 3.8.1 o superior
```

---

## 2️⃣ Preparar la Base de Datos

### Ejecutar migraciones
```bash
# Conectarse a MySQL
mysql -u root -p sigcao

# Ejecutar el script de migraciones
source /ruta/a/LIMBO_MIGRATIONS.sql;

# Verificar que la tabla se creó
SHOW TABLES LIKE 'Historial%';
```

---

## 3️⃣ Compilar los Servicios

### Orden de compilación
```bash
# 1. Primero compilar servicios base (si no están compilados)
cd vision-login-users/Backend
mvn clean install -DskipTests

# 2. Compilar servicios satélites
cd ../../vision-optometry-service-develop
mvn clean install -DskipTests

cd ../vision-sales-service
mvn clean install -DskipTests

cd ../vision-workshop-service
mvn clean install -DskipTests

# 3. Compilar LIMBO (el orquestador principal)
cd ../
mvn clean install -DskipTests
```

---

## 4️⃣ Ejecutar los Servicios

### Terminal 1 - Vision Optometry Service
```bash
cd vision-optometry-service-develop
mvn spring-boot:run
# Puerto: 8001
# URL: http://localhost:8001/api
```

### Terminal 2 - Vision Sales Service
```bash
cd vision-sales-service
mvn spring-boot:run
# Puerto: 8002
# URL: http://localhost:8002/api
```

### Terminal 3 - Vision Workshop Service
```bash
cd vision-workshop-service
mvn spring-boot:run
# Puerto: 8003
# URL: http://localhost:8003/api
```

### Terminal 4 - LIMBO (Servicio Principal)
```bash
cd .
mvn spring-boot:run
# Puerto: 8000
# URL: http://localhost:8000/api
```

---

## 5️⃣ Verificar que Está Funcionando

### Health Check
```bash
curl http://localhost:8000/api/limbo/health
```

Respuesta esperada:
```json
{
  "status": "UP",
  "service": "ServicioLimbo",
  "message": "LIMBO Orquestador en funcionamiento"
}
```

---

## 6️⃣ Probar el Flujo Completo

### 📌 FLUJO 1: Asignación de Optometrista

**1. Crear un paciente (en BD o vía API)**
```bash
# Asumiendo que el paciente ID 1 existe
```

**2. Asesor registra paciente y presiona botón**
```bash
curl -X POST http://localhost:8000/api/limbo/asignar-optometrista \
  -H "Content-Type: application/json" \
  -d '{
    "idPaciente": 1,
    "nombrePaciente": "Juan",
    "apellidoPaciente": "Pérez",
    "curpPaciente": "PEPJ960101HDFRRN00",
    "genero": "M",
    "motivo": "Revisión oftalmológica",
    "creadoPor": "asesor_001"
  }'
```

Respuesta esperada:
```json
{
  "exito": true,
  "idAsignacion": 1,
  "idOptometrista": 5,
  "nombreOptometrista": "Dr. Carlos",
  "apellidoOptometrista": "García",
  "mensaje": "Optometrista asignado exitosamente"
}
```

---

### 📌 FLUJO 2: Optometrista Finaliza Examen

**1. Optometrista completa examen**
```bash
curl -X POST http://localhost:8000/api/limbo/procesar-consulta-finalizada \
  -H "Content-Type: application/json" \
  -d '{
    "idExamen": 1,
    "idPaciente": 1,
    "idOptometrista": 5,
    "tipoExamen": "COMPLETO",
    "resultados": {
      "esfera_od": -2.5,
      "cilindro_od": -0.75,
      "eje_od": 180,
      "esfera_oi": -2.0,
      "cilindro_oi": -0.50,
      "eje_oi": 175
    },
    "fechaConsulta": "2024-12-10T14:30:00",
    "creadoPor": "optometrista_001"
  }'
```

Respuesta esperada:
```json
{
  "exito": true,
  "idAsignacion": 2,
  "idAsesor": 8,
  "nombreAsesor": "María",
  "apellidoAsesor": "López",
  "mensaje": "Asesor asignado exitosamente"
}
```

---

### 📌 FLUJO 3: Asesor Finaliza Venta

**1. Asesor termina y envía a taller**
```bash
curl -X POST http://localhost:8000/api/limbo/procesar-venta-finalizada \
  -H "Content-Type: application/json" \
  -d '{
    "idVenta": 1,
    "idPaciente": 1,
    "idAsesor": 8,
    "totalVenta": 2500.00,
    "creadoPor": "asesor_001"
  }'
```

Respuesta esperada:
```json
{
  "exito": true,
  "idOrden": 1,
  "totalTecnicos": 3,
  "mensaje": "Orden de taller creada y enviada a todos los técnicos"
}
```

---

## 7️⃣ Consultar Historial

### Ver historial completo de un paciente
```bash
curl http://localhost:8000/api/limbo/historial/1
```

Respuesta esperada:
```json
{
  "exito": true,
  "idPaciente": 1,
  "totalAsignaciones": 3,
  "historial": [
    {
      "idHistorial": 1,
      "idPaciente": 1,
      "idUsuarioAsignado": 5,
      "tipoAsignacion": "OPTOMETRISTA",
      "estadoAsignacion": "COMPLETADA",
      "fechaAsignacion": "2024-12-10T10:00:00",
      "fechaFinalizacion": "2024-12-10T11:00:00",
      "rolUsuario": "OPTOMETRISTA",
      "motivo": "Revisión oftalmológica"
    },
    {
      "idHistorial": 2,
      "idPaciente": 1,
      "idUsuarioAsignado": 8,
      "tipoAsignacion": "ASESOR",
      "estadoAsignacion": "COMPLETADA",
      "fechaAsignacion": "2024-12-10T14:30:00",
      "fechaFinalizacion": "2024-12-10T15:30:00",
      "rolUsuario": "ASESOR_VENTAS",
      "motivo": "Derivación después de examen completado"
    },
    {
      "idHistorial": 3,
      "idPaciente": 1,
      "idUsuarioAsignado": null,
      "tipoAsignacion": "ORDEN_TALLER",
      "estadoAsignacion": "ACTIVA",
      "fechaAsignacion": "2024-12-10T15:35:00",
      "rolUsuario": "TECNICO_TALLER"
    }
  ]
}
```

---

## 8️⃣ Monitorear con Logs

### Ver logs de LIMBO en tiempo real
```bash
# En la terminal donde corre LIMBO
# Los logs mostrarán:
# - Qué paciente se registró
# - A quién se asignó
# - Cuándo se completó
# - Transiciones de estado
```

Ejemplo de logs:
```
2024-12-10 10:00:05.123 INFO  - LIMBO: Iniciando asignación de optometrista para paciente: 1
2024-12-10 10:00:06.456 INFO  - Optometrista 5 asignado exitosamente
2024-12-10 10:00:06.789 INFO  - Estado de optometrista 5 actualizado a: OCUPADO
2024-12-10 11:00:10.123 INFO  - Asignación de optometrista marcada como completada
2024-12-10 11:00:10.456 INFO  - Estado de optometrista 5 actualizado a: DISPONIBLE
```

---

## 9️⃣ Pruebas de Base de Datos

### Ver historial en la base de datos directamente
```sql
-- Conectarse a MySQL
mysql -u root -p sigcao

-- Ver todas las asignaciones
SELECT * FROM Historial_Asignaciones;

-- Ver historial de un paciente específico
SELECT * FROM Historial_Asignaciones WHERE ID_Paciente = 1;

-- Ver estado actual de usuarios
SELECT * FROM Estado_Usuario WHERE Estado = 'DISPONIBLE';

-- Ver vista detallada
SELECT * FROM Historial_Asignaciones_Detallado WHERE ID_Paciente = 1;
```

---

## 🔟 Solucionar Problemas

### Error: "No hay optometristas disponibles"
```
Causa: No hay usuarios en Estado_Usuario con Estado = 'DISPONIBLE'
Solución: 
  1. Insertar usuarios en Sujeto
  2. Insertar su estado en Estado_Usuario como DISPONIBLE
```

### Error: "Connection Refused"
```
Causa: Algún servicio no está corriendo
Solución: 
  1. Verificar que todos 4 servicios estén ejecutándose
  2. Verificar puertos (8000, 8001, 8002, 8003)
```

### Error: "Database connection failed"
```
Causa: MySQL no está corriendo o credenciales incorrectas
Solución:
  1. Verificar MySQL: mysql -u root -p
  2. Verificar que exista base de datos: sigcao
  3. Revisar application.yaml
```

---

## ✅ Checklist Final

- [ ] MySQL está corriendo
- [ ] Base de datos `sigcao` existe
- [ ] Script de migraciones ejecutado
- [ ] Tabla `Historial_Asignaciones` creada
- [ ] Todos 4 servicios compilados
- [ ] LIMBO (puerto 8000) corriendo
- [ ] Optometry Service (puerto 8001) corriendo
- [ ] Sales Service (puerto 8002) corriendo
- [ ] Workshop Service (puerto 8003) corriendo
- [ ] Health check responde
- [ ] Flujo 1 funciona (asignación optometrista)
- [ ] Flujo 2 funciona (derivación a asesor)
- [ ] Flujo 3 funciona (orden de taller)
- [ ] Historial se guarda correctamente

---

## 📊 Resumen

**LIMBO está completamente implementado y listo para:**
✅ Automatizar asignaciones
✅ Rastrear responsabilidades
✅ Orquestar flujos complejos
✅ Mantener auditoría completa
✅ Facilitar reportes

¡Felicidades! 🎉
