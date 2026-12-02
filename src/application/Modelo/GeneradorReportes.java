package application.Modelo;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.engine.JasperReport;

public class GeneradorReportes {
	private final Map<String, JasperReport> cacheCompilados = new HashMap<>();

	public List<ReporteBase> crearCatalogoReportes() {
		List<ReporteBase> catalogo = new ArrayList<>();
		catalogo.add(new ReporteInventario("01", "Inventario General",
				"Listado completo de existencias, stock mínimo y valor total del inventario.",
				"resources/reportes/01_inventario_general.jrxml", true, false, false));
		catalogo.add(new ReporteInventario("02", "Inventario por Categoría",
				"Existencias y valorización agrupadas por categoría del menú.",
				"resources/reportes/02_inventario_por_categoria.jrxml", false, true, false));
		catalogo.add(new ReporteInventario("03", "Inventario por Subcategoría",
				"Existencias agrupadas por subcategoría dentro de cada categoría.",
				"resources/reportes/03_inventario_por_subcategoria.jrxml", false, false, true));
		catalogo.add(new ReporteInventario("04", "Productos con Bajo Stock",
				"Alerta de productos con existencias iguales o por debajo del stock mínimo.",
				"resources/reportes/04_productos_bajo_stock.jrxml", false, false, false));

		catalogo.add(new ReporteVentas("05", "Ventas", "Ventas Diarias",
				"Detalle de pedidos, canales, métodos de pago y totales del día o fecha elegida.",
				"resources/reportes/08_ventas_diarias.jrxml", true, false, false));
		catalogo.add(new ReporteVentas("06", "Ventas", "Ventas por Periodo",
				"Historial detallado de ventas dentro de un rango de fechas.",
				"resources/reportes/09_ventas_por_periodo.jrxml", true, false, false));
		catalogo.add(new ReporteVentas("07", "Ventas", "Ventas por Categoría",
				"Unidades vendidas e importe acumulado agrupados por categoría.",
				"resources/reportes/10_ventas_por_categoria.jrxml", true, true, false));
		catalogo.add(new ReporteVentas("08", "Ventas", "Productos Más Vendidos",
				"Ranking de productos ordenados por volumen de unidades vendidas e ingresos.",
				"resources/reportes/11_productos_mas_vendidos.jrxml", true, true, false));

		catalogo.add(new ReporteDevoluciones("09", "Devoluciones", "Devoluciones por Periodo",
				"Listado de devoluciones totales y parciales emitidas en el periodo.",
				"resources/reportes/12_devoluciones_por_periodo.jrxml", true, false, false));
		catalogo.add(new ReporteDevoluciones("10", "Devoluciones", "Productos Devueltos",
				"Resumen por producto de unidades reintegradas al stock y montos devueltos.",
				"resources/reportes/13_productos_devueltos.jrxml", true, false, false));

		catalogo.add(new ReporteVentas("11", "Resumen Ejecutivo", "Ingresos por Periodo",
				"Totales de subtotales, descuentos, IVA e ingresos netos por rango de fechas.",
				"resources/reportes/05_ingresos_por_periodo.jrxml", true, false, false));
		catalogo.add(new ReporteVentas("12", "Resumen Ejecutivo", "Comparativo Mensual",
				"Desempeño mensual de pedidos, ingresos y ticket promedio por año.",
				"resources/reportes/06_comparativo_mensual.jrxml", false, false, true));
		catalogo.add(new ReporteVentas("13", "Resumen Ejecutivo", "Estadísticas Generales",
				"Panorama ejecutivo consolidado de catálogo, inventario, ventas, devoluciones y turnos.",
				"resources/reportes/07_estadisticas_generales.jrxml", false, false, false));

		catalogo.add(new ReporteDevoluciones("14", "Comprobantes", "Ticket de Venta (PDF / Jasper)",
				"Comprobante formal de venta con desglose de líneas, extras e impuestos.",
				"resources/reportes/14_ticket_venta.jrxml", false, true, false));
		catalogo.add(new ReporteDevoluciones("15", "Comprobantes", "Comprobante de Devolución (PDF / Jasper)",
				"Comprobante oficial de devolución con reposición de inventario.",
				"resources/reportes/15_comprobante_devolucion.jrxml", false, false, true));
		return catalogo;
	}

	public JasperPrint generarJasperPrint(ReporteBase reporte, MDatos datos) throws JRException {
		if (reporte == null) {
			throw new IllegalArgumentException("Reporte no seleccionado.");
		}
		Connection conexion = datos != null ? datos.getConexion() : null;
		if (conexion == null) {
			throw new IllegalStateException("No hay conexión activa con la base de datos Access.");
		}
		File archivoJrxml = new File(reporte.getRutaJrxml());
		if (!archivoJrxml.exists()) {
			throw new IllegalStateException("No se encontró la plantilla: " + reporte.getRutaJrxml());
		}

		JasperReport jasperReport = cacheCompilados.get(reporte.getRutaJrxml());
		if (jasperReport == null) {
			jasperReport = JasperCompileManager.compileReport(archivoJrxml.getAbsolutePath());
			cacheCompilados.put(reporte.getRutaJrxml(), jasperReport);
		}
		Map<String, Object> params = reporte.construirParametros();
		return JasperFillManager.fillReport(jasperReport, params, conexion);
	}

	public void exportarPdf(JasperPrint jasperPrint, File destinoPdf) throws JRException {
		if (jasperPrint == null) {
			throw new IllegalArgumentException("No hay reporte generado para exportar.");
		}
		JasperExportManager.exportReportToPdfFile(jasperPrint, destinoPdf.getAbsolutePath());
	}

	public List<BufferedImage> renderizarPaginas(JasperPrint jasperPrint, float zoom) throws JRException {
		List<BufferedImage> imagenes = new ArrayList<>();
		if (jasperPrint == null || jasperPrint.getPages() == null) {
			return imagenes;
		}
		int total = jasperPrint.getPages().size();
		for (int i = 0; i < total; i++) {
			Image img = JasperPrintManager.printPageToImage(jasperPrint, i, zoom);
			if (img instanceof BufferedImage) {
				imagenes.add((BufferedImage) img);
			} else if (img != null) {
				BufferedImage bi = new BufferedImage(img.getWidth(null), img.getHeight(null),
						BufferedImage.TYPE_INT_ARGB);
				bi.getGraphics().drawImage(img, 0, 0, null);
				imagenes.add(bi);
			}
		}
		return imagenes;
	}
}
