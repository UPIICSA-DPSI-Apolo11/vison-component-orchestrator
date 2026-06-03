# 🎯 LIMBO - Sistema de Orquestación de Componentes SIGCAO

## 📖 Resumen

**LIMBO** es el sistema central de orquestación que automatiza y rastrea todo el flujo de pacientes en SIGCAO:

- **Asesor de Ventas** registra paciente
- **LIMBO** busca **Optometrista** disponible y lo asigna
- **Optometrista** realiza examen y presiona "Finalizado"
- **LIMBO** busca **Asesor** disponible y lo asigna (con datos del examen en read-only)
- **Asesor** termina venta
- **LIMBO** crea **Orden** para todos los **Técnicos de Taller**
- **Técnico** selecciona orden (se quita automáticamente de los otros)

**Todo esto se rastrea en un historial completo para auditoría.**

---

## 🏗️ Estructura del Proyecto

```
vison-component-orchestrator/
├── src/main/java/upiicsa/dev/ServicioLimbo/
│   ├── entity/                 # Entidades JPA
│   │   ├── HistorialAsignacion
│   │   ├── EstadoUsuario
│   │   └── Sujeto
│   ├── repository/             # Repositorios JPA
│   ├── dto/                    # Objetos de transferencia
│   ├── service/                # Lógica de negocio
│   ├── client/                 # Clientes HTTP
│   ├── controller/             # Endpoints REST
│   ├── config/                 # Configuración
│   └── ServicioLimboApplication.java
├── vision-optometry-service-develop/
│   └── controller/
│       └── OptometryLimboController  # ← Nuevo
├── vision-sales-service/
│   └── controller/
│       └── SalesLimboController     # ← Nuevo
├── vision-workshop-service/
│   └── controller/
│       └── WorkshopLimboController  # ← Nuevo
├── docs/
│   └── LIMBO_MIGRATIONS.sql
├── pom.xml                     # ← Actualizado
├── QUICK_START.md              # Inicio rápido
├── LIMBO_IMPLEMENTATION_SUMMARY.md  # Resumen técnico
├── LIMBO_INTEGRATION_GUIDE.md  # Guía de integración
└── LIMBO_INSTALLATION_GUIDE.md # Instalación paso a paso
```

---

## 🚀 Inicio Rápido (5 minutos)

### 1. Migraciones de Base de Datos
```bash
mysql -u root -p sigcao < docs/LIMBO_MIGRATIONS.sql
```

### 2. Compilar
```bash
mvn clean install -DskipTests
```

### 3. Ejecutar Servicios (4 terminales)
```bash
# Terminal 1 - Optometry (Puerto 8001)
cd vision-optometry-service-develop && mvn spring-boot:run

# Terminal 2 - Sales (Puerto 8002)
cd vision-sales-service && mvn spring-boot:run

# Terminal 3 - Workshop (Puerto 8003)
cd vision-workshop-service && mvn spring-boot:run

# Terminal 4 - LIMBO (Puerto 8000)
mvn spring-boot:run
```

### 4. Probar
```bash
curl http://localhost:8000/api/limbo/health
```

---

## 📋 Componentes Implementados

### ✅ ServicioLimbo (Principal)
- **Entidades:** HistorialAsignacion, EstadoUsuario, Sujeto
- **Repositorios:** 3 (acceso a BD)
- **DTOs:** 8 (comunicación inter-servicios)
- **Clientes:** OptometryClient, SalesClient, WorkshopClient
- **Servicio:** LimboService + LimboServiceImpl (toda la lógica)
- **Controlador:** LimboController (endpoints REST)
- **Config:** RestTemplateConfig, application.yaml

### ✅ OptometryLimboController/Service
- `GET /limbo/optometristas-disponibles`
- `POST /limbo/asignar-optometrista`
- `POST /limbo/actualizar-estado-optometrista`

### ✅ SalesLimboController/Service
- `GET /limbo/asesores-disponibles`
- `POST /limbo/asignar-asesor`
- `GET /limbo/examen-paciente/{id}`
- `POST /limbo/actualizar-estado-asesor`

### ✅ WorkshopLimboController/Service
- `GET /limbo/tecnicos-disponibles`
- `POST /limbo/crear-orden-compartida`
- `POST /limbo/tecnico-selecciona-orden`
- `POST /limbo/actualizar-estado-tecnico`

---

## 🔄 Tres Flujos Principales

### **Flujo 1: Asignación Optometrista**
```
POST /api/limbo/asignar-optometrista
→ Busca optometrista disponible
→ Lo asigna al paciente
→ Registra en historial
→ Cambia estado a OCUPADO
```

### **Flujo 2: Derivación a Asesor**
```
POST /api/limbo/procesar-consulta-finalizada
→ Marca optometrista como COMPLETADO
→ Busca asesor disponible
→ Lo asigna al paciente
→ Le envía datos del examen
→ Registra en historial
```

