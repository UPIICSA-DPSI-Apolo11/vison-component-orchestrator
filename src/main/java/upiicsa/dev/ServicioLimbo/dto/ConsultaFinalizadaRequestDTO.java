package upiicsa.dev.ServicioLimbo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsultaFinalizadaRequestDTO {
    private Integer idExamen;
    private Integer idPaciente;
    private Integer idOptometrista;
    private String tipoExamen;
    private Map<String, Object> resultados;
    private LocalDateTime fechaConsulta;
    private String creadoPor;
}
