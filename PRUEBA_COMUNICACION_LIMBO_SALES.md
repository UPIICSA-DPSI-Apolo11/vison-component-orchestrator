# 🧪 PRUEBA DE COMUNICACIÓN: LIMBO ↔ SALES SERVICE

**Fecha:** Mayo 27, 2026  
**Objetivo:** Verificar que LIMBO y Sales Service se comunican correctamente  
**Scope:** Solo estos 2 servicios por ahora

---

## 📋 Checklist Pre-Levantamiento

Antes de encender todo, verifica que tienes:

- ✅ Sales Service compilado (`mvn clean install -DskipTests`)
- ✅ LIMBO compilado (`mvn clean install -DskipTests`)
- ✅ MySQL corriendo con BD `SIGCAO`
- ✅ Tabla `Historial_Asignaciones` creada
- ✅ Data de prueba en BD (paciente, asesor, etc.)

Si falta algo, hazlo ANTES de continuar.

---

## 🚀 PASO 1: Encender LIMBO Primero

### 1.1 - Abre Terminal #1

```bash
# Navega a la carpeta raíz
cd d:\8Vo Semestre\Diseño de proyecto (pilar)\LIMBO\vison-component-orchestrator
```

### 1.2 - Ejecuta LIMBO

```bash
java -jar target/ServicioLimbo-0.0.1-SNAPSHOT.jar
```

### 1.3 - Espera a ver esto en los logs

```
2026-05-27 XX:XX:XX.XXX  INFO [...] Started ServicioLimboApplication in X.XXX seconds
```

✅ **Cuando veas "Started", LIMBO está listo**

### 1.4 - Verifica que responda

