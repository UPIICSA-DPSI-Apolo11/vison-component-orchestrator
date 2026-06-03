# 🚀 GUÍA PASO A PASO - Hacer Funcionar LIMBO Completamente

**Fecha:** Mayo 27, 2026  
**Objetivo:** Que TÚ implementes todo y lo veas funcionar en tu local  
**Nota:** Tú haces el trabajo, yo solo te guío

---

## 📋 Índice de Pasos

```
PASO 1: Preparar Base de Datos (SQL)
PASO 2: Implementar Optometry Service
PASO 3: Implementar Sales Service
PASO 4: Implementar Workshop Service
PASO 5: Compilar Todo
PASO 6: Levantar Microservicios
PASO 7: Probar Flujos Completos
```

**Tiempo Total:** ~2 horas

---

---

## PASO 1: PREPARAR BASE DE DATOS 

### Lo que harás:
Ejecutar SQL para agregar la tabla de auditoría que LIMBO necesita

### 1.1 - Abre MySQL (local)

```bash
# En terminal o GUI de MySQL
mysql -u root -p

# Ingresa tu contraseña
```

### 1.2 - Selecciona la BD SIGCAO

```sql
USE SIGCAO;
```

### 1.3 - Verifica si existe la tabla

```sql
SHOW TABLES LIKE 'Historial_Asignaciones';
```

**Si aparece vacío:** Continúa al paso 1.4  
**Si aparece el nombre:** Ya está, salta al PASO 2

### 1.4 - Copia y ejecuta este SQL

```sql
-- Crear tabla de auditoría para LIMBO
CREATE TABLE IF NOT EXISTS Historial_Asignaciones (
  ID_Historial INT PRIMARY KEY AUTO_INCREMENT,
  ID_Paciente INT NOT NULL,
  ID_Usuario_Asignado INT,
  Tipo_Asignacion VARCHAR(50) NOT NULL COMMENT 'OPTOMETRISTA|ASESOR|TECNICO|ORDEN_TALLER',
  Estado_Asignacion VARCHAR(20) NOT NULL DEFAULT 'ACTIVA' COMMENT 'ACTIVA|COMPLETADA|CANCELADA',
  Fecha_Asignacion DATETIME NOT NULL,
  Fecha_Finalizacion DATETIME,
  Rol_Usuario VARCHAR(50) COMMENT 'OPTOMETRISTA|ASESOR_VENTAS|TECNICO_TALLER',
  Motivo TEXT,
  Notas TEXT,
  Creado_Por VARCHAR(100),
  Fecha_Creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  Modificado_Por VARCHAR(100),
  Fecha_Modificacion TIMESTAMP NULL,
  
  KEY idx_id_paciente (ID_Paciente),
  KEY idx_id_usuario_asignado (ID_Usuario_Asignado),
  KEY idx_tipo_asignacion (Tipo_Asignacion),
  KEY idx_estado_asignacion (Estado_Asignacion),
  KEY idx_fecha_asignacion (Fecha_Asignacion),
  KEY idx_rol_usuario (Rol_Usuario)
);
```

### 1.5 - Verifica que se creó

```sql
DESCRIBE Historial_Asignaciones;
```

**Deberías ver:**
```
| Field                  | Type        | Null | Key | Default           |
|------------------------|-------------|------|-----|-------------------|
| ID_Historial           | int         | NO   | PRI | NULL              |
| ID_Paciente            | int         | NO   | MUL | NULL              |
| ID_Usuario_Asignado    | int         | YES  |     | NULL              |
| Tipo_Asignacion        | varchar(50) | NO   | MUL | NULL              |
| Estado_Asignacion      | varchar(20) | NO   | MUL | ACTIVA            |
| Fecha_Asignacion       | datetime    | NO   | MUL | NULL              |
...
```

✅ **SI VES ESTO, PASO 1 COMPLETADO**

---

---

## PASO 2: IMPLEMENTAR OPTOMETRY SERVICE

### Lo que harás:
Llenar los métodos vacíos (`TODO`) en OptometryLimboServiceImpl

