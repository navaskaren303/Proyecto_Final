package Parcial.edu.java.controlador;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import Parcial.edu.java.modelo.Rol;
import Parcial.edu.java.modelo.Usuario;
import Parcial.edu.java.servicio.IRolServicio;
import Parcial.edu.java.servicio.IUsuarioServicio;

@Controller
@RequestMapping("/usuarios")
public class UsuarioControlador {

    private static final String VISTA_LISTA = "views/usuario/usuario";
    private static final String VISTA_FORM = "views/usuario/form_usuario";
    private static final int CLAVE_MIN = 6;
    private static final Pattern CORREO = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    @Autowired
    private IUsuarioServicio usuarioServicio;

    @Autowired
    private IRolServicio rolServicio;

    @GetMapping("")
    public String listar(Model model, Principal principal) {
        model.addAttribute("listaUsuarios", usuarioServicio.listar());
        model.addAttribute("loginActual", principal.getName());
        return VISTA_LISTA;
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        Usuario usuario = new Usuario();
        usuario.setIdRol(new Rol());
        return formulario(model, usuario);
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("usuario") Usuario usuario,
                          @RequestParam(value = "confirmarClave", required = false) String confirmarClave,
                          Model model, RedirectAttributes ra) {
        usuario.setIdUsuario(0); 
        normalizar(usuario);
        Rol rol = rolServicio.buscarId(usuario.getIdRol().getIdRol());

        List<String> errores = validar(usuario, rol, confirmarClave, true);
        if (!errores.isEmpty()) {
            model.addAttribute("errores", errores);
            return formulario(model, usuario);
        }

        usuario.setIdRol(rol);
        usuarioServicio.guardar(usuario); 
        ra.addFlashAttribute("exitoMsg", "Usuario creado correctamente.");
        return "redirect:/usuarios";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        Usuario existente = usuarioServicio.buscarId(id);
        if (existente == null) {
            ra.addFlashAttribute("errorMsg", "El usuario no existe.");
            return "redirect:/usuarios";
        }
        
        Usuario copia = new Usuario(existente.getIdUsuario(), existente.getNombre(), existente.getCorreo(),
                existente.getLogin(), "", existente.getIdRol());
        return formulario(model, copia);
    }

    @PostMapping("/actualizar")
    public String actualizar(@ModelAttribute("usuario") Usuario usuario,
                             @RequestParam(value = "confirmarClave", required = false) String confirmarClave,
                             Model model, Principal principal, RedirectAttributes ra) {
        Usuario existente = usuarioServicio.buscarId(usuario.getIdUsuario());
        if (existente == null) {
            ra.addFlashAttribute("errorMsg", "El usuario no existe.");
            return "redirect:/usuarios";
        }

        normalizar(usuario);
        Rol rol = rolServicio.buscarId(usuario.getIdRol().getIdRol());

        List<String> errores = validar(usuario, rol, confirmarClave, false);

        boolean esElMismo = existente.getLogin().equals(principal.getName());
        if (esElMismo && !existente.getLogin().equals(usuario.getLogin())) {
            errores.add("No puede cambiar su propio login mientras tiene la sesión abierta.");
        }
        if (esElMismo && rol != null && existente.getIdRol() != null
                && existente.getIdRol().getIdRol() != rol.getIdRol()) {
            errores.add("No puede cambiar su propio rol.");
        }

        if (!errores.isEmpty()) {
            model.addAttribute("errores", errores);
            return formulario(model, usuario);
        }

        existente.setNombre(usuario.getNombre());
        existente.setCorreo(usuario.getCorreo());
        existente.setLogin(usuario.getLogin());
        existente.setIdRol(rol);
        
        usuarioServicio.actualizar(existente, usuario.getClave());

        ra.addFlashAttribute("exitoMsg", "Usuario actualizado correctamente.");
        return "redirect:/usuarios";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, Principal principal, RedirectAttributes ra) {
        Usuario usuario = usuarioServicio.buscarId(id);
        if (usuario == null) {
            ra.addFlashAttribute("errorMsg", "El usuario no existe.");
        } else if (usuario.getLogin().equals(principal.getName())) {
            ra.addFlashAttribute("errorMsg", "No puede eliminar su propio usuario.");
        } else {
            try {
                usuarioServicio.eliminar(id);
                ra.addFlashAttribute("exitoMsg", "Usuario eliminado correctamente.");
            } catch (DataAccessException e) {
                ra.addFlashAttribute("errorMsg", "No se pudo eliminar el usuario.");
            }
        }
        return "redirect:/usuarios";
    }


    private String formulario(Model model, Usuario usuario) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("roles", rolServicio.listar());
        return VISTA_FORM;
    }

    private void normalizar(Usuario u) {
        u.setNombre(recortar(u.getNombre()));
        u.setCorreo(recortar(u.getCorreo()));
        u.setLogin(recortar(u.getLogin()));
        u.setClave(u.getClave() == null ? "" : u.getClave()); 
        if (u.getIdRol() == null) {
            u.setIdRol(new Rol());
        }
    }

    private String recortar(String s) {
        return s == null ? "" : s.trim();
    }

    private List<String> validar(Usuario u, Rol rol, String confirmarClave, boolean esNuevo) {
        List<String> errores = new ArrayList<>();

        if (u.getNombre().isEmpty()) {
            errores.add("El nombre es obligatorio.");
        } else if (u.getNombre().length() > 100) {
            errores.add("El nombre no puede superar los 100 caracteres.");
        }

        if (u.getCorreo().isEmpty()) {
            errores.add("El correo es obligatorio.");
        } else if (u.getCorreo().length() > 100 || !CORREO.matcher(u.getCorreo()).matches()) {
            errores.add("El correo no tiene un formato válido (máximo 100 caracteres).");
        } else {
            Usuario otro = usuarioServicio.buscarPorCorreo(u.getCorreo());
            if (otro != null && otro.getIdUsuario() != u.getIdUsuario()) {
                errores.add("Ya existe un usuario con ese correo.");
            }
        }

        if (u.getLogin().isEmpty()) {
            errores.add("El login es obligatorio.");
        } else if (u.getLogin().length() < 3 || u.getLogin().length() > 50 || u.getLogin().matches(".*\\s.*")) {
            errores.add("El login debe tener entre 3 y 50 caracteres y no puede contener espacios.");
        } else {
            Usuario otro = usuarioServicio.buscarPorLogin(u.getLogin());
            if (otro != null && otro.getIdUsuario() != u.getIdUsuario()) {
                errores.add("Ya existe un usuario con ese login.");
            }
        }

        boolean hayClave = !u.getClave().isEmpty();
        if (esNuevo && !hayClave) {
            errores.add("La contraseña es obligatoria.");
        }
        if (hayClave) {
            if (u.getClave().length() < CLAVE_MIN) {
                errores.add("La contraseña debe tener al menos " + CLAVE_MIN + " caracteres.");
            }
            if (!u.getClave().equals(confirmarClave)) {
                errores.add("La contraseña y su confirmación no coinciden.");
            }
        }

        if (rol == null) {
            errores.add("Debe seleccionar un rol válido.");
        }

        return errores;
    }
}
