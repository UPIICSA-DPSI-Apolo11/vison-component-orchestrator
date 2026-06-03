package upiicsa.dev.ServicioLimbo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import upiicsa.dev.ServicioLimbo.entity.HistorialAsignacion;
import java.util.List;

@Repository
public interface HistorialAsignacionRepository extends JpaRepository<HistorialAsignacion, Integer> {
    List<HistorialAsignacion> findByIdPaciente(Integer idPaciente);
    List<HistorialAsignacion> findByIdUsuarioAsignado(Integer idUsuarioAsignado);
    List<HistorialAsignacion> findByTipoAsignacion(String tipoAsignacion);
    List<HistorialAsignacion> findByEstadoAsignacion(String estadoAsignacion);
    List<HistorialAsignacion> findByIdPacienteAndTipoAsignacion(Integer idPaciente, String tipoAsignacion);
    List<HistorialAsignacion> findByIdPacienteOrderByFechaAsignacionDesc(Integer idPaciente);
}
