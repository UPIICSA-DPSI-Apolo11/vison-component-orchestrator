package upiicsa.dev.ServicioLimbo.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import upiicsa.dev.ServicioLimbo.dto.AsignarOrdenTallerResponseDTO;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class WorkshopClient {

    @Value("${services.workshop.url}")
    private String workshopUrl;

    private final RestTemplate restTemplate;

    public WorkshopClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public AsignarOrdenTallerResponseDTO asignarOrdenATodasLosTecnicos(
            Long idVenta, 
            Long idExamen, 
            String especificaciones) {
        try {
            String url = workshopUrl + "/limbo/crear-orden-compartida";
            
            Map<String, Object> body = new HashMap<>();
            body.put("idVenta", idVenta);
            body.put("idExamen", idExamen);
            body.put("especificaciones", especificaciones);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            
            AsignarOrdenTallerResponseDTO response = restTemplate.postForObject(
                url,
                entity,
                AsignarOrdenTallerResponseDTO.class
            );
            
            log.info("Orden de taller asignada: {}", response);
            return response;
        } catch (Exception e) {
            log.error("Error al asignar orden de taller", e);
            return AsignarOrdenTallerResponseDTO.builder()
                .exito(false)
                .mensaje("Error al asignar orden de taller: " + e.getMessage())
                .build();
        }
    }

    public Map<String, Object> obtenerTecnicosDisponibles() {
        try {
            String url = workshopUrl + "/limbo/tecnicos-disponibles";
            
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            
            log.info("Técnicos disponibles obtenidos");
            return response;
        } catch (Exception e) {
            log.error("Error al obtener técnicos disponibles", e);
            return new HashMap<>();
        }
    }

    public void actualizarEstadoTecnico(Long idTecnico, String estado) {
        try {
            String url = workshopUrl + "/limbo/actualizar-estado-tecnico";
            
            Map<String, Object> body = new HashMap<>();
            body.put("idTecnico", idTecnico);
            body.put("estado", estado);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            
            restTemplate.postForObject(url, entity, Map.class);
            
            log.info("Estado del técnico {} actualizado a {}", idTecnico, estado);
        } catch (Exception e) {
            log.error("Error al actualizar estado del técnico", e);
        }
    }
}