### 2.1 - Abre el archivo

```
vision-optometry-service/src/main/java/upiicsa/dev/serviciooptometria/
    service/impl/OptometryLimboServiceImpl.java
```

### 2.2 - Busca el primer TODO

Debería verse así:

```java
@Override
public AsignarOptometristaResponseDTO asignarOptometrista(
    AsignarOptometristaRequestDTO request) {
    // TODO: Implementar asignación de optometrista
    return null;
}
```

### 2.3 - Reemplaza COMPLETAMENTE por esto:

```java
@Override
public AsignarOptometristaResponseDTO asignarOptometrista(
    AsignarOptometristaRequestDTO request) {
    
    try {
        // 1. Obtener un optometrista disponible
        List<Sujeto> optometristasDisponibles = sujetoRepository
            .findAll()
            .stream()
            .filter(s -> {
                // Buscar en perfilLaboral que sea OPTOMETRISTA
                Optional<Perfil_Laboral> perfil = perfilRepository
                    .findByIdSujeto(s.getIdSujeto());
                return perfil.isPresent() && 
                       perfil.get().getIdRol() == 2; // ID_Rol para OPTOMETRISTA
            })
            .filter(s -> {
                // Buscar en EstadoUsuario que esté DISPONIBLE
                Optional<Estado_Usuario> estado = estadoUsuarioRepository
                    .findByIdSujeto(s.getIdSujeto());
                return estado.isPresent() && 
                       "DISPONIBLE".equals(estado.get().getEstado());
            })
            .limit(1)
            .toList();
        
        if (optometristasDisponibles.isEmpty()) {
            return AsignarOptometristaResponseDTO.builder()
                .exito(false)
                .mensaje("No hay optometristas disponibles")
                .build();
        }
        
        Sujeto optometristaAsignado = optometristasDisponibles.get(0);
        
        // 2. Actualizar estado a OCUPADO
        Estado_Usuario estado = estadoUsuarioRepository
            .findByIdSujeto(optometristaAsignado.getIdSujeto())
            .get();
        estado.setEstado("OCUPADO");
        estado.setFechaActualizacion(LocalDateTime.now());
        estadoUsuarioRepository.save(estado);
        
        // 3. Registrar en auditoría (Historial_Asignaciones se hace en LIMBO)
        
        // 4. Retornar respuesta positiva
        return AsignarOptometristaResponseDTO.builder()
            .exito(true)
            .idOptometrista(optometristaAsignado.getIdSujeto())
            .nombreOptometrista(optometristaAsignado.getNombre())
            .apellidoOptometrista(optometristaAsignado.getApellidoPaterno())
            .mensaje("Optometrista asignado exitosamente")
            .build();
            
    } catch (Exception e) {
        log.error("Error asignando optometrista: ", e);
        return AsignarOptometristaResponseDTO.builder()
            .exito(false)
            .mensaje("Error: " + e.getMessage())
            .build();
    }
}
```

### 2.4 - Busca el segundo TODO

```java
@Override
public List<OptometristaDTO> obtenerOptometristasDisponibles() {
    // TODO: Obtener lista de optometristas disponibles
    return null;
}
```

### 2.5 - Reemplaza COMPLETAMENTE por esto:

```java
@Override
public List<OptometristaDTO> obtenerOptometristasDisponibles() {
    try {
        return sujetoRepository
            .findAll()
            .stream()
            .filter(s -> {
                Optional<Perfil_Laboral> perfil = perfilRepository
                    .findByIdSujeto(s.getIdSujeto());
                return perfil.isPresent() && perfil.get().getIdRol() == 2;
            })
            .filter(s -> {
                Optional<Estado_Usuario> estado = estadoUsuarioRepository
                    .findByIdSujeto(s.getIdSujeto());
                return estado.isPresent() && 
                       "DISPONIBLE".equals(estado.get().getEstado());
            })
            .map(s -> OptometristaDTO.builder()
                .idSujeto(s.getIdSujeto())
                .nombre(s.getNombre())
                .apellidoPaterno(s.getApellidoPaterno())
                .build())
            .toList();
            
    } catch (Exception e) {
        log.error("Error obteniendo optometristas: ", e);
        return new ArrayList<>();
    }
}
```

