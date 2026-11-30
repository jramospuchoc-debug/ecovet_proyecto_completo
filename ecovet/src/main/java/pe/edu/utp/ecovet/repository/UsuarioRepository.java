package pe.edu.utp.ecovet.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.ecovet.model.Usuario;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, String> {
    Optional<Usuario> findByDni(String dni);
    Optional<Usuario> findByUsername(String username);
    boolean existsByDni(String dni);
}