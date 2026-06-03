package upiicsa.dev.ServicioLimbo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AsignarOptometristaRequestDTO {
    private Integer idPaciente;
    private String nombrePaciente;
    private String apellidoPaciente;
    private String curpPaciente;
    private String genero;
    private LocalDateTime fechaAsignacion;
    private String motivo; // Razón por la que se asigna
    private String creadoPor;
}
