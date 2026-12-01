package Parcial.edu.java.servicio;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;

import Parcial.edu.java.modelo.MovimientoInventario;
import Parcial.edu.java.modelo.Producto;

@Service
public class ReportePdfServicio {

	private static final Color COLOR_ORO = new Color(0xC9, 0x93, 0x1B);
	private static final Color COLOR_OSCURO = new Color(0x24, 0x24, 0x24);
	private static final Color COLOR_FILA = new Color(0xF7, 0xF3, 0xEA);
	private static final Color COLOR_BORDE = new Color(0xD9, 0xD2, 0xC5);
	private static final Color COLOR_ROJO = new Color(0xB0, 0x1E, 0x1E);

	private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

	private final Font fTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Font.NORMAL, COLOR_OSCURO);
	private final Font fSubtitulo = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL, Color.DARK_GRAY);
	private final Font fMarca = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Font.NORMAL, COLOR_ORO);
	private final Font fEncabezado = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Font.NORMAL, Color.WHITE);
	private final Font fTexto = FontFactory.getFont(FontFactory.HELVETICA, 9, Font.NORMAL, Color.BLACK);
	private final Font fTextoRojo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Font.NORMAL, COLOR_ROJO);
	private final Font fTotal = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Font.NORMAL, COLOR_OSCURO);

	public byte[] generarExistencias(List<Producto> productos, String generadoPor) {
		try {
			ByteArrayOutputStream salida = new ByteArrayOutputStream();
			Document doc = new Document(PageSize.A4, 36, 36, 40, 50);
			PdfWriter writer = PdfWriter.getInstance(doc, salida);
			writer.setPageEvent(new PiePagina());
			doc.open();

			encabezado(doc, "Reporte de Existencias", "Inventario actual de productos", generadoPor);

			PdfPTable tabla = new PdfPTable(8);
			tabla.setWidthPercentage(100);
			tabla.setWidths(new float[] { 0.8f, 2.2f, 2.8f, 2.4f, 1.2f, 1.8f, 1.6f, 2.2f });
			tabla.setHeaderRows(1);

			String[] titulos = { "ID", "Marca", "Modelo", "Color", "Talla", "Precio", "Disp.", "Valor" };
			int[] alineacion = { Element.ALIGN_CENTER, Element.ALIGN_LEFT, Element.ALIGN_LEFT, Element.ALIGN_LEFT,
					Element.ALIGN_CENTER, Element.ALIGN_RIGHT, Element.ALIGN_RIGHT, Element.ALIGN_RIGHT };
			for (int i = 0; i < titulos.length; i++) {
				tabla.addCell(celda(titulos[i], fEncabezado, alineacion[i], COLOR_OSCURO));
			}

			int unidades = 0;
			BigDecimal valorTotal = BigDecimal.ZERO;
			boolean sombrear = false;

			for (Producto p : productos) {
				BigDecimal precio = p.getPrecio() == null ? BigDecimal.ZERO : p.getPrecio();
				BigDecimal valor = precio.multiply(BigDecimal.valueOf(p.getCantidadDisponible()));
				unidades += p.getCantidadDisponible();
				valorTotal = valorTotal.add(valor);

				Color fondo = sombrear ? COLOR_FILA : null;
				Font fCantidad = p.getCantidadDisponible() == 0 ? fTextoRojo : fTexto;

				tabla.addCell(celda(String.valueOf(p.getIdProducto()), fTexto, alineacion[0], fondo));
				tabla.addCell(celda(p.getMarca(), fTexto, alineacion[1], fondo));
				tabla.addCell(celda(p.getModelo(), fTexto, alineacion[2], fondo));
				tabla.addCell(celda(p.getColor(), fTexto, alineacion[3], fondo));
				tabla.addCell(celda(p.getTalla(), fTexto, alineacion[4], fondo));
				tabla.addCell(celda(dinero(precio), fTexto, alineacion[5], fondo));
				tabla.addCell(celda(String.valueOf(p.getCantidadDisponible()), fCantidad, alineacion[6], fondo));
				tabla.addCell(celda(dinero(valor), fTexto, alineacion[7], fondo));
				sombrear = !sombrear;
			}

			if (productos.isEmpty()) {
				PdfPCell vacio = celda("No hay productos registrados.", fTexto, Element.ALIGN_CENTER, null);
				vacio.setColspan(8);
				tabla.addCell(vacio);
			}

			doc.add(tabla);

			Paragraph resumen = new Paragraph("Total de referencias: " + productos.size() + "     Unidades en inventario: "
					+ unidades + "     Valor total del inventario: " + dinero(valorTotal), fTotal);
			resumen.setSpacingBefore(12);
			doc.add(resumen);

			doc.close();
			return salida.toByteArray();
		} catch (Exception e) {
			throw new IllegalStateException("No se pudo generar el reporte de existencias.", e);
		}
	}


	public byte[] generarMovimientos(List<MovimientoInventario> movimientos, LocalDate desde, LocalDate hasta,
			String generadoPor) {
		try {
			ByteArrayOutputStream salida = new ByteArrayOutputStream();
			Document doc = new Document(PageSize.A4, 36, 36, 40, 50);
			PdfWriter writer = PdfWriter.getInstance(doc, salida);
			writer.setPageEvent(new PiePagina());
			doc.open();

			encabezado(doc, "Reporte de Movimientos", descripcionRango(desde, hasta), generadoPor);

			PdfPTable tabla = new PdfPTable(6);
			tabla.setWidthPercentage(100);
			tabla.setWidths(new float[] { 0.9f, 1.9f, 1.8f, 5.0f, 1.5f, 2.9f });
			tabla.setHeaderRows(1);

			String[] titulos = { "ID", "Fecha", "Tipo", "Producto", "Cant.", "Usuario" };
			int[] alineacion = { Element.ALIGN_CENTER, Element.ALIGN_CENTER, Element.ALIGN_CENTER, Element.ALIGN_LEFT,
					Element.ALIGN_RIGHT, Element.ALIGN_LEFT };
			for (int i = 0; i < titulos.length; i++) {
				tabla.addCell(celda(titulos[i], fEncabezado, alineacion[i], COLOR_OSCURO));
			}

			int entradas = 0;
			int salidas = 0;
			boolean sombrear = false;

			for (MovimientoInventario m : movimientos) {
				String tipo = m.getTipoMovimiento() == null ? "" : m.getTipoMovimiento().trim().toUpperCase(Locale.ROOT);
				if (tipo.equals("ENTRADA")) {
					entradas += m.getCantidad();
				} else if (tipo.equals("SALIDA")) {
					salidas += m.getCantidad();
				}

				Color fondo = sombrear ? COLOR_FILA : null;
				tabla.addCell(celda(String.valueOf(m.getIdMovimiento()), fTexto, alineacion[0], fondo));
				tabla.addCell(celda(fecha(m.getFecha()), fTexto, alineacion[1], fondo));
				tabla.addCell(celda(tipo, fTexto, alineacion[2], fondo));
				tabla.addCell(celda(descripcionProducto(m), fTexto, alineacion[3], fondo));
				tabla.addCell(celda(String.valueOf(m.getCantidad()), fTexto, alineacion[4], fondo));
				tabla.addCell(celda(m.getIdUsuario() == null ? "-" : m.getIdUsuario().getNombre(), fTexto,
						alineacion[5], fondo));
				sombrear = !sombrear;
			}

			if (movimientos.isEmpty()) {
				PdfPCell vacio = celda("No hay movimientos para el periodo seleccionado.", fTexto,
						Element.ALIGN_CENTER, null);
				vacio.setColspan(6);
				tabla.addCell(vacio);
			}

			doc.add(tabla);

			Paragraph resumen = new Paragraph("Total de movimientos: " + movimientos.size()
					+ "     Unidades de entrada: " + entradas + "     Unidades de salida: " + salidas, fTotal);
			resumen.setSpacingBefore(12);
			doc.add(resumen);

			doc.close();
			return salida.toByteArray();
		} catch (Exception e) {
			throw new IllegalStateException("No se pudo generar el reporte de movimientos.", e);
		}
	}


	private void encabezado(Document doc, String titulo, String subtitulo, String generadoPor) throws Exception {
		Paragraph marca = new Paragraph("ZAPATERÍA CASTILLO BLANCO", fMarca);
		marca.setAlignment(Element.ALIGN_CENTER);
		doc.add(marca);

		Paragraph t = new Paragraph(titulo, fTitulo);
		t.setAlignment(Element.ALIGN_CENTER);
		t.setSpacingBefore(4);
		doc.add(t);

		Paragraph s = new Paragraph(subtitulo, fSubtitulo);
		s.setAlignment(Element.ALIGN_CENTER);
		doc.add(s);

		String quien = (generadoPor == null || generadoPor.isBlank()) ? "" : "   |   Generado por: " + generadoPor;
		Paragraph g = new Paragraph("Fecha de generación: " + LocalDateTime.now().format(FORMATO_FECHA_HORA) + quien,
				fSubtitulo);
		g.setAlignment(Element.ALIGN_CENTER);
		g.setSpacingAfter(14);
		doc.add(g);
	}

	private PdfPCell celda(String texto, Font fuente, int alineacion, Color fondo) {
		PdfPCell c = new PdfPCell(new Phrase(texto == null ? "" : texto, fuente));
		c.setHorizontalAlignment(alineacion);
		c.setVerticalAlignment(Element.ALIGN_MIDDLE);
		c.setPadding(5);
		c.setBorderColor(COLOR_BORDE);
		if (fondo != null) {
			c.setBackgroundColor(fondo);
		}
		return c;
	}

	private String dinero(BigDecimal valor) {
		return "$" + String.format(Locale.US, "%,.2f", valor);
	}

	private String fecha(Date fecha) {
		return fecha == null ? "-" : fecha.toLocalDate().format(FORMATO_FECHA);
	}

	private String descripcionProducto(MovimientoInventario m) {
		if (m.getIdProducto() == null) {
			return "-";
		}
		Producto p = m.getIdProducto();
		return p.getMarca() + " " + p.getModelo() + " (" + p.getColor() + ", T. " + p.getTalla() + ")";
	}

	private String descripcionRango(LocalDate desde, LocalDate hasta) {
		if (desde == null && hasta == null) {
			return "Todos los movimientos de inventario";
		}
		if (desde != null && hasta != null) {
			return "Del " + desde.format(FORMATO_FECHA) + " al " + hasta.format(FORMATO_FECHA);
		}
		if (desde != null) {
			return "Desde el " + desde.format(FORMATO_FECHA);
		}
		return "Hasta el " + hasta.format(FORMATO_FECHA);
	}

	private class PiePagina extends PdfPageEventHelper {
		@Override
		public void onEndPage(PdfWriter writer, Document document) {
			PdfContentByte cb = writer.getDirectContent();
			ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
					new Phrase("Página " + writer.getPageNumber(), fSubtitulo),
					(document.right() + document.left()) / 2, document.bottom() - 20, 0);
		}
	}
}