### 2.6 - Busca el tercer TODO

```java
@Override
public Map<String, Object> obtenerEspecificacionesLentes(Long idExamen) {
    // TODO: Obtener especificaciones de lentes del examen
    return null;
}
```

### 2.7 - Reemplaza COMPLETAMENTE por esto:

```java
@Override
public Map<String, Object> obtenerEspecificacionesLentes(Long idExamen) {
    try {
        return examenRepository
            .findById(idExamen)
            .map(Examen::getEspecificacionesLentes)
            .orElse(new HashMap<>());
            
    } catch (Exception e) {
        log.error("Error obteniendo especificaciones: ", e);
        return new HashMap<>();
    }
}
```

### 2.8 - Verifica que compilar

```bash
cd vision-optometry-service
mvn clean compile
```

**Resultado esperado:**
```
[INFO] BUILD SUCCESS
```

✅ **SI VES BUILD SUCCESS, PASO 2 COMPLETADO**

---

---

## PASO 3: IMPLEMENTAR SALES SERVICE

### Lo que harás:
Llenar los métodos vacíos en SalesLimboServiceImpl

### 3.1 - Abre el archivo

```
vision-sales-service/src/main/java/upiicsa/dev/serviciovendedor/
    service/impl/SalesLimboServiceImpl.java
```

### 3.2 - Busca el primer TODO

```java
@Override
public AsignarAsesorResponseDTO asignarAsesor(
    AsignarAsesorRequestDTO request) {
    // TODO: Implementar asignación de asesor
    return null;
}
```

### 3.3 - Reemplaza COMPLETAMENTE por esto:

```java
@Override
public AsignarAsesorResponseDTO asignarAsesor(
    AsignarAsesorRequestDTO request) {
    
    try {
        // 1. Obtener un asesor disponible
        List<Sujeto> asesoresDisponibles = sujetoRepository
            .findAll()
            .stream()
            .filter(s -> {
                Optional<Perfil_Laboral> perfil = perfilRepository
                    .findByIdSujeto(s.getIdSujeto());
                // ID_Rol = 3 es ASESOR_VENTAS (ajusta según tu BD)
                return perfil.isPresent() && 
                       perfil.get().getIdRol() == 3;
            })
            .filter(s -> {
                Optional<Estado_Usuario> estado = estadoUsuarioRepository
                    .findByIdSujeto(s.getIdSujeto());
                return estado.isPresent() && 
                       "DISPONIBLE".equals(estado.get().getEstado());
            })
            .limit(1)
            .toList();
        
        if (asesoresDisponibles.isEmpty()) {
            return AsignarAsesorResponseDTO.builder()
                .exito(false)
                .mensaje("No hay asesores disponibles")
                .build();
        }
        
        Sujeto asesorAsignado = asesoresDisponibles.get(0);
        
        // 2. Actualizar estado a OCUPADO
        Estado_Usuario estado = estadoUsuarioRepository
            .findByIdSujeto(asesorAsignado.getIdSujeto())
            .get();
        estado.setEstado("OCUPADO");
        estado.setFechaActualizacion(LocalDateTime.now());
        estadoUsuarioRepository.save(estado);
        
        // 3. Retornar respuesta
        return AsignarAsesorResponseDTO.builder()
            .exito(true)
            .idAsesor(asesorAsignado.getIdSujeto())
            .nombreAsesor(asesorAsignado.getNombre())
            .apellidoAsesor(asesorAsignado.getApellidoPaterno())
            .mensaje("Asesor asignado exitosamente")
            .build();
            
    } catch (Exception e) {
        log.error("Error asignando asesor: ", e);
        return AsignarAsesorResponseDTO.builder()
            .exito(false)
            .mensaje("Error: " + e.getMessage())
            .build();
    }
}
```

### 3.4 - Busca el segundo TODO

