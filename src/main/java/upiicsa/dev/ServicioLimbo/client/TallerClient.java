package upiicsa.dev.ServicioLimbo.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class TallerClient {

    @Value("${services.workshop.url}")
    private String tallerUrl;

    private final RestTemplate restTemplate;

    public TallerClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Obtiene órdenes terminadas del taller
     * GET /api/ordenes-terminadas
     * 
     * @return Lista de órdenes con Estado_Taller = "TERMINADO"
     */
    public List<Map<String, Object>> obtenerOrdenesTerminadas() {
        try {
            String url = tallerUrl + "/ordenes-terminadas";
            
            // TODO: Implementar llamada a Técnico Biselador
            log.info("Consultando órdenes terminadas en taller");
            return new java.util.ArrayList<>();
        } catch (Exception e) {
            log.error("Error al obtener órdenes terminadas", e);
            return new java.util.ArrayList<>();
        }
    }

    /**
     * Crea una nueva orden pendiente en el taller
     * POST /api/crear-orden
     * 
     * @param idVenta ID de la venta
     * @param idExamen ID del examen con especificaciones
     * @return Respuesta de creación
     */
    public Map<String, Object> crearOrdenPendiente(Long idVenta, Long idExamen) {
        try {
            String url = tallerUrl + "/crear-orden";
            
            Map<String, Object> body = new HashMap<>();
            body.put("idVenta", idVenta);
            body.put("idExamen", idExamen);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            
            // TODO: Implementar llamada a Técnico Biselador
            log.info("Creando orden pendiente en taller: Venta={}, Examen={}", idVenta, idExamen);
            return new HashMap<>();
        } catch (Exception e) {
            log.error("Error al crear orden pendiente", e);
            return new HashMap<>();
        }
    }

    /**
     * Notifica al taller que una orden fue entregada
     * PUT /api/orden-entregada/{idOrden}
     * 
     * @param idOrden ID de la orden
     * @return Respuesta de actualización
     */
    public Map<String, Object> notificarOrdenEntregada(Long idOrden) {
        try {
            String url = tallerUrl + "/orden-entregada/" + idOrden;
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<String> entity = new HttpEntity<>("", headers);
            
            // TODO: Implementar llamada a Técnico Biselador
            log.info("Notificando orden entregada: {}", idOrden);
            return new HashMap<>();
        } catch (Exception e) {
            log.error("Error al notificar orden entregada", e);
            return new HashMap<>();
        }
    }
}
