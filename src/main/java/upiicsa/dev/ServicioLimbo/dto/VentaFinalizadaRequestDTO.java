package upiicsa.dev.ServicioLimbo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VentaFinalizadaRequestDTO {
    private Integer idVenta;
    private Integer idPaciente;
    private Integer idAsesor;
    private Double totalVenta;
    private String creadoPor;
}