```java
@Override
public List<AsesorDTO> obtenerAsesoresDisponibles() {
    // TODO: Obtener lista de asesores disponibles
    return null;
}
```

### 3.5 - Reemplaza COMPLETAMENTE por esto:

```java
@Override
public List<AsesorDTO> obtenerAsesoresDisponibles() {
    try {
        return sujetoRepository
            .findAll()
            .stream()
            .filter(s -> {
                Optional<Perfil_Laboral> perfil = perfilRepository
                    .findByIdSujeto(s.getIdSujeto());
                return perfil.isPresent() && perfil.get().getIdRol() == 3;
            })
            .filter(s -> {
                Optional<Estado_Usuario> estado = estadoUsuarioRepository
                    .findByIdSujeto(s.getIdSujeto());
                return estado.isPresent() && 
                       "DISPONIBLE".equals(estado.get().getEstado());
            })
            .map(s -> AsesorDTO.builder()
                .idSujeto(s.getIdSujeto())
                .nombre(s.getNombre())
                .apellidoPaterno(s.getApellidoPaterno())
                .build())
            .toList();
            
    } catch (Exception e) {
        log.error("Error obteniendo asesores: ", e);
        return new ArrayList<>();
    }
}
```

### 3.6 - Busca el tercer TODO

```java
@Override
public Map<String, Object> obtenerExamenConEspecificaciones(Long idExamen) {
    // TODO: Obtener examen con especificaciones desde Optometry
    return null;
}
```

### 3.7 - Reemplaza COMPLETAMENTE por esto:

```java
@Override
public Map<String, Object> obtenerExamenConEspecificaciones(Long idExamen) {
    try {
        // Llamar a Optometry Service para obtener especificaciones
        String url = "http://localhost:8001/api/limbo/examen-especificaciones/" + idExamen;
        
        Map<String, Object> respuesta = restTemplate.getForObject(
            url,
            Map.class
        );
        
        return respuesta != null ? respuesta : new HashMap<>();
        
    } catch (Exception e) {
        log.error("Error obteniendo examen con especificaciones: ", e);
        return new HashMap<>();
    }
}
```

### 3.8 - Verifica que compilar

```bash
cd vision-sales-service
mvn clean compile
```

**Resultado esperado:**
```
[INFO] BUILD SUCCESS
```

✅ **SI VES BUILD SUCCESS, PASO 3 COMPLETADO**

---

---

## PASO 4: IMPLEMENTAR WORKSHOP SERVICE

### Lo que harás:
Llenar los métodos vacíos en WorkshopLimboServiceImpl

### 4.1 - Abre el archivo

```
vision-workshop-service/src/main/java/upiicsa/dev/serviciotallerbiselador/
    service/impl/WorkshopLimboServiceImpl.java
```

### 4.2 - Busca el primer TODO

```java
@Override
public AsignarOrdenTallerResponseDTO asignarOrdenATaller(
    AsignarOrdenTallerRequestDTO request) {
    // TODO: Implementar creación de orden para técnicos
    return null;
}
```

### 4.3 - Reemplaza COMPLETAMENTE por esto:

