package Parcial.edu.java.servicio;

import java.sql.Date;
import java.util.List;

import Parcial.edu.java.modelo.MovimientoInventario;

public interface IMovimientoServicio {

	List<MovimientoInventario> listar();

	List<MovimientoInventario> buscarPorFechas(Date desde, Date hasta);

	MovimientoInventario buscarId(Integer id);

	MovimientoInventario registrarEntrada(Integer idProducto, Integer idUsuario, int cantidad);

	MovimientoInventario registrarSalida(Integer idProducto, Integer idUsuario, int cantidad);

	void eliminarMovimiento(Integer idMovimiento);
}