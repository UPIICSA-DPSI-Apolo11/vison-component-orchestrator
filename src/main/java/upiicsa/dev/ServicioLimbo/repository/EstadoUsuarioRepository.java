package upiicsa.dev.ServicioLimbo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import upiicsa.dev.ServicioLimbo.entity.EstadoUsuario;
import java.util.Optional;
import java.util.List;

@Repository
public interface EstadoUsuarioRepository extends JpaRepository<EstadoUsuario, Integer> {
    Optional<EstadoUsuario> findByIdSujeto(Integer idSujeto);
    List<EstadoUsuario> findByEstado(String estado);
}