```java
@Override
public AsignarOrdenTallerResponseDTO asignarOrdenATaller(
    AsignarOrdenTallerRequestDTO request) {
    
    try {
        // 1. Crear Orden_Trabajo
        Orden_Trabajo orden = new Orden_Trabajo();
        orden.setIdVenta(request.getIdVenta());
        orden.setIdExamen(request.getIdExamen());
        orden.setEstadoTaller("PENDIENTE");
        orden.setPrioridad(request.getPrioridad() != null ? 
            request.getPrioridad() : 1);
        orden.setCreadoPor(request.getCreadoPor());
        
        Orden_Trabajo ordenGuardada = ordenTrabajoRepository.save(orden);
        
        // 2. Contar técnicos disponibles
        List<Sujeto> tecnicosDisponibles = sujetoRepository
            .findAll()
            .stream()
            .filter(s -> {
                Optional<Perfil_Laboral> perfil = perfilRepository
                    .findByIdSujeto(s.getIdSujeto());
                // ID_Rol = 4 es TECNICO_TALLER (ajusta según tu BD)
                return perfil.isPresent() && 
                       perfil.get().getIdRol() == 4;
            })
            .filter(s -> {
                Optional<Estado_Usuario> estado = estadoUsuarioRepository
                    .findByIdSujeto(s.getIdSujeto());
                return estado.isPresent() && 
                       "DISPONIBLE".equals(estado.get().getEstado());
            })
            .toList();
        
        // 3. Marcar técnicos como notificados (opcional: actualizar estado)
        for (Sujeto tecnico : tecnicosDisponibles) {
            Estado_Usuario estado = estadoUsuarioRepository
                .findByIdSujeto(tecnico.getIdSujeto())
                .get();
            // Podrías dejar como DISPONIBLE o cambiar a algo intermedio
        }
        
        // 4. Retornar respuesta
        return AsignarOrdenTallerResponseDTO.builder()
            .exito(true)
            .idOrden(ordenGuardada.getIdOrden())
            .totalTecnicos(tecnicosDisponibles.size())
            .mensaje("Orden creada y disponible para técnicos")
            .build();
            
    } catch (Exception e) {
        log.error("Error asignando orden a taller: ", e);
        return AsignarOrdenTallerResponseDTO.builder()
            .exito(false)
            .mensaje("Error: " + e.getMessage())
            .build();
    }
}
```

### 4.4 - Busca el segundo TODO

```java
@Override
public List<TecnicoDTO> obtenerTecnicosDisponibles() {
    // TODO: Obtener lista de técnicos disponibles
    return null;
}
```

### 4.5 - Reemplaza COMPLETAMENTE por esto:

```java
@Override
public List<TecnicoDTO> obtenerTecnicosDisponibles() {
    try {
        return sujetoRepository
            .findAll()
            .stream()
            .filter(s -> {
                Optional<Perfil_Laboral> perfil = perfilRepository
                    .findByIdSujeto(s.getIdSujeto());
                return perfil.isPresent() && perfil.get().getIdRol() == 4;
            })
            .filter(s -> {
                Optional<Estado_Usuario> estado = estadoUsuarioRepository
                    .findByIdSujeto(s.getIdSujeto());
                return estado.isPresent() && 
                       "DISPONIBLE".equals(estado.get().getEstado());
            })
            .map(s -> TecnicoDTO.builder()
                .idSujeto(s.getIdSujeto())
                .nombre(s.getNombre())
                .apellidoPaterno(s.getApellidoPaterno())
                .build())
            .toList();
            
    } catch (Exception e) {
        log.error("Error obteniendo técnicos: ", e);
        return new ArrayList<>();
    }
}
```

### 4.6 - Busca el tercer TODO

```java
@Override
public Map<String, Object> obtenerDetalleOrdenPorTecnico(Long idOrden) {
    // TODO: Obtener orden con especificaciones de fabricación
    return null;
}
```

### 4.7 - Reemplaza COMPLETAMENTE por esto:

```java
@Override
public Map<String, Object> obtenerDetalleOrdenPorTecnico(Long idOrden) {
    try {
        Orden_Trabajo orden = ordenTrabajoRepository
            .findById(idOrden)
            .orElse(null);
        
        if (orden == null) {
            return new HashMap<>();
        }
        
        // Obtener especificaciones desde Optometry Service
        String url = "http://localhost:8001/api/limbo/examen-especificaciones/" 
            + orden.getIdExamen();
        
        Map<String, Object> especificaciones = restTemplate
            .getForObject(url, Map.class);
        
        // Construir respuesta completa
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("idOrden", orden.getIdOrden());
        respuesta.put("idExamen", orden.getIdExamen());
        respuesta.put("idVenta", orden.getIdVenta());
        respuesta.put("estadoTaller", orden.getEstadoTaller());
        respuesta.put("prioridad", orden.getPrioridad());
        respuesta.put("especificaciones", especificaciones);
        
        return respuesta;
        
    } catch (Exception e) {
        log.error("Error obteniendo detalle de orden: ", e);
        return new HashMap<>();
    }
}
```

