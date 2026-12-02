package application.Modelo;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public abstract class ReporteBase {
	private final String codigo;
	private final String modulo;
	private final String titulo;
	private final String descripcion;
	private final String rutaJrxml;

	protected ReporteBase(String codigo, String modulo, String titulo, String descripcion, String rutaJrxml) {
		this.codigo = codigo;
		this.modulo = modulo;
		this.titulo = titulo;
		this.descripcion = descripcion;
		this.rutaJrxml = rutaJrxml;
	}

	public String getCodigo() {
		return codigo;
	}

	public String getModulo() {
		return modulo;
	}

	public String getTitulo() {
		return titulo;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public String getRutaJrxml() {
		return rutaJrxml;
	}

	public boolean usaFechas() {
		return false;
	}

	public boolean usaCategoria() {
		return false;
	}

	public boolean usaSubcategoria() {
		return false;
	}

	public boolean usaSoloActivos() {
		return false;
	}

	public boolean usaAnio() {
		return false;
	}

	public boolean usaVenta() {
		return false;
	}

	public boolean usaDevolucion() {
		return false;
	}

	public abstract Map<String, Object> construirParametros();

	protected Map<String, Object> crearParametrosBase() {
		Map<String, Object> params = new HashMap<>();
		params.put("TITULO_REPORTE", titulo);
		params.put("NOMBRE_NEGOCIO", "Ferny's Pizza");
		File logo = new File("imagenes/logo_fernys.jpg");
		params.put("RUTA_LOGO", logo.exists() ? "imagenes/logo_fernys.jpg" : "");
		return params;
	}

	@Override
	public String toString() {
		return "[" + codigo + "] " + titulo + " (" + modulo + ")";
	}
}
