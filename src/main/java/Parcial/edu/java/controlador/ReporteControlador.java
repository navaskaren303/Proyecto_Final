package Parcial.edu.java.controlador;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import Parcial.edu.java.modelo.MovimientoInventario;
import Parcial.edu.java.servicio.IMovimientoServicio;
import Parcial.edu.java.servicio.IProductoServicio;
import Parcial.edu.java.servicio.ReportePdfServicio;

@Controller
@RequestMapping("/reportes")
public class ReporteControlador {

	private static final DateTimeFormatter SUFIJO = DateTimeFormatter.ofPattern("yyyyMMdd");

	@Autowired
	private IProductoServicio productoServicio;

	@Autowired
	private IMovimientoServicio movimientoServicio;

	@Autowired
	private ReportePdfServicio reportePdfServicio;

	@GetMapping("/existencias")
	public ResponseEntity<byte[]> existencias(Principal principal) {
		byte[] pdf = reportePdfServicio.generarExistencias(productoServicio.listar(), nombre(principal));
		return respuestaPdf(pdf, "reporte-existencias-" + LocalDate.now().format(SUFIJO) + ".pdf");
	}

	@GetMapping("/movimientos")
	public ResponseEntity<byte[]> movimientos(
			@RequestParam(value = "desde", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
			@RequestParam(value = "hasta", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
			Principal principal) {

		List<MovimientoInventario> lista;
		if (desde == null && hasta == null) {
			lista = movimientoServicio.listar();
		} else {
			if (desde != null && hasta != null && desde.isAfter(hasta)) {
				LocalDate aux = desde;
				desde = hasta;
				hasta = aux;
			}
			LocalDate d = desde != null ? desde : LocalDate.of(1900, 1, 1);
			LocalDate h = hasta != null ? hasta : LocalDate.of(9999, 12, 31);
			lista = movimientoServicio.buscarPorFechas(java.sql.Date.valueOf(d), java.sql.Date.valueOf(h));
		}

		byte[] pdf = reportePdfServicio.generarMovimientos(lista, desde, hasta, nombre(principal));
		return respuestaPdf(pdf, "reporte-movimientos-" + LocalDate.now().format(SUFIJO) + ".pdf");
	}

	private String nombre(Principal principal) {
		return principal == null ? "" : principal.getName();
	}

	private ResponseEntity<byte[]> respuestaPdf(byte[] pdf, String archivo) {
		ContentDisposition disposicion = ContentDisposition.inline().filename(archivo, StandardCharsets.UTF_8).build();
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, disposicion.toString())
				.contentType(MediaType.APPLICATION_PDF)
				.contentLength(pdf.length)
				.body(pdf);
	}
}
