package pe.edu.utp.ecovet.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import pe.edu.utp.ecovet.model.Cita;
import pe.edu.utp.ecovet.model.Usuario;
import pe.edu.utp.ecovet.repository.CitaRepository;
import pe.edu.utp.ecovet.service.CitaService;
import pe.edu.utp.ecovet.service.UsuarioService;

import java.util.List;
import java.util.Optional;

@Controller
public class WebController {

    private final CitaService citaService;
    private final CitaRepository citaRepository;
    private final UsuarioService usuarioService;

    public WebController(CitaService citaService, CitaRepository citaRepository, UsuarioService usuarioService) {
        this.citaService = citaService;
        this.citaRepository = citaRepository;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/")
    public String inicio(Model model, HttpSession session) {
        model.addAttribute("cita", new Cita());
        model.addAttribute("usuarioSesion", session.getAttribute("usuarioLogueado"));
        model.addAttribute("rolSesion", session.getAttribute("rolLogueado"));
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // FORMULARIO DE REGISTRO DE CLIENTE
    @GetMapping("/registro")
    public String verRegistro(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "registro";
    }

    // PROCESAR REGISTRO
    @PostMapping("/registro")
    public String procesarRegistro(@Valid @ModelAttribute("usuario") Usuario usuario, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "registro";
        }
        if (usuarioService.existeDni(usuario.getDni())) {
            model.addAttribute("errorDni", "El DNI ingresado ya se encuentra registrado.");
            return "registro";
        }
        usuarioService.registrarCliente(usuario);
        return "redirect:/login?registrado=true";
    }

    // PROCESAR LOGIN DESDE BASE DE DATOS
    @PostMapping("/login")
    public String procesarLogin(@RequestParam String username, 
                                @RequestParam String password, 
                                HttpSession session, 
                                Model model) {
        
        // 1. Acceso Personal Administrador por defecto
        if ("admin".equals(username) && "123".equals(password)) {
            session.setAttribute("usuarioLogueado", "Administrador Ecovet");
            session.setAttribute("rolLogueado", "PERSONAL");
            return "redirect:/dashboard";
        }

        // 2. Autenticación contra la tabla 'usuarios' en MySQL
        Optional<Usuario> usuarioOpt = usuarioService.autenticar(username, password);
        if (usuarioOpt.isPresent()) {
            Usuario u = usuarioOpt.get();
            session.setAttribute("usuarioLogueado", u.getNombres() + " " + u.getApellidos());
            session.setAttribute("dniClienteLogueado", u.getDni());
            session.setAttribute("rolLogueado", u.getPerfil() != null ? u.getPerfil() : "CLIENTE");

            if ("PERSONAL".equals(u.getPerfil())) {
                return "redirect:/dashboard";
            } else {
                return "redirect:/mis-mascotas";
            }
        }

        model.addAttribute("error", "DNI / Usuario o Contraseña incorrectos.");
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {
        if (!"PERSONAL".equals(session.getAttribute("rolLogueado"))) {
            return "redirect:/login";
        }
        model.addAttribute("citas", citaService.listarTodas());
        return "dashboard";
    }

    // VISTA MIS MASCOTAS VINCULADA AL DNI DEL USUARIO LOGUEADO
    @GetMapping("/mis-mascotas")
    public String misMascotas(Model model, HttpSession session) {
        String rol = (String) session.getAttribute("rolLogueado");
        if (!"CLIENTE".equals(rol) && !"PERSONAL".equals(rol)) {
            return "redirect:/login";
        }

        String dniCliente = (String) session.getAttribute("dniClienteLogueado");
        List<Cita> misMascotas = citaRepository.findByDniCliente(dniCliente);

        model.addAttribute("misMascotas", misMascotas);
        model.addAttribute("nombreCliente", session.getAttribute("usuarioLogueado"));
        model.addAttribute("dniCliente", dniCliente);
        model.addAttribute("nuevaMascota", new Cita());
        return "mis_mascotas";
    }

    // REGISTRAR MASCOTA DIRECTAMENTE DESDE EL PANEL DEL CLIENTE
    @PostMapping("/guardar-mi-mascota")
    public String guardarMiMascota(@ModelAttribute("nuevaMascota") Cita cita, HttpSession session) {
        String dniCliente = (String) session.getAttribute("dniClienteLogueado");
        if (dniCliente != null) {
            cita.setDniCliente(dniCliente);
            cita.setEstadoSpa("Recepción");
            cita.setProgresoPorcentaje(10);
            citaService.guardar(cita);
        }
        return "redirect:/mis-mascotas";
    }

    @GetMapping("/nuevo")
    public String nuevaCita(Model model, HttpSession session) {
        if (!"PERSONAL".equals(session.getAttribute("rolLogueado"))) {
            return "redirect:/login";
        }
        model.addAttribute("cita", new Cita());
        return "formulario_cita";
    }

    @PostMapping("/guardar")
    public String guardarCita(@Valid @ModelAttribute("cita") Cita cita, BindingResult result, HttpSession session) {
        if (result.hasErrors()) {
            return "formulario_cita";
        }
        citaService.guardar(cita);
        
        String rol = (String) session.getAttribute("rolLogueado");
        if ("CLIENTE".equals(rol)) {
            return "redirect:/mis-mascotas";
        }
        return "redirect:/dashboard";
    }

    @GetMapping("/editar/{id}")
    public String editarCita(@PathVariable Long id, Model model, HttpSession session) {
        if (!"PERSONAL".equals(session.getAttribute("rolLogueado"))) {
            return "redirect:/login";
        }
        Cita cita = citaService.buscarPorId(id).orElse(new Cita());
        model.addAttribute("cita", cita);
        return "formulario_cita";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarCita(@PathVariable Long id, HttpSession session) {
        if (!"PERSONAL".equals(session.getAttribute("rolLogueado"))) {
            return "redirect:/login";
        }
        citaService.eliminar(id);
        return "redirect:/dashboard";
    }
}