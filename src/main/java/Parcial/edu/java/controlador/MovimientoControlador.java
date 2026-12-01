package Parcial.edu.java.controlador;

import java.sql.Date;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import Parcial.edu.java.modelo.Usuario;
import Parcial.edu.java.repositorio.UsuarioRepositorio;
import Parcial.edu.java.servicio.IAlertaStockServicio;
import Parcial.edu.java.servicio.IMovimientoServicio;
import Parcial.edu.java.servicio.IProductoServicio;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/movimientos")
public class MovimientoControlador {

	@Autowired
	private IMovimientoServicio movimientoServicio;

	@Autowired
	private IProductoServicio productoServicio;

	@Autowired
	private UsuarioRepositorio usuarioRepositorio;

	@Autowired
	private IAlertaStockServicio alertaStockServicio;

	@GetMapping
	public String mostrarMovimientos(
			@RequestParam(name = "desde", required = false) Date desde,
			@RequestParam(name = "hasta", required = false) Date hasta,
			Model model) {

		model.addAttribute("productos", productoServicio.listar());
		model.addAttribute("alertasStock", alertaStockServicio.generarAlertasStock(3));

		if (desde != null && hasta != null) {
			model.addAttribute("movimientos", movimientoServicio.buscarPorFechas(desde, hasta));
			model.addAttribute("desde", desde);
			model.addAttribute("hasta", hasta);
		} else {
			model.addAttribute("movimientos", movimientoServicio.listar());
		}

		return "views/movimiento/movimiento";
	}

	@PostMapping("/registrar")
	public String registrarMovimiento(
			@RequestParam("idProducto") Integer idProducto,
			@RequestParam("tipoMovimiento") String tipoMovimiento,
			@RequestParam("cantidad") int cantidad,
			@RequestParam(name = "idUsuario", required = false) Integer idUsuarioForm,
			HttpSession session,
			RedirectAttributes redirectAttributes) {

		try {
			Integer idUsuario = obtenerIdUsuario(session, idUsuarioForm);
			if (idUsuario == null) {
				throw new IllegalArgumentException("No se encontró un usuario activo para registrar el movimiento.");
			}

			if ("ENTRADA".equalsIgnoreCase(tipoMovimiento)) {
				movimientoServicio.registrarEntrada(idProducto, idUsuario, cantidad);
				redirectAttributes.addFlashAttribute("exito", "Entrada registrada y existencias actualizadas.");
			} else if ("SALIDA".equalsIgnoreCase(tipoMovimiento)) {
				movimientoServicio.registrarSalida(idProducto, idUsuario, cantidad);
				redirectAttributes.addFlashAttribute("exito", "Salida registrada y existencias actualizadas.");
			} else {
				throw new IllegalArgumentException("Selecciona un tipo de movimiento válido (ENTRADA o SALIDA).");
			}
		} catch (IllegalArgumentException e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}

		return "redirect:/movimientos";
	}

	@PostMapping("/{id}/eliminar")
	public String eliminarMovimiento(
			@PathVariable("id") Integer id,
			RedirectAttributes redirectAttributes) {
		try {
			movimientoServicio.eliminarMovimiento(id);
			redirectAttributes.addFlashAttribute("exito", "Movimiento eliminado y existencias actualizadas.");
		} catch (IllegalArgumentException e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/movimientos";
	}

	private Integer obtenerIdUsuario(HttpSession session, Integer idUsuarioForm) {
		Object usuarioSesion = session.getAttribute("usuarioLogueado");
		if (usuarioSesion instanceof Usuario usuario) {
			return usuario.getIdUsuario();
		}
		if (idUsuarioForm != null) {
			return idUsuarioForm;
		}
		return usuarioRepositorio.findAll().stream()
				.findFirst()
				.map(Usuario::getIdUsuario)
				.orElse(null);
	}
}