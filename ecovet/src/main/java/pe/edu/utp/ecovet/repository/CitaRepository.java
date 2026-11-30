package pe.edu.utp.ecovet.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.ecovet.model.Cita;
import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    List<Cita> findByDniCliente(String dniCliente);
}