### **Flujo 3: Orden de Taller**
```
POST /api/limbo/procesar-venta-finalizada
→ Marca asesor como COMPLETADO
→ Crea orden
→ La asigna a TODOS los técnicos
→ Cuando técnico selecciona → se quita de otros
```

---

## 📊 Base de Datos

### Nueva Tabla: Historial_Asignaciones
```sql
ID_Historial       → Identificador único
ID_Paciente        → Quién es el paciente
ID_Usuario_Asignado → A quién se asigna
Tipo_Asignacion    → OPTOMETRISTA | ASESOR | TECNICO
Estado_Asignacion  → ACTIVA | COMPLETADA | CANCELADA
Fecha_Asignacion   → Cuándo se asignó
Fecha_Finalizacion → Cuándo terminó
Rol_Usuario        → ROL de quien se asigna
Motivo             → Por qué se asigna
Creado_Por         → Quién inició (para auditoría)
```

---

## 📚 Documentación

| Archivo | Propósito |
|---------|-----------|
| **QUICK_START.md** | 5 minutos para empezar |
| **LIMBO_IMPLEMENTATION_SUMMARY.md** | Resumen técnico completo |
| **LIMBO_INTEGRATION_GUIDE.md** | Detalles de integración |
| **LIMBO_INSTALLATION_GUIDE.md** | Instalación paso a paso |
| **docs/LIMBO_MIGRATIONS.sql** | Script de base de datos |

---

## 🔌 Puertos

| Servicio | Puerto | Ruta |
|----------|--------|------|
| LIMBO | 8000 | `/api/limbo` |
| Optometry | 8001 | `/api` |
| Sales | 8002 | `/api` |
| Workshop | 8003 | `/api` |

---

## 💾 Dependencias Agregadas

```xml
<!-- Spring Boot Data JPA -->
<spring-boot-starter-data-jpa>

<!-- MySQL Driver -->
<mysql-connector-java>

<!-- Lombok (annotations) -->
<lombok>

<!-- Spring Web (REST) -->
<spring-boot-starter-web>
```

---

## ✨ Características Clave

✅ **Orquestación Automática** - Gestiona flujos sin intervención manual
✅ **Auditoría Completa** - Rastrea quién hizo qué y cuándo
✅ **Estados en Tiempo Real** - Cada usuario sabe su estado
✅ **Búsqueda Inteligente** - Encuentra disponibles automáticamente
✅ **Órdenes Compartidas** - Todos ven, uno selecciona
✅ **Historial Persistente** - Para análisis y reportes
✅ **Transaccional** - Garantiza integridad de datos

---

## 🔍 Monitoreo y Debugging

### Verificar que LIMBO funciona
```bash
curl http://localhost:8000/api/limbo/health
```

### Ver historial de un paciente
```bash
curl http://localhost:8000/api/limbo/historial/1
```

### Monitorear logs en tiempo real
```bash
# En la terminal donde corre LIMBO
# Los logs mostrarán cada acción
```

### Consultar base de datos
```sql
SELECT * FROM Historial_Asignaciones WHERE ID_Paciente = 1;
```

---

## 📝 TODO (Complementar en otros servicios)

Los servicios satélites tienen estructura lista. Necesitan:

- [ ] OptometryLimboServiceImpl: Implementar métodos (conectar a BD local)
- [ ] SalesLimboServiceImpl: Implementar métodos (conectar a BD local)
- [ ] WorkshopLimboServiceImpl: Implementar métodos (conectar a BD local)

Todos los TODOs están marcados en los archivos.

---

## 🎯 Próximos Pasos

1. **Ejecutar migraciones de BD**
   ```bash
   mysql -u root -p sigcao < docs/LIMBO_MIGRATIONS.sql
   ```

2. **Compilar todo**
   ```bash
   mvn clean install -DskipTests
   ```

3. **Ejecutar en 4 terminales**
   - Terminal 1: vision-optometry-service-develop
   - Terminal 2: vision-sales-service
   - Terminal 3: vision-workshop-service
   - Terminal 4: . (LIMBO principal)

4. **Probar los flujos** (ver LIMBO_INSTALLATION_GUIDE.md)

5. **Completar métodos TODO** en servicios satélites

---

## 📞 Soporte

Si tienes dudas:
1. Lee **QUICK_START.md** (inicio rápido)
2. Consulta **LIMBO_INTEGRATION_GUIDE.md** (detalles técnicos)
3. Sigue **LIMBO_INSTALLATION_GUIDE.md** (paso a paso)
4. Revisa los logs en las terminales

---

## 📄 Licencia y Notas

**LIMBO v1.0** - Sistema de Orquestación SIGCAO
**Estado:** Implementado y listo para integración

Desarrollado con:
- ☕ Java 17
- 🌱 Spring Boot 4.0.5
- 🗄️ MySQL
- 📦 Maven

---

**¡Listo para llevar SIGCAO al siguiente nivel!** 🚀
