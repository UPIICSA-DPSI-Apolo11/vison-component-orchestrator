# ⚡ AHORA MISMO - Prueba Rápida LIMBO + SALES

**Lo que harás en los próximos 10 minutos**

---

## 🎬 ACCIÓN INMEDIATA

### Abre 2 Terminales

**Terminal A:** LIMBO
```bash
cd d:\8Vo Semestre\Diseño de proyecto (pilar)\LIMBO\vison-component-orchestrator
java -jar target/ServicioLimbo-0.0.1-SNAPSHOT.jar
```

Espera a ver:
```
Started ServicioLimboApplication
```

---

**Terminal B:** SALES
```bash
cd d:\8Vo Semestre\Diseño de proyecto (pilar)\LIMBO\vison-component-orchestrator\vision-sales-service
java -jar target/servicio-vendedor-*.jar
```

Espera a ver:
```
Started Servicio...
```

---

## 🧪 PRUEBA RÁPIDA

**Terminal C:** Ejecuta CURL

```bash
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

---

## ✅ Qué esperar

**Debería ver JSON como:**
```json
{
  "exito": true,
  "idAsignacion": 1,
  "idAsesor": 3,
  "nombreAsesor": "Ana",
  "mensaje": "Asesor asignado..."
}
```

---

## ❌ Si hay error

**Error #1:** "Connection refused"
```
→ Sales no está levantado
→ Revisa Terminal B, debería tener logs
```

**Error #2:** "No hay asesores disponibles"
```
→ Falta data en BD
→ Inserta un asesor en MySQL
```

**Error #3:** "500 error"
```
→ Implementación incompleta
→ Revisa que copiaste TODO el código
```

---

## ¿Qué ves?

Cuéntame:
1. ¿Qué respuesta recibiste?
2. ¿Hay errores en los logs?
3. ¿Qué dice exactamente?

Con eso debuggeamos rápido 🔍
