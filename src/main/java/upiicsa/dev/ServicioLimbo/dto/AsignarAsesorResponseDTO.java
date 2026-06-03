package upiicsa.dev.ServicioLimbo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AsignarAsesorResponseDTO {
    private Long idAsignacion;
    private Long idAsesor;
    private String nombreAsesor;
    private String apellidoAsesor;
    private String mensaje;
    private Boolean exito;
}
