package Parcial.edu.java.servicio;

import java.util.List;

import Parcial.edu.java.modelo.Producto;

public interface IProductoServicio {

	List<Producto> listar();

	List<Producto> buscar(String texto, boolean soloDisponibles);

	Producto guardar(Producto producto);

	Producto buscarId(Integer id);

	boolean tieneMovimientos(Integer id);

	void eliminar(Integer id);
}
