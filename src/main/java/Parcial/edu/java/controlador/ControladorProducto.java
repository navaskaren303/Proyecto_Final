package Parcial.edu.java.controlador;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import Parcial.edu.java.modelo.Producto;
import Parcial.edu.java.servicio.IAlertaStockServicio;
import Parcial.edu.java.servicio.IProductoServicio;

@Controller
@RequestMapping("/producto")
public class ControladorProducto {

	private static final String VISTA_LISTA = "views/producto/producto";
	private static final String VISTA_FORM = "views/producto/form_producto";
	private static final BigDecimal PRECIO_MAX = new BigDecimal("99999999.99");

	@Autowired
	private IProductoServicio productoServicio;

	@Autowired
	private IAlertaStockServicio alertaStockServicio;

	@GetMapping({ "", "/" })
	public String listar(@RequestParam(value = "q", required = false) String q,
			@RequestParam(value = "soloDisponibles", defaultValue = "false") boolean soloDisponibles, Model model) {
		String texto = q == null ? "" : q.trim();
		model.addAttribute("listaProductos", productoServicio.buscar(texto, soloDisponibles));
		model.addAttribute("alertasStock", alertaStockServicio.generarAlertasStock(3));
		model.addAttribute("q", texto);
		model.addAttribute("soloDisponibles", soloDisponibles);
		return VISTA_LISTA;
	}

	@GetMapping("/nuevo")
	public String nuevo(Model model) {
		model.addAttribute("producto", new Producto());
		return VISTA_FORM;
	}

	@PostMapping("/guardar")
	public String guardar(@ModelAttribute("producto") Producto producto, BindingResult binding, Model model,
			RedirectAttributes ra) {
		producto.setIdProducto(0);
		normalizar(producto);

		List<String> errores = validar(producto, binding);
		if (!errores.isEmpty()) {
			model.addAttribute("errores", errores);
			return VISTA_FORM;
		}

		productoServicio.guardar(producto);
		ra.addFlashAttribute("exitoMsg", "Producto registrado correctamente.");
		return "redirect:/producto";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable Integer id, Model model, RedirectAttributes ra) {
		Producto producto = productoServicio.buscarId(id);
		if (producto == null) {
			ra.addFlashAttribute("errorMsg", "El producto no existe.");
			return "redirect:/producto";
		}
		model.addAttribute("producto", producto);
		return VISTA_FORM;
	}

	@PostMapping("/actualizar")
	public String actualizar(@ModelAttribute("producto") Producto producto, BindingResult binding, Model model,
			RedirectAttributes ra) {
		Producto existente = productoServicio.buscarId(producto.getIdProducto());
		if (existente == null) {
			ra.addFlashAttribute("errorMsg", "El producto no existe.");
			return "redirect:/producto";
		}

		normalizar(producto);
		List<String> errores = validar(producto, binding);
		if (!errores.isEmpty()) {
			model.addAttribute("errores", errores);
			return VISTA_FORM;
		}

		existente.setMarca(producto.getMarca());
		existente.setModelo(producto.getModelo());
		existente.setColor(producto.getColor());
		existente.setTalla(producto.getTalla());
		existente.setPrecio(producto.getPrecio());
		existente.setCantidadDisponible(producto.getCantidadDisponible());
		productoServicio.guardar(existente);

		ra.addFlashAttribute("exitoMsg", "Producto actualizado correctamente.");
		return "redirect:/producto";
	}

	@PostMapping("/eliminar/{id}")
	public String eliminar(@PathVariable Integer id, RedirectAttributes ra) {
		Producto producto = productoServicio.buscarId(id);
		if (producto == null) {
			ra.addFlashAttribute("errorMsg", "El producto no existe.");
		} else if (productoServicio.tieneMovimientos(id)) {

			ra.addFlashAttribute("errorMsg", "No se puede eliminar \"" + producto.getMarca() + " "
					+ producto.getModelo() + "\" porque tiene movimientos de inventario asociados.");
		} else {
			try {
				productoServicio.eliminar(id);
				ra.addFlashAttribute("exitoMsg", "Producto eliminado correctamente.");
			} catch (DataAccessException e) {
				ra.addFlashAttribute("errorMsg", "No se pudo eliminar el producto.");
			}
		}
		return "redirect:/producto";
	}

	private void normalizar(Producto p) {
		p.setMarca(recortar(p.getMarca()));
		p.setModelo(recortar(p.getModelo()));
		p.setColor(recortar(p.getColor()));
		p.setTalla(recortar(p.getTalla()));
	}

	private String recortar(String s) {
		return s == null ? "" : s.trim();
	}

	private List<String> validar(Producto p, BindingResult binding) {
		List<String> errores = new ArrayList<>();

		if (p.getMarca().isEmpty()) {
			errores.add("La marca es obligatoria.");
		} else if (p.getMarca().length() > 50) {
			errores.add("La marca no puede superar los 50 caracteres.");
		}

		if (p.getModelo().isEmpty()) {
			errores.add("El modelo es obligatorio.");
		} else if (p.getModelo().length() > 50) {
			errores.add("El modelo no puede superar los 50 caracteres.");
		}

		if (p.getColor().isEmpty()) {
			errores.add("El color es obligatorio.");
		} else if (p.getColor().length() > 30) {
			errores.add("El color no puede superar los 30 caracteres.");
		}

		if (p.getTalla().isEmpty()) {
			errores.add("La talla es obligatoria.");
		} else if (p.getTalla().length() > 10) {
			errores.add("La talla no puede superar los 10 caracteres.");
		}

		BigDecimal precio = p.getPrecio();
		if (binding.hasFieldErrors("precio")) {
			errores.add("El precio debe ser un número válido.");
		} else if (precio == null) {
			errores.add("El precio es obligatorio.");
		} else if (precio.signum() <= 0) {
			errores.add("El precio debe ser mayor que cero.");
		} else if (precio.stripTrailingZeros().scale() > 2) {
			errores.add("El precio admite como máximo 2 decimales.");
		} else if (precio.compareTo(PRECIO_MAX) > 0) {
			errores.add("El precio no puede superar " + PRECIO_MAX.toPlainString() + ".");
		} else {
			p.setPrecio(precio.setScale(2));
		}

		if (binding.hasFieldErrors("cantidadDisponible")) {
			errores.add("La cantidad disponible debe ser un número entero.");
		} else if (p.getCantidadDisponible() < 0) {
			errores.add("La cantidad disponible no puede ser negativa.");
		}

		return errores;
	}
}