### 4.8 - Verifica que compilar

```bash
cd vision-workshop-service
mvn clean compile
```

**Resultado esperado:**
```
[INFO] BUILD SUCCESS
```

✅ **SI VES BUILD SUCCESS, PASO 4 COMPLETADO**

---

---

## PASO 5: COMPILAR TODO

### Lo que harás:
Compilar cada servicio completamente (con JAR)

### 5.1 - Compilar LIMBO

```bash
cd vison-component-orchestrator
mvn clean install -DskipTests
```

**Espera a ver:**
```
[INFO] BUILD SUCCESS
[INFO] Collecting: vison-component-orchestrator/target/ServicioLimbo-0.0.1-SNAPSHOT.jar
```

### 5.2 - Compilar Optometry

```bash
cd vision-optometry-service
mvn clean install -DskipTests
```

**Espera a ver:**
```
[INFO] BUILD SUCCESS
[INFO] Collecting: vision-optometry-service/target/servicio-optometria-*.jar
```

### 5.3 - Compilar Sales

```bash
cd vision-sales-service
mvn clean install -DskipTests
```

**Espera a ver:**
```
[INFO] BUILD SUCCESS
[INFO] Collecting: vision-sales-service/target/servicio-vendedor-*.jar
```

### 5.4 - Compilar Workshop

```bash
cd vision-workshop-service
mvn clean install -DskipTests
```

**Espera a ver:**
```
[INFO] BUILD SUCCESS
[INFO] Collecting: vision-workshop-service/target/servicio-taller-*.jar
```

✅ **SI LOS 4 DICEN BUILD SUCCESS, PASO 5 COMPLETADO**

---

---

## PASO 6: LEVANTAR MICROSERVICIOS

### Lo que harás:
Iniciar los 4 servicios en orden

### ⚠️ IMPORTANTE: Orden de levantamiento

Levanta en este orden (abrir 4 terminales diferentes):

```
1. LIMBO (8000) ← primero
2. Optometry (8001)
3. Sales (8002)
4. Workshop (8003)
```

### 6.1 - Terminal 1: LIMBO

```bash
# En la carpeta raíz del proyecto
cd vison-component-orchestrator

# Ejecutar JAR
java -jar target/ServicioLimbo-0.0.1-SNAPSHOT.jar
```

**Debería ver:**
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_|\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::

2026-05-27 XX:XX:XX.XXX  INFO 1234 --- main] upiicsa.dev.ServicioLimbo.ServicioLimboApplication

Started ServicioLimboApplication in X.XXX seconds
```

**Si ves esto, LIMBO levantó correctamente ✅**

### 6.2 - Terminal 2: Optometry

```bash
# En otra terminal (terminal nueva)
cd vision-optometry-service

# Ejecutar JAR (el nombre puede variar según tu versión)
java -jar target/servicio-optometria-1.0.0.jar
```

**Debería ver algo similar a LIMBO pero con puerto 8001**

**Si ves "Started ServicioOptometria..." en los logs, está correcto ✅**

### 6.3 - Terminal 3: Sales

```bash
# En otra terminal (terminal nueva)
cd vision-sales-service

# Ejecutar JAR
java -jar target/servicio-vendedor-1.0.0.jar
```

**Si ves "Started Servicio..." en los logs, está correcto ✅**

### 6.4 - Terminal 4: Workshop

```bash
# En otra terminal (terminal nueva)
cd vision-workshop-service

