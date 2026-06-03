package upiicsa.dev.ServicioLimbo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AsignarOptometristaResponseDTO {
    private Long idAsignacion;
    private Long idOptometrista;
    private String nombreOptometrista;
    private String apellidoOptometrista;
    private String mensaje;
    private Boolean exito;
}
