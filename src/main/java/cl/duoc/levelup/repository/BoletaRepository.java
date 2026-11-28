package cl.duoc.levelup.repository;

import cl.duoc.levelup.model.Boleta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {
}