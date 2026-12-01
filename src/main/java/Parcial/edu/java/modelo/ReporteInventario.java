package Parcial.edu.java.modelo;

import java.sql.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = ReporteInventario.Table_Name)
public class ReporteInventario {

	public static final String Table_Name = "ReporteInventario";

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "idReporte")
	private int idReporte;
	
	@Column(name = "fechaInicio")
	private Date fechaInicio;
	
	@Column(name = "fechaFin")
	private Date fechaFin;
	
	@Column(name = "tipoReporte")
	private String tipoReporte;

	public ReporteInventario() {
	}

	public ReporteInventario(int idReporte, Date fechaInicio, Date fechaFin, String tipoReporte) {
		this.idReporte = idReporte;
		this.fechaInicio = fechaInicio;
		this.fechaFin = fechaFin;
		this.tipoReporte = tipoReporte;
	}

	public int getIdReporte() {
		return idReporte;
	}

	public void setIdReporte(int idReporte) {
		this.idReporte = idReporte;
	}

	public Date getFechaInicio() {
		return fechaInicio;
	}

	public void setFechaInicio(Date fechaInicio) {
		this.fechaInicio = fechaInicio;
	}

	public Date getFechaFin() {
		return fechaFin;
	}

	public void setFechaFin(Date fechaFin) {
		this.fechaFin = fechaFin;
	}

	public String getTipoReporte() {
		return tipoReporte;
	}

	public void setTipoReporte(String tipoReporte) {
		this.tipoReporte = tipoReporte;
	}

}
