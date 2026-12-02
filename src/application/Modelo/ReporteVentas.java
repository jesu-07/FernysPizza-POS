package application.Modelo;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.Map;

public class ReporteVentas extends ReporteBase {
	private final boolean filtroFechas;
	private final boolean filtroCategoria;
	private final boolean filtroAnio;
	private Timestamp fechaInicio;
	private Timestamp fechaFin;
	private int idCategoria = 0;
	private int anio = 0;

	public ReporteVentas(String codigo, String modulo, String titulo, String descripcion, String rutaJrxml,
			boolean filtroFechas, boolean filtroCategoria, boolean filtroAnio) {
		super(codigo, modulo, titulo, descripcion, rutaJrxml);
		this.filtroFechas = filtroFechas;
		this.filtroCategoria = filtroCategoria;
		this.filtroAnio = filtroAnio;
		LocalDate hoy = LocalDate.now();
		this.fechaInicio = Timestamp.valueOf(hoy.atStartOfDay());
		this.fechaFin = Timestamp.valueOf(hoy.atTime(23, 59, 59));
	}

	public Timestamp getFechaInicio() {
		return fechaInicio;
	}

	public void setFechaInicio(Timestamp fechaInicio) {
		this.fechaInicio = fechaInicio;
	}

	public Timestamp getFechaFin() {
		return fechaFin;
	}

	public void setFechaFin(Timestamp fechaFin) {
		this.fechaFin = fechaFin;
	}

	public int getIdCategoria() {
		return idCategoria;
	}

	public void setIdCategoria(int idCategoria) {
		this.idCategoria = idCategoria;
	}

	public int getAnio() {
		return anio;
	}

	public void setAnio(int anio) {
		this.anio = anio;
	}

	@Override
	public boolean usaFechas() {
		return filtroFechas;
	}

	@Override
	public boolean usaCategoria() {
		return filtroCategoria;
	}

	@Override
	public boolean usaAnio() {
		return filtroAnio;
	}

	@Override
	public Map<String, Object> construirParametros() {
		Map<String, Object> params = crearParametrosBase();
		if (filtroFechas) {
			params.put("FECHA_INICIO", fechaInicio);
			params.put("FECHA_FIN", fechaFin);
		}
		if (filtroCategoria) {
			params.put("ID_CATEGORIA", Integer.valueOf(idCategoria));
		}
		if (filtroAnio) {
			params.put("ANIO", Integer.valueOf(anio));
		}
		return params;
	}
}
