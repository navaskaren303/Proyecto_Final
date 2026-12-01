package Parcial.edu.java.servicio;

import java.sql.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import Parcial.edu.java.modelo.MovimientoInventario;
import Parcial.edu.java.modelo.Producto;
import Parcial.edu.java.modelo.Usuario;
import Parcial.edu.java.repositorio.MovimientoRepositorio;
import Parcial.edu.java.repositorio.ProductoRepositorio;
import Parcial.edu.java.repositorio.UsuarioRepositorio;
import jakarta.transaction.Transactional;

@Service
@Transactional
public class MovimientoServicio implements IMovimientoServicio {

	@Autowired
	private MovimientoRepositorio movimientoRepositorio;

	@Autowired
	private ProductoRepositorio productoRepositorio;

	@Autowired
	private UsuarioRepositorio usuarioRepositorio;

	@Override
	public List<MovimientoInventario> listar() {
		return movimientoRepositorio.listarHistorial();
	}

	@Override
	public List<MovimientoInventario> buscarPorFechas(Date desde, Date hasta) {
		return movimientoRepositorio.buscarPorFechas(desde, hasta);
	}

	@Override
	public MovimientoInventario buscarId(Integer id) {
		return movimientoRepositorio.findById(id).orElse(null);
	}

	@Override
	public MovimientoInventario registrarEntrada(Integer idProducto, Integer idUsuario, int cantidad) {
		validarCantidad(cantidad);

		Producto producto = productoRepositorio.findById(idProducto)
				.orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));
		Usuario usuario = usuarioRepositorio.findById(idUsuario)
				.orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));

		producto.setCantidadDisponible(producto.getCantidadDisponible() + cantidad);
		productoRepositorio.save(producto);

		MovimientoInventario movimiento = new MovimientoInventario();
		movimiento.setTipoMovimiento("ENTRADA");
		movimiento.setCantidad(cantidad);
		movimiento.setFecha(new Date(System.currentTimeMillis()));
		movimiento.setIdProducto(producto);
		movimiento.setIdUsuario(usuario);

		return movimientoRepositorio.save(movimiento);
	}

	@Override
	public MovimientoInventario registrarSalida(Integer idProducto, Integer idUsuario, int cantidad) {
		validarCantidad(cantidad);

		Producto producto = productoRepositorio.findById(idProducto)
				.orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));
		Usuario usuario = usuarioRepositorio.findById(idUsuario)
				.orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));

		if (cantidad > producto.getCantidadDisponible()) {
			throw new IllegalArgumentException(
					"No hay suficientes existencias. Disponibles: " + producto.getCantidadDisponible());
		}

		producto.setCantidadDisponible(producto.getCantidadDisponible() - cantidad);
		productoRepositorio.save(producto);

		MovimientoInventario movimiento = new MovimientoInventario();
		movimiento.setTipoMovimiento("SALIDA");
		movimiento.setCantidad(cantidad);
		movimiento.setFecha(new Date(System.currentTimeMillis()));
		movimiento.setIdProducto(producto);
		movimiento.setIdUsuario(usuario);

		return movimientoRepositorio.save(movimiento);
	}

	@Override
	public void eliminarMovimiento(Integer idMovimiento) {
		MovimientoInventario movimiento = movimientoRepositorio.findById(idMovimiento)
				.orElseThrow(() -> new IllegalArgumentException("Movimiento no encontrado."));

		Producto producto = movimiento.getIdProducto();
		if (producto == null) {
			throw new IllegalArgumentException("El movimiento no tiene un producto asociado.");
		}

		int cantidad = movimiento.getCantidad();
		String tipo = movimiento.getTipoMovimiento();

		if ("ENTRADA".equalsIgnoreCase(tipo)) {
			if (producto.getCantidadDisponible() < cantidad) {
				throw new IllegalArgumentException(
						"No se puede eliminar la entrada porque el stock actual ("
								+ producto.getCantidadDisponible()
								+ ") es menor que la cantidad del movimiento (" + cantidad + ").");
			}
			producto.setCantidadDisponible(producto.getCantidadDisponible() - cantidad);
			productoRepositorio.save(producto);
		} else if ("SALIDA".equalsIgnoreCase(tipo)) {
			producto.setCantidadDisponible(producto.getCantidadDisponible() + cantidad);
			productoRepositorio.save(producto);
		} else {
			throw new IllegalArgumentException("Tipo de movimiento no reconocido: " + tipo);
		}

		movimientoRepositorio.delete(movimiento);
	}

	private void validarCantidad(int cantidad) {
		if (cantidad <= 0) {
			throw new IllegalArgumentException("La cantidad debe ser mayor a 0.");
		}
	}
}