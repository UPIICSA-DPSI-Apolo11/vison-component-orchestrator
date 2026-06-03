package upiicsa.dev.ServicioLimbo.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import upiicsa.dev.ServicioLimbo.dto.AsignarOptometristaRequestDTO;
import upiicsa.dev.ServicioLimbo.dto.AsignarOptometristaResponseDTO;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class OptometryClient {

    @Value("${services.optometry.url}")
    private String optometryUrl;

    private final RestTemplate restTemplate;

    public OptometryClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public AsignarOptometristaResponseDTO asignarOptometrista(AsignarOptometristaRequestDTO request) {
        try {
            String url = optometryUrl + "/limbo/asignar-optometrista";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<AsignarOptometristaRequestDTO> entity = new HttpEntity<>(request, headers);
            
            AsignarOptometristaResponseDTO response = restTemplate.postForObject(
                url,
                entity,
                AsignarOptometristaResponseDTO.class
            );
            
            log.info("Optometrista asignado: {}", response);
            return response;
        } catch (Exception e) {
            log.error("Error al asignar optometrista", e);
            return AsignarOptometristaResponseDTO.builder()
                .exito(false)
                .mensaje("Error al asignar optometrista: " + e.getMessage())
                .build();
        }
    }

    public Map<String, Object> obtenerOptometristasDisponibles() {
        try {
            String url = optometryUrl + "/limbo/optometristas-disponibles";
            
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            
            log.info("Optometristas disponibles obtenidos");
            return response;
        } catch (Exception e) {
            log.error("Error al obtener optometristas disponibles", e);
            return new HashMap<>();
        }
    }

    public void actualizarEstadoOptometrista(Long idOptometrista, String estado) {
        try {
            String url = optometryUrl + "/limbo/actualizar-estado-optometrista";
            
            Map<String, Object> body = new HashMap<>();
            body.put("idOptometrista", idOptometrista);
            body.put("estado", estado);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            
            restTemplate.postForObject(url, entity, Map.class);
            
            log.info("Estado del optometrista {} actualizado a {}", idOptometrista, estado);
        } catch (Exception e) {
            log.error("Error al actualizar estado del optometrista", e);
        }
    }
}
