package upiicsa.dev.ServicioLimbo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "Historial_Asignaciones")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistorialAsignacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_Historial")
    private Integer idHistorial;

    @Column(name = "ID_Paciente")
    private Integer idPaciente;

    @Column(name = "ID_Usuario_Asignado")
    private Integer idUsuarioAsignado;

    @Column(name = "Tipo_Asignacion")
    private String tipoAsignacion; // OPTOMETRISTA, ASESOR, TECNICO

    @Column(name = "Estado_Asignacion")
    private String estadoAsignacion; // ACTIVA, COMPLETADA, CANCELADA

    @Column(name = "Fecha_Asignacion")
    private LocalDateTime fechaAsignacion;

    @Column(name = "Fecha_Finalizacion")
    private LocalDateTime fechaFinalizacion;

    @Column(name = "Rol_Usuario")
    private String rolUsuario; // OPTOMETRISTA, ASESOR_VENTAS, TECNICO_TALLER

    @Column(name = "Motivo")
    private String motivo; // Por qué se hizo la asignación

    @Column(name = "Notas")
    private String notas;

    @Column(name = "Creado_Por")
    private String creadoPor;

    @Column(name = "Fecha_Creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "Modificado_Por")
    private String modificadoPor;

    @Column(name = "Fecha_Modificacion")
    private LocalDateTime fechaModificacion;
}
