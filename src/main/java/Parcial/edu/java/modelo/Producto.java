package Parcial.edu.java.modelo;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = Producto.Table_Name)
public class Producto {

	public static final String Table_Name = "Producto";

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idProducto")
	private int idProducto;

	@Column(nullable = false, length = 50)
	private String marca;

	@Column(nullable = false, length = 50)
	private String modelo;

	@Column(length = 30)
	private String color;

	@Column(length = 10)
	private String talla;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal precio;

	@Column(name = "cantidadDisponible", nullable = false)
	private int cantidadDisponible;

	public Producto() {
	}

	public Producto(int idProducto, String marca, String modelo, String color, String talla, BigDecimal precio,
			int cantidadDisponible) {
		this.idProducto = idProducto;
		this.marca = marca;
		this.modelo = modelo;
		this.color = color;
		this.talla = talla;
		this.precio = precio;
		this.cantidadDisponible = cantidadDisponible;
	}

	public int getIdProducto() {
		return idProducto;
	}

	public void setIdProducto(int idProducto) {
		this.idProducto = idProducto;
	}

	public String getMarca() {
		return marca;
	}

	public void setMarca(String marca) {
		this.marca = marca;
	}

	public String getModelo() {
		return modelo;
	}

	public void setModelo(String modelo) {
		this.modelo = modelo;
	}

	public String getColor() {
		return color;
	}

	public void setColor(String color) {
		this.color = color;
	}

	public String getTalla() {
		return talla;
	}

	public void setTalla(String talla) {
		this.talla = talla;
	}

	public BigDecimal getPrecio() {
		return precio;
	}

	public void setPrecio(BigDecimal precio) {
		this.precio = precio;
	}

	public int getCantidadDisponible() {
		return cantidadDisponible;
	}

	public void setCantidadDisponible(int cantidadDisponible) {
		this.cantidadDisponible = cantidadDisponible;
	}

}