# Ejecutar JAR
java -jar target/servicio-taller-1.0.0.jar
```

**Si ves "Started Servicio..." en los logs, está correcto ✅**

### 6.5 - Verifica que los 4 levantaron

Abre otra terminal y verifica puertos:

```bash
# En Windows
netstat -ano | findstr :8000
netstat -ano | findstr :8001
netstat -ano | findstr :8002
netstat -ano | findstr :8003
```

**Debería ver una línea por cada puerto (LISTENING)**

```bash
# En Linux/Mac
lsof -i :8000
lsof -i :8001
lsof -i :8002
lsof -i :8003
```

✅ **SI LOS 4 PUERTOS ESCUCHAN, PASO 6 COMPLETADO**

---

---

## PASO 7: PROBAR FLUJOS COMPLETOS

### Lo que harás:
Ejecutar los 3 flujos completos de LIMBO

### ⚠️ IMPORTANTE: Data en BD

Antes de probar, asegúrate de que tienes:
- ✅ Al menos 1 paciente en tabla `Sujeto`
- ✅ Al menos 1 optometrista en `Sujeto` + `Perfil_Laboral`
- ✅ Al menos 1 asesor en `Sujeto` + `Perfil_Laboral`
- ✅ Al menos 1 técnico en `Sujeto` + `Perfil_Laboral`

Si no los tienes, inserta datos de prueba:

```sql
-- Insertar paciente
INSERT INTO Sujeto (Nombre, Apellido_Paterno, Apellido_Materno, CURP, Genero, ID_Estatus)
VALUES ('Juan', 'Pérez', 'García', 'PEGJ860101HDFRXN01', 'M', 1);

-- Insertar optometrista
INSERT INTO Sujeto (Nombre, Apellido_Paterno, Apellido_Materno, Genero, ID_Estatus)
VALUES ('Dr. Carlos', 'López', 'Ramírez', 'M', 1);
INSERT INTO Perfil_Laboral (ID_Sujeto, ID_Rol, ID_Sucursal, Fecha_Ingreso)
VALUES (LAST_INSERT_ID(), 2, 1, NOW()); -- 2 = OPTOMETRISTA

-- Insertar asesor
INSERT INTO Sujeto (Nombre, Apellido_Paterno, Apellido_Materno, Genero, ID_Estatus)
VALUES ('Ana', 'García', 'Ruiz', 'F', 1);
INSERT INTO Perfil_Laboral (ID_Sujeto, ID_Rol, ID_Sucursal, Fecha_Ingreso)
VALUES (LAST_INSERT_ID(), 3, 1, NOW()); -- 3 = ASESOR

-- Insertar técnico
INSERT INTO Sujeto (Nombre, Apellido_Paterno, Apellido_Materno, Genero, ID_Estatus)
VALUES ('Miguel', 'Sánchez', 'López', 'M', 1);
INSERT INTO Perfil_Laboral (ID_Sujeto, ID_Rol, ID_Sucursal, Fecha_Ingreso)
VALUES (LAST_INSERT_ID(), 4, 1, NOW()); -- 4 = TECNICO

-- Insertar estados iniciales (DISPONIBLE para todos)
INSERT INTO Estado_Usuario (ID_Sujeto, Estado)
VALUES (2, 'DISPONIBLE'); -- Optometrista
INSERT INTO Estado_Usuario (ID_Sujeto, Estado)
VALUES (3, 'DISPONIBLE'); -- Asesor
INSERT INTO Estado_Usuario (ID_Sujeto, Estado)
VALUES (4, 'DISPONIBLE'); -- Técnico
```

### 7.1 - Prueba FLUJO 1: Asignar Optometrista

Abre terminal nueva y ejecuta:

```bash
curl -X POST http://localhost:8000/api/limbo/asignar-optometrista \
  -H "Content-Type: application/json" \
  -d '{
    "idPaciente": 1,
    "nombrePaciente": "Juan",
    "apellidoPaciente": "Pérez",
    "curpPaciente": "PEGJ860101HDFRXN01",
    "genero": "M",
    "fechaAsignacion": "2026-05-27T10:00:00",
    "motivo": "Revisión oftalmológica",
    "creadoPor": "ADMIN"
  }'
