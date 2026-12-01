package Parcial.edu.java.controlador;

import java.security.Principal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import Parcial.edu.java.modelo.Usuario;
import Parcial.edu.java.servicio.IUsuarioServicio;

@Controller
public class LoginControlador {

    @Autowired
    private IUsuarioServicio usuarioServicio;

    @GetMapping("/login")
    public String mostrarLogin(@RequestParam(value = "error", required = false) String error, Model model) {
        if (error != null) {
            model.addAttribute("errorMsg", "Usuario o contraseña incorrectos.");
        }
        return "login";
    }

    @GetMapping("/inicio")
    public String inicio(Model model, Principal principal) {
        cargarDatosSesion(model, principal);
        return "inicio";
    }

    @GetMapping("/cambiar-password")
    public String vistaCambiarPassword(Model model, Principal principal) {
        cargarDatosSesion(model, principal);
        return "cambiar-password";
    }

    @PostMapping("/cambiar-password")
    public String procesarCambioPassword(
            @RequestParam("claveActual") String claveActual,
            @RequestParam("claveNueva") String claveNueva,
            @RequestParam("confirmarClave") String confirmarClave,
            Model model,
            Principal principal) {

        cargarDatosSesion(model, principal);

        if (claveNueva.length() < 6) {
            model.addAttribute("errorMsg", "La nueva contraseña debe tener al menos 6 caracteres.");
            return "cambiar-password";
        }

        if (!claveNueva.equals(confirmarClave)) {
            model.addAttribute("errorMsg", "La nueva contraseña y su confirmación no coinciden.");
            return "cambiar-password";
        }

        boolean actualizada = usuarioServicio.cambiarContrasena(principal.getName(), claveActual, claveNueva);
        if (!actualizada) {
            model.addAttribute("errorMsg", "La contraseña actual no es correcta.");
            return "cambiar-password";
        }

        model.addAttribute("exitoMsg", "Contraseña actualizada correctamente.");
        return "cambiar-password";
    }

    @GetMapping("/despedida")
    public String despedida(Model model) {
        model.addAttribute("mensajeDespedida", "Has cerrado sesión correctamente.");
        return "logout";
    }

    private void cargarDatosSesion(Model model, Principal principal) {
        if (principal != null) {
            Usuario usuario = usuarioServicio.buscarPorLogin(principal.getName());
            model.addAttribute("usuarioActual", usuario);
            model.addAttribute("loginActual", principal.getName());
        }
        String fechaHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        model.addAttribute("fechaHoraActual", fechaHora);
    }
}