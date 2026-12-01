package Parcial.edu.java.servicio;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import Parcial.edu.java.modelo.Producto;
import Parcial.edu.java.repositorio.ProductoRepositorio;

@Service
public class AlertaStockServicio implements IAlertaStockServicio {

	@Autowired
	private ProductoRepositorio productoRepositorio;

	@Override
	public List<Producto> obtenerProductosEnRiesgo(int umbralMinimo) {
		List<Producto> productos = productoRepositorio.findAll();
		List<Producto> enRiesgo = new ArrayList<>();

		for (Producto p : productos) {
			int stock = p.getCantidadDisponible();
			if (stock <= umbralMinimo) {
				enRiesgo.add(p);
			}
		}
		return enRiesgo;
	}

	@Override
	public List<String> generarAlertasStock(int umbralMinimo) {
		List<Producto> enRiesgo = obtenerProductosEnRiesgo(umbralMinimo);
		List<String> alertas = new ArrayList<>();

		for (Producto p : enRiesgo) {
			int stock = p.getCantidadDisponible();
			if (stock == 0) {
				alertas.add("AGOTADO: " + p.getMarca() + " " + p.getModelo()
						+ " (Talla: " + p.getTalla() + ", Color: " + p.getColor() + ")");
			} else {
				alertas.add("STOCK BAJO (" + stock + " und.): " + p.getMarca() + " " + p.getModelo()
						+ " (Talla: " + p.getTalla() + ", Color: " + p.getColor() + ")");
			}
		}
		return alertas;
	}
}

