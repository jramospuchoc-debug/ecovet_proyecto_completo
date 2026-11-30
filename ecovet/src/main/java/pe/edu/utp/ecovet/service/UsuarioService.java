package pe.edu.utp.ecovet.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.ecovet.model.Usuario;
import pe.edu.utp.ecovet.repository.UsuarioRepository;

import java.util.Optional;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario registrarCliente(Usuario usuario) {
        usuario.setPerfil("CLIENTE");
        if (usuario.getUsername() == null || usuario.getUsername().isBlank()) {
            usuario.setUsername(usuario.getDni());
        }
        return usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> autenticar(String usernameOrDni, String password) {
        Optional<Usuario> user = usuarioRepository.findByDni(usernameOrDni);
        if (user.isEmpty()) {
            user = usuarioRepository.findByUsername(usernameOrDni);
        }
        if (user.isPresent() && user.get().getPassword().equals(password)) {
            return user;
        }
        return Optional.empty();
    }

    @Transactional(readOnly = true)
    public boolean existeDni(String dni) {
        return usuarioRepository.existsByDni(dni);
    }
}