package Parcial.edu.java.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import Parcial.edu.java.modelo.Producto;

public interface ProductoRepositorio extends JpaRepository<Producto, Integer> {
	@Query("select p from Producto p where "
			+ "(lower(p.marca) like lower(concat('%', :texto, '%')) "
			+ "or lower(p.modelo) like lower(concat('%', :texto, '%')) "
			+ "or lower(p.color) like lower(concat('%', :texto, '%')) "
			+ "or lower(p.talla) like lower(concat('%', :texto, '%'))) "
			+ "and p.cantidadDisponible >= :minimo "
			+ "order by p.marca, p.modelo, p.talla")
	List<Producto> buscar(@Param("texto") String texto, @Param("minimo") int minimo);
}
