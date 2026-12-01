package Parcial.edu.java.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.sql.Date;

@Entity
@Table(name = MovimientoInventario.Table_Name)
public class MovimientoInventario {

	public static final String Table_Name = "MovimientoInventario";

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idMovimiento")
	private int idMovimiento;
	
	@Column(name = "tipoMovimiento")
	private String tipoMovimiento;
	private int cantidad;
	private Date fecha;

	@ManyToOne
	@JoinColumn(name = "idUsuario")
	private Usuario idUsuario;

	@ManyToOne
	@JoinColumn(name = "idProducto")
	private Producto idProducto;

	public MovimientoInventario() {
	}

	public MovimientoInventario(int idMovimiento, String tipoMovimiento, int cantidad, Date fecha, Usuario idUsuario,
			Producto idProducto) {
		this.idMovimiento = idMovimiento;
		this.tipoMovimiento = tipoMovimiento;
		this.cantidad = cantidad;
		this.fecha = fecha;
		this.idUsuario = idUsuario;
		this.idProducto = idProducto;
	}

	public int getIdMovimiento() {
		return idMovimiento;
	}

	public void setIdMovimiento(int idMovimiento) {
		this.idMovimiento = idMovimiento;
	}

	public String getTipoMovimiento() {
		return tipoMovimiento;
	}

	public void setTipoMovimiento(String tipoMovimiento) {
		this.tipoMovimiento = tipoMovimiento;
	}

	public int getCantidad() {
		return cantidad;
	}

	public void setCantidad(int cantidad) {
		this.cantidad = cantidad;
	}

	public Date getFecha() {
		return fecha;
	}

	public void setFecha(Date fecha) {
		this.fecha = fecha;
	}

	public Usuario getIdUsuario() {
		return idUsuario;
	}

	public void setIdUsuario(Usuario idUsuario) {
		this.idUsuario = idUsuario;
	}

	public Producto getIdProducto() {
		return idProducto;
	}

	public void setIdProducto(Producto idProducto) {
		this.idProducto = idProducto;
	}

}