En OTRA terminal (terminal #2), ejecuta:

```bash
curl http://localhost:8000/api/limbo/health
```

**Debería responder:**
```json
{
  "status": "UP",
  "message": "LIMBO Service is running"
}
```

✅ **Si ves esto, LIMBO está OK en puerto 8000**

---

## 🚀 PASO 2: Encender SALES SERVICE

### 2.1 - Abre Terminal #3 (NUEVA, no cierres Terminal #1)

```bash
# Navega a Sales Service
cd d:\8Vo Semestre\Diseño de proyecto (pilar)\LIMBO\vison-component-orchestrator\vision-sales-service
```

### 2.2 - Ejecuta Sales Service

```bash
java -jar target/servicio-vendedor-1.0.0.jar
```

**Nota:** El nombre del JAR puede variar. Si no encuentras el exacto, haz:

```bash
# Ver qué JARs existen
dir target/*.jar

# Ejecutar el que encuentres
java -jar target/servicio-vendedor-*.jar
```

### 2.3 - Espera a ver esto en los logs

```
2026-05-27 XX:XX:XX.XXX  INFO [...] Started Servicio... in X.XXX seconds
```

✅ **Cuando veas "Started", Sales está listo**

### 2.4 - Verifica que responda

En Terminal #2, ejecuta:

```bash
curl http://localhost:8002/api/limbo/health
```

**O si no tiene health endpoint:**

```bash
curl http://localhost:8002/api/limbo/asesores-disponibles
```

**Debería responder (no error de conexión):**
```json
[
  {
    "idSujeto": 3,
    "nombre": "Ana",
    "apellidoPaterno": "García"
  }
]
```

✅ **Si responde, Sales está OK en puerto 8002**

---

## 🔗 PASO 3: Probar Comunicación LIMBO → SALES

### Esto es lo que vamos a probar:
```
LIMBO (8000) 
    ↓
 Llama a SalesClient
    ↓
Sales Service (8002)
    ↓
SalesLimboController responde
    ↓
LIMBO recibe respuesta
```

### 3.1 - En Terminal #2, ejecuta:

```bash
# LIMBO intenta asignar asesor
curl -X POST http://localhost:8000/api/limbo/procesar-consulta-finalizada \
  -H "Content-Type: application/json" \
  -d '{
    "idExamen": 1,
    "idPaciente": 1,
    "idOptometrista": 2,
    "tipoExamen": "COMPLETO",
    "resultados": {"presion": 180},
    "especificacionesLentes": {"material": "policarbonato"},
    "fechaConsulta": "2026-05-27T11:00:00",
    "creadoPor": "OPT001"
  }'
```

### 3.2 - Mira TODOS los logs

**En Terminal #1 (LIMBO), deberías ver algo como:**

```
2026-05-27 XX:XX:XX.XXX  INFO [LimboService] Procesando consulta finalizada para paciente 1
2026-05-27 XX:XX:XX.XXX  INFO [SalesClient] Llamando a Sales Service en http://localhost:8002/api/limbo/asignar-asesor
2026-05-27 XX:XX:XX.XXX  INFO [LimboService] Respuesta de Sales Service: {exito=true, idAsesor=3...}
```

**En Terminal #3 (Sales), deberías ver algo como:**

```
2026-05-27 XX:XX:XX.XXX  INFO [SalesLimboController] Recibido request para asignar asesor
2026-05-27 XX:XX:XX.XXX  INFO [SalesLimboService] Asignando asesor para paciente 1
2026-05-27 XX:XX:XX.XXX  INFO [SalesLimboService] Asesor 3 (Ana) asignado exitosamente
```

### 3.3 - Mira la RESPUESTA en Terminal #2

```bash
# Debería ver:
{
  "exito": true,
  "idAsignacion": 1,
  "idAsesor": 3,
  "nombreAsesor": "Ana",
  "apellidoAsesor": "García",
  "mensaje": "Asesor asignado exitosamente"
}
```

✅ **SI VES ESTO, LA COMUNICACIÓN FUNCIONA**

---

## 🔍 PASO 4: Verificar Auditoría

### 4.1 - En Terminal #2, consulta el historial:

```bash
curl http://localhost:8000/api/limbo/historial/1
```

### 4.2 - Debería ver:

```json
[
  {
    "idHistorial": 1,
    "idPaciente": 1,
    "idUsuarioAsignado": 3,
    "tipoAsignacion": "ASESOR",
    "estadoAsignacion": "ACTIVA",
    "fechaAsignacion": "2026-05-27T11:00:00"
  }
]
```

✅ **SI VES ESTO, LA AUDITORÍA ESTÁ GRABADA**

---

## 📊 PASO 5: Diagnosticar Errores (si algo falla)

### Error #1: "Connection refused: localhost:8002"

```
❌ Ves en Terminal #1:
org.springframework.web.client.ResourceAccessException: 
I/O error on POST request for "http://localhost:8002/api/limbo/asignar-asesor": 
Connection refused
```

**✅ Solución:**
```bash
# Terminal #2: Verifica que Sales está levantado
netstat -ano | findstr :8002
# Si ves LISTENING, está levantado
# Si NO ves nada, Sales no levantó

# Revisa Terminal #3 (logs de Sales)
# Busca si hay error al iniciar
```

### Error #2: "400 Bad Request"

```
❌ Ves en Terminal #1:
HttpClientErrorException$BadRequest: 400 null
```

**✅ Solución:**
```bash
# El JSON que enviaste está mal formado
# Verifica:
# - Todos los campos tienen comillas
# - Las fechas están en formato ISO
# - Los números no tienen comillas

# Prueba esto más simple:
curl -X POST http://localhost:8000/api/limbo/procesar-consulta-finalizada \
  -H "Content-Type: application/json" \
  -d '{
    "idExamen": 1,
    "idPaciente": 1,
    "idOptometrista": 2,
    "tipoExamen": "COMPLETO",
    "resultados": {"presion": 180},
    "especificacionesLentes": {"material": "policarbonato"},
    "creadoPor": "OPT001"
  }'
```

### Error #3: "500 Internal Server Error"

```
❌ Ves en Terminal #3 (Sales):
java.lang.NullPointerException
```

**✅ Solución:**
```bash
# Falta implementación en SalesLimboServiceImpl
# Verifica que copiaste TODO el código exactamente
# Busca los métodos en SalesLimboServiceImpl:
# - asignarAsesor()
# - obtenerAsesoresDisponibles()
# - obtenerExamenConEspecificaciones()

# Si ves "TODO" o "return null", no está implementado
```

### Error #4: "Table doesn't exist"

```
❌ Ves en Terminal #3 (Sales) o #1 (LIMBO):
Table 'SIGCAO.Historial_Asignaciones' doesn't exist
```

**✅ Solución:**
```bash
# Abre MySQL y ejecuta:
USE SIGCAO;
CREATE TABLE IF NOT EXISTS Historial_Asignaciones (
  ID_Historial INT PRIMARY KEY AUTO_INCREMENT,
  ...
);
```

### Error #5: "No hay asesores disponibles"

```
❌ Ves en respuesta JSON:
{
  "exito": false,
  "mensaje": "No hay asesores disponibles"
}
```

**✅ Solución:**
```bash
# En MySQL, verifica que hay data:
USE SIGCAO;

# Ver asesores
SELECT s.ID_Sujeto, s.Nombre, p.ID_Rol, e.Estado 
FROM Sujeto s
LEFT JOIN Perfil_Laboral p ON s.ID_Sujeto = p.ID_Sujeto
LEFT JOIN Estado_Usuario e ON s.ID_Sujeto = e.ID_Sujeto
WHERE p.ID_Rol = 3;  -- 3 = ASESOR_VENTAS

# Si no ves nada, inserta:
INSERT INTO Sujeto (Nombre, Apellido_Paterno, Genero, ID_Estatus)
VALUES ('Ana', 'García', 'F', 1);

INSERT INTO Perfil_Laboral (ID_Sujeto, ID_Rol, ID_Sucursal, Fecha_Ingreso)
VALUES (LAST_INSERT_ID(), 3, 1, NOW());

INSERT INTO Estado_Usuario (ID_Sujeto, Estado)
VALUES (LAST_INSERT_ID(), 'DISPONIBLE');
```

---

## ✅ PASO 6: Si Todo Funciona

Si ves:
- ✅ LIMBO responde en 8000
- ✅ Sales responde en 8002
- ✅ LIMBO puede llamar a Sales
- ✅ Sales retorna asesor asignado
- ✅ Historial se registra en BD

**Entonces: LIMBO + SALES FUNCIONAN JUNTOS** 🎉

---

## 📝 RESUMEN DE PUERTOS

| Servicio | Puerto | URL |
|----------|--------|-----|
| LIMBO | 8000 | http://localhost:8000 |
| Sales | 8002 | http://localhost:8002 |

---

## 🎯 Próximo Paso

Una vez que confirmes que LIMBO ↔ Sales funcionan:

1. Levantas Optometry Service (8001)
2. Levantas Workshop Service (8003)
3. Pruebas los 3 flujos completos
4. Ves toda la cadena funcionando

---

## 📞 ¿Qué me reportas?

Por favor, cuéntame:

1. ✅ ¿LIMBO levantó correctamente?
2. ✅ ¿Sales levantó correctamente?
3. ✅ ¿Ejecutaste el curl del PASO 3?
4. ✅ ¿Qué respuesta recibiste?
5. ✅ ¿Qué errores ves (si los hay)?

Con esa info, podemos diagnosticar rápidamente qué ajustar.

**¡Adelante! Enciende ambos y cuéntame cómo va!** 🚀
