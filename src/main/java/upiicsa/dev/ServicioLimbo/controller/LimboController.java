package upiicsa.dev.ServicioLimbo.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import upiicsa.dev.ServicioLimbo.dto.*;
import upiicsa.dev.ServicioLimbo.service.LimboService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/limbo")
public class LimboController {

    private final LimboService limboService;

    public LimboController(LimboService limboService) {
        this.limboService = limboService;
    }

    /**
     * FLUJO 1: Asesor registra paciente y presiona botón
     * LIMBO busca optometrista disponible
     */
    @PostMapping("/asignar-optometrista")
    public ResponseEntity<?> asignarOptometrista(
            @RequestBody AsignarOptometristaRequestDTO request) {
        try {
            log.info("Endpoint: asignar-optometrista - Paciente: {}", request.getIdPaciente());
            
            AsignarOptometristaResponseDTO response = limboService.asignarOptometrista(request);
            
            if (response.getExito()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.NO_CONTENT).body(response);
            }
        } catch (Exception e) {
            log.error("Error en asignar-optometrista", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(crearErrorResponse("Error al asignar optometrista: " + e.getMessage()));
        }
    }

    /**
     * FLUJO 2: Optometrista finaliza examen
     * LIMBO busca asesor disponible
     */
    @PostMapping("/procesar-consulta-finalizada")
    public ResponseEntity<?> procesarConsultaFinalizada(
            @RequestBody ConsultaFinalizadaRequestDTO request) {
        try {
            log.info("Endpoint: procesar-consulta-finalizada - Paciente: {}", request.getIdPaciente());
            
            AsignarAsesorResponseDTO response = limboService.procesarConsultaFinalizada(request);
            
            if (response.getExito()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.NO_CONTENT).body(response);
            }
        } catch (Exception e) {
            log.error("Error en procesar-consulta-finalizada", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(crearErrorResponse("Error al procesar consulta: " + e.getMessage()));
        }
    }

    /**
     * FLUJO 3: Asesor finaliza venta
     * LIMBO crea orden para todos los técnicos
     */
    @PostMapping("/procesar-venta-finalizada")
    public ResponseEntity<?> procesarVentaFinalizada(
            @RequestBody VentaFinalizadaRequestDTO request) {
        try {
            log.info("Endpoint: procesar-venta-finalizada - Paciente: {}", request.getIdPaciente());
            
            AsignarOrdenTallerResponseDTO response = limboService.procesarVentaFinalizada(request);
            
            if (response.getExito()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        } catch (Exception e) {
            log.error("Error en procesar-venta-finalizada", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(crearErrorResponse("Error al procesar venta: " + e.getMessage()));
        }
    }

    /**
     * Obtener historial completo de asignaciones de un paciente
     */
    @GetMapping("/historial/{idPaciente}")
    public ResponseEntity<?> obtenerHistorialPaciente(
            @PathVariable Long idPaciente) {
        try {
            log.info("Endpoint: historial - Paciente: {}", idPaciente);
            
            List<HistorialAsignacionDTO> historial = limboService.obtenerHistorialPorPaciente(idPaciente);
            
            Map<String, Object> response = new HashMap<>();
            response.put("exito", true);
            response.put("idPaciente", idPaciente);
            response.put("totalAsignaciones", historial.size());
            response.put("historial", historial);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error en obtener historial", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(crearErrorResponse("Error al obtener historial: " + e.getMessage()));
        }
    }

    /**
     * Obtener detalles de una asignación específica
     */
    @GetMapping("/asignacion/{idHistorial}")
    public ResponseEntity<?> obtenerDetalleAsignacion(
            @PathVariable Long idHistorial) {
        try {
            log.info("Endpoint: asignacion - ID: {}", idHistorial);
            
            HistorialAsignacionDTO asignacion = limboService.obtenerDetalleAsignacion(idHistorial);
            
            if (asignacion != null) {
                Map<String, Object> response = new HashMap<>();
                response.put("exito", true);
                response.put("asignacion", asignacion);
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(crearErrorResponse("Asignación no encontrada"));
            }
        } catch (Exception e) {
            log.error("Error en obtener detalle asignación", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(crearErrorResponse("Error al obtener asignación: " + e.getMessage()));
        }
    }

    /**
     * Obtener estado de un usuario
     */
    @GetMapping("/estado-usuario/{idSujeto}")
    public ResponseEntity<?> obtenerEstadoUsuario(
            @PathVariable Integer idSujeto) {
        try {
            log.info("Endpoint: estado-usuario - Sujeto: {}", idSujeto);
            
            String estado = limboService.obtenerEstadoUsuario(idSujeto);
            
            Map<String, Object> response = new HashMap<>();
            response.put("exito", true);
            response.put("idSujeto", idSujeto);
            response.put("estado", estado);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error en obtener estado usuario", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(crearErrorResponse("Error al obtener estado: " + e.getMessage()));
        }
    }

    /**
     * Health check
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "ServicioLimbo");
        response.put("message", "LIMBO Orquestador en funcionamiento");
        return ResponseEntity.ok(response);
    }

    private Map<String, Object> crearErrorResponse(String mensaje) {
        Map<String, Object> response = new HashMap<>();
        response.put("exito", false);
        response.put("mensaje", mensaje);
        return response;
    }
}
