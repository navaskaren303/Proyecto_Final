package Parcial.edu.java.repositorio;

import java.sql.Date;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import Parcial.edu.java.modelo.MovimientoInventario;

public interface MovimientoRepositorio extends JpaRepository<MovimientoInventario, Integer> {

	@Query("select count(m) > 0 from MovimientoInventario m where m.idProducto.idProducto = :idProducto")
	boolean existeMovimientoDeProducto(@Param("idProducto") int idProducto);

	@Query("select m from MovimientoInventario m order by m.fecha desc, m.idMovimiento desc")
	List<MovimientoInventario> listarHistorial();

	@Query("select m from MovimientoInventario m where m.fecha between :desde and :hasta order by m.fecha desc, m.idMovimiento desc")
	List<MovimientoInventario> buscarPorFechas(@Param("desde") Date desde, @Param("hasta") Date hasta);
	
}