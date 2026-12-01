package Parcial.edu.java.controlador;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import Parcial.edu.java.modelo.Rol;
import Parcial.edu.java.servicio.IRolServicio;

@Controller
@RequestMapping("/roles")
public class RolControlador {

    private static final String VISTA_LISTA = "views/rol/rol";
    private static final String VISTA_FORM = "views/rol/form_rol";

    @Autowired
    private IRolServicio rolServicio;

    @GetMapping("")
    public String listar(Model model) {
        model.addAttribute("listaRoles", rolServicio.listar());
        return VISTA_LISTA;
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("rol", new Rol());
        return VISTA_FORM;
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("rol") Rol rol, Model model, RedirectAttributes ra) {
        rol.setIdRol(0); 
        normalizar(rol);

        List<String> errores = validar(rol);
        if (!errores.isEmpty()) {
            model.addAttribute("errores", errores);
            return VISTA_FORM;
        }

        rolServicio.guardar(rol);
        ra.addFlashAttribute("exitoMsg", "Rol creado correctamente.");
        return "redirect:/roles";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        Rol rol = rolServicio.buscarId(id);
        if (rol == null) {
            ra.addFlashAttribute("errorMsg", "El rol no existe.");
            return "redirect:/roles";
        }
        model.addAttribute("rol", rol);
        model.addAttribute("protegido", esDelSistema(rol.getNombre()));
        return VISTA_FORM;
    }

    @PostMapping("/actualizar")
    public String actualizar(@ModelAttribute("rol") Rol rol, Model model, RedirectAttributes ra) {
        Rol existente = rolServicio.buscarId(rol.getIdRol());
        if (existente == null) {
            ra.addFlashAttribute("errorMsg", "El rol no existe.");
            return "redirect:/roles";
        }

        normalizar(rol);
        boolean protegido = esDelSistema(existente.getNombre());
        List<String> errores = validar(rol);

        if (protegido && !existente.getNombre().equalsIgnoreCase(rol.getNombre())) {
            errores.add("El rol \"" + existente.getNombre() + "\" es del sistema y no se puede renombrar.");
        }

        if (!errores.isEmpty()) {
            model.addAttribute("errores", errores);
            model.addAttribute("protegido", protegido);
            return VISTA_FORM;
        }

        existente.setNombre(rol.getNombre());
        rolServicio.guardar(existente);
        ra.addFlashAttribute("exitoMsg", "Rol actualizado correctamente.");
        return "redirect:/roles";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes ra) {
        Rol rol = rolServicio.buscarId(id);
        if (rol == null) {
            ra.addFlashAttribute("errorMsg", "El rol no existe.");
        } else if (esDelSistema(rol.getNombre())) {
            ra.addFlashAttribute("errorMsg", "El rol \"" + rol.getNombre() + "\" es del sistema y no se puede eliminar.");
        } else if (rolServicio.estaEnUso(id)) {
            ra.addFlashAttribute("errorMsg", "No se puede eliminar el rol \"" + rol.getNombre()
                    + "\" porque hay usuarios que lo tienen asignado.");
        } else {
            try {
                rolServicio.eliminar(id);
                ra.addFlashAttribute("exitoMsg", "Rol eliminado correctamente.");
            } catch (DataAccessException e) {
                ra.addFlashAttribute("errorMsg", "No se pudo eliminar el rol.");
            }
        }
        return "redirect:/roles";
    }

    private void normalizar(Rol rol) {
        rol.setNombre(rol.getNombre() == null ? "" : rol.getNombre().trim());
    }

    private List<String> validar(Rol rol) {
        List<String> errores = new ArrayList<>();
        String nombre = rol.getNombre();

        if (nombre.isEmpty()) {
            errores.add("El nombre del rol es obligatorio.");
        } else if (nombre.length() > 50) {
            errores.add("El nombre del rol no puede superar los 50 caracteres.");
        } else {
            Rol otro = rolServicio.buscarPorNombre(nombre);
            if (otro != null && otro.getIdRol() != rol.getIdRol()) {
                errores.add("Ya existe un rol con ese nombre.");
            }
        }
        return errores;
    }

    private boolean esDelSistema(String nombre) {
        return "ADMINISTRADOR".equalsIgnoreCase(nombre) || "EMPLEADO".equalsIgnoreCase(nombre);
    }
}