```

**Esperas ver:**
```json
{
  "exito": true,
  "idAsignacion": 1,
  "idOptometrista": 2,
  "nombreOptometrista": "Dr. Carlos",
  "apellidoOptometrista": "López",
  "mensaje": "Optometrista asignado..."
}
```

**Si ves `"exito": true`, ✅ FLUJO 1 FUNCIONA**

### 7.2 - Prueba FLUJO 2: Consulta Finalizada

```bash
curl -X POST http://localhost:8000/api/limbo/procesar-consulta-finalizada \
  -H "Content-Type: application/json" \
  -d '{
    "idExamen": 1,
    "idPaciente": 1,
    "idOptometrista": 2,
    "tipoExamen": "COMPLETO",
    "resultados": {
      "presion_ocular": 18,
      "agudeza_visual": "20/20"
    },
    "especificacionesLentes": {
      "material": "Policarbonato",
      "tipo_lente": "BIFOCAL",
      "esfera_od": -2.5,
      "esfera_oi": -2.0,
      "cilindro_od": -0.5,
      "cilindro_oi": -0.25
    },
    "fechaConsulta": "2026-05-27T11:00:00",
    "creadoPor": "OPT001"
  }'
```

**Esperas ver:**
```json
{
  "exito": true,
  "idAsignacion": 1,
  "idAsesor": 3,
  "nombreAsesor": "Ana",
  "apellidoAsesor": "García",
  "mensaje": "Asesor asignado..."
}
```

**Si ves `"exito": true`, ✅ FLUJO 2 FUNCIONA**

### 7.3 - Prueba FLUJO 3: Venta Finalizada

```bash
curl -X POST http://localhost:8000/api/limbo/procesar-venta-finalizada \
  -H "Content-Type: application/json" \
  -d '{
    "idVenta": 1,
    "idPaciente": 1,
    "idAsesor": 3,
    "totalVenta": 1500.00,
    "creadoPor": "ASESOR001"
  }'
```

**Esperas ver:**
```json
{
  "exito": true,
  "idOrden": 1,
  "totalTecnicos": 1,
  "mensaje": "Orden creada..."
}
```

**Si ves `"exito": true`, ✅ FLUJO 3 FUNCIONA**

### 7.4 - Prueba AUDITORÍA: Ver Historial

```bash
curl http://localhost:8000/api/limbo/historial/1
```

**Esperas ver:**
```json
[
  {
    "idHistorial": 1,
    "idPaciente": 1,
    "tipoAsignacion": "OPTOMETRISTA",
    "estadoAsignacion": "COMPLETADA"
  },
  {
    "idHistorial": 2,
    "idPaciente": 1,
    "tipoAsignacion": "ASESOR",
    "estadoAsignacion": "ACTIVA"
  },
  {
    "idHistorial": 3,
    "idPaciente": 1,
    "tipoAsignacion": "TECNICO",
    "estadoAsignacion": "ACTIVA"
  }
]
```

✅ **SI VES LOS 3 REGISTROS, AUDITORÍA FUNCIONA**

---

---

## ✅ RESUMEN FINAL

Si completaste todos los pasos:

| Paso | Status |
|------|--------|
| 1. Base de datos | ✅ Tabla Historial_Asignaciones creada |
| 2. Optometry Service | ✅ Métodos implementados |
| 3. Sales Service | ✅ Métodos implementados |
| 4. Workshop Service | ✅ Métodos implementados |
| 5. Compilar | ✅ 4 JARs generados |
| 6. Levantar | ✅ 4 puertos escuchando |
| 7. Probar | ✅ 3 flujos funcionando |

**RESULTADO: LIMBO FUNCIONA COMPLETAMENTE EN TU LOCAL** 🎉

---

## 🚨 SI ALGO NO FUNCIONA

### Error: "Connection refused: 8001"
```
❌ Problema: Optometry no está levantado
✅ Solución: Verifica Terminal 2, debería estar corriendo
```

### Error: "Table doesn't exist"
```
❌ Problema: No ejecutaste el SQL del Paso 1
✅ Solución: Ejecuta el CREATE TABLE en MySQL
```

### Error: "NullPointerException"
```
❌ Problema: Falta data en BD
✅ Solución: Inserta datos de prueba del Paso 7
```

### Error: "Port 8000 already in use"
```
❌ Problema: LIMBO ya está corriendo
✅ Solución: Mata el proceso o espera a que termine
```

---

**¡Adelante! Tú tienes el control 💪**
