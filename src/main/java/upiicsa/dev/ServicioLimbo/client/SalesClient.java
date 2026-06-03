package upiicsa.dev.ServicioLimbo.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import upiicsa.dev.ServicioLimbo.dto.AsignarAsesorResponseDTO;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class SalesClient {

    @Value("${services.sales.url}")
    private String salesUrl;

    private final RestTemplate restTemplate;

    public SalesClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public AsignarAsesorResponseDTO asignarAsesor(Long idPaciente, Long idExamen) {
        try {
            String url = salesUrl + "/limbo/asignar-asesor";
            
            Map<String, Object> body = new HashMap<>();
            body.put("idPaciente", idPaciente);
            body.put("idExamen", idExamen);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            
            AsignarAsesorResponseDTO response = restTemplate.postForObject(
                url,
                entity,
                AsignarAsesorResponseDTO.class
            );
            
            log.info("Asesor asignado: {}", response);
            return response;
        } catch (Exception e) {
            log.error("Error al asignar asesor", e);
            return AsignarAsesorResponseDTO.builder()
                .exito(false)
                .mensaje("Error al asignar asesor: " + e.getMessage())
                .build();
        }
    }

    public Map<String, Object> obtenerAsesoresDisponibles() {
        try {
            String url = salesUrl + "/limbo/asesores-disponibles";
            
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            
            log.info("Asesores disponibles obtenidos");
            return response;
        } catch (Exception e) {
            log.error("Error al obtener asesores disponibles", e);
            return new HashMap<>();
        }
    }

    public void actualizarEstadoAsesor(Long idAsesor, String estado) {
        try {
            String url = salesUrl + "/limbo/actualizar-estado-asesor";
            
            Map<String, Object> body = new HashMap<>();
            body.put("idAsesor", idAsesor);
            body.put("estado", estado);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            
            restTemplate.postForObject(url, entity, Map.class);
            
            log.info("Estado del asesor {} actualizado a {}", idAsesor, estado);
        } catch (Exception e) {
            log.error("Error al actualizar estado del asesor", e);
        }
    }

    public Map<String, Object> obtenerExamenPorPaciente(Long idPaciente) {
        try {
            String url = salesUrl + "/limbo/examen-paciente/" + idPaciente;
            
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            
            log.info("Examen del paciente {} obtenido", idPaciente);
            return response;
        } catch (Exception e) {
            log.error("Error al obtener examen del paciente", e);
            return new HashMap<>();
        }
    }
}
