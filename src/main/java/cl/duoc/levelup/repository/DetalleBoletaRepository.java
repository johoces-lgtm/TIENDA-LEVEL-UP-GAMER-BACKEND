package cl.duoc.levelup.repository;

import cl.duoc.levelup.model.DetalleBoleta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DetalleBoletaRepository extends JpaRepository<DetalleBoleta, Long> {

    List<DetalleBoleta> findByBoleta_IdOrderByIdAsc(Long boletaId);
}