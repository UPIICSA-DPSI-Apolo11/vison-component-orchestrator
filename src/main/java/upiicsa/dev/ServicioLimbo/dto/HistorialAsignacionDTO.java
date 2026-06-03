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
public class HistorialAsignacionDTO {
    private Long idHistorial;
    private Long idPaciente;
    private Long idUsuarioAsignado;
    private String tipoAsignacion;
    private String estadoAsignacion;
    private LocalDateTime fechaAsignacion;
    private LocalDateTime fechaFinalizacion;
    private String rolUsuario;
    private String motivo;
    private String notas;
}
