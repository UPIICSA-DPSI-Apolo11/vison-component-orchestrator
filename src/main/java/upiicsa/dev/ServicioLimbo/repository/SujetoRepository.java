package upiicsa.dev.ServicioLimbo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import upiicsa.dev.ServicioLimbo.entity.Sujeto;
import java.util.Optional;

@Repository
public interface SujetoRepository extends JpaRepository<Sujeto, Integer> {
    Optional<Sujeto> findByNombreAndApellidoPaterno(String nombre, String apellidoPaterno);
}
