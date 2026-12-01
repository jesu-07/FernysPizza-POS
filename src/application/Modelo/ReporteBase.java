package application.Modelo;

import java.util.HashMap;
import java.util.Map;

public abstract class ReporteBase {
	private String codigo;
	private String titulo;
	private String rutaJrxml;

	public ReporteBase(String codigo, String titulo, String rutaJrxml) {
		this.codigo = codigo;
		this.titulo = titulo;
		this.rutaJrxml = rutaJrxml;
	}

	public String getCodigo() {
		return codigo;
	}

	public String getTitulo() {
		return titulo;
	}

	public String getRutaJrxml() {
		return rutaJrxml;
	}

	public abstract Map<String, Object> construirParametros();

	protected Map<String, Object> crearParametrosBase() {
		Map<String, Object> params = new HashMap<>();
		params.put("TITULO_REPORTE", titulo);
		params.put("NOMBRE_NEGOCIO", "Ferny's Pizza");
		return params;
	}
}
