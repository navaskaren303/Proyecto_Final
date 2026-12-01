package Parcial.edu.java.servicio;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import Parcial.edu.java.modelo.Producto;
import Parcial.edu.java.repositorio.MovimientoRepositorio;
import Parcial.edu.java.repositorio.ProductoRepositorio;
import jakarta.transaction.Transactional;

@Service
@Transactional
public class ProductoServicio implements IProductoServicio {

	@Autowired
	private ProductoRepositorio productoRepositorio;

	@Autowired
	private MovimientoRepositorio movimientoRepositorio;

	@Override
	public List<Producto> listar() {
		return productoRepositorio.buscar("", 0);
	}

	@Override
	public List<Producto> buscar(String texto, boolean soloDisponibles) {
		String t = texto == null ? "" : texto.trim();
		return productoRepositorio.buscar(t, soloDisponibles ? 1 : 0);
	}

	@Override
	public Producto guardar(Producto producto) {
		return productoRepositorio.save(producto);
	}

	@Override
	public Producto buscarId(Integer id) {
		return productoRepositorio.findById(id).orElse(null);
	}

	@Override
	public boolean tieneMovimientos(Integer id) {
		return movimientoRepositorio.existeMovimientoDeProducto(id);
	}

	@Override
	public void eliminar(Integer id) {
		productoRepositorio.deleteById(id);
	}
}
