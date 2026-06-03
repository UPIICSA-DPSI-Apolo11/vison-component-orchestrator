package upiicsa.dev.ServicioLimbo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AsignarOrdenTallerResponseDTO {
    private Long idOrden;
    private String mensaje;
    private Boolean exito;
    private Integer totalTecnicos;
}
