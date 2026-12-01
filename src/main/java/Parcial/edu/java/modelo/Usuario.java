package Parcial.edu.java.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = Usuario.Table_Name)
public class Usuario {

	public static final String Table_Name = "Usuario";

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idUsuario")
	private int idUsuario;
	
	@Column(nullable = false, length = 100)
	private String nombre;
	
	@Column(nullable = false, unique = true, length = 100)
	private String correo;
	
	@Column(nullable = false, unique = true, length = 50)
	private String login;
	
	@Column(nullable = false, length = 255)
	private String clave;

	@ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "idRol", nullable = false)
	private Rol idRol;

	public Usuario() {
	}

	public Usuario(int idUsuario, String nombre, String correo, String login, String clave, Rol idRol) {
		this.idUsuario = idUsuario;
		this.nombre = nombre;
		this.correo = correo;
		this.login = login;
		this.clave = clave;
		this.idRol = idRol;
	}

	public int getIdUsuario() {
		return idUsuario;
	}

	public void setIdUsuario(int idUsuario) {
		this.idUsuario = idUsuario;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getCorreo() {
		return correo;
	}

	public void setCorreo(String correo) {
		this.correo = correo;
	}

	public String getLogin() {
		return login;
	}

	public void setLogin(String login) {
		this.login = login;
	}

	public String getClave() {
		return clave;
	}

	public void setClave(String clave) {
		this.clave = clave;
	}

	public Rol getIdRol() {
		return idRol;
	}

	public void setIdRol(Rol idRol) {
		this.idRol = idRol;
	}

}
