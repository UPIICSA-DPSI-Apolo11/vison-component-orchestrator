package upiicsa.dev.ServicioLimbo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "Estado_Usuario")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EstadoUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_Estado_Usuario")
    private Integer idEstadoUsuario;

    @Column(name = "ID_Sujeto")
    private Integer idSujeto;

    @Column(name = "Estado")
    private String estado; // DISPONIBLE, OCUPADO, FUERA

    @Column(name = "Fecha_Actualizacion")
    private LocalDateTime fechaActualizacion;
}
