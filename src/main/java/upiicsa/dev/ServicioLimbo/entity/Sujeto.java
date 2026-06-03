package upiicsa.dev.ServicioLimbo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "Sujeto")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sujeto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_Sujeto")
    private Integer idSujeto;

    @Column(name = "Nombre")
    private String nombre;

    @Column(name = "Apellido_Paterno")
    private String apellidoPaterno;

    @Column(name = "Apellido_Materno")
    private String apellidoMaterno;

    @Column(name = "CURP")
    private String curp;

    @Column(name = "Fecha_Nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "Genero")
    private String genero;

    @Column(name = "ID_Estatus")
    private Integer idEstatus;

    @Column(name = "Creado_Por")
    private String creadoPor;

    @Column(name = "Fecha_Creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "Modificado_Por")
    private String modificadoPor;

    @Column(name = "Fecha_Modificacion")
    private LocalDateTime fechaModificacion;
}
