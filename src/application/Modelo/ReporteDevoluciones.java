package application.Modelo;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.Map;

public class ReporteDevoluciones extends ReporteBase {
	private final boolean filtroFechas;
	private final boolean filtroVenta;
	private final boolean filtroDevolucion;
	private Timestamp fechaInicio;
	private Timestamp fechaFin;
	private int idVenta = 0;
	private int idDevolucion = 0;

	public ReporteDevoluciones(String codigo, String modulo, String titulo, String descripcion, String rutaJrxml,
			boolean filtroFechas, boolean filtroVenta, boolean filtroDevolucion) {
		super(codigo, modulo, titulo, descripcion, rutaJrxml);
		this.filtroFechas = filtroFechas;
		this.filtroVenta = filtroVenta;
		this.filtroDevolucion = filtroDevolucion;
		LocalDate hoy = LocalDate.now();
		this.fechaInicio = Timestamp.valueOf(hoy.minusDays(30).atStartOfDay());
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

	public int getIdVenta() {
		return idVenta;
	}

	public void setIdVenta(int idVenta) {
		this.idVenta = idVenta;
	}

	public int getIdDevolucion() {
		return idDevolucion;
	}

	public void setIdDevolucion(int idDevolucion) {
		this.idDevolucion = idDevolucion;
	}

	@Override
	public boolean usaFechas() {
		return filtroFechas;
	}

	@Override
	public boolean usaVenta() {
		return filtroVenta;
	}

	@Override
	public boolean usaDevolucion() {
		return filtroDevolucion;
	}

	@Override
	public Map<String, Object> construirParametros() {
		Map<String, Object> params = crearParametrosBase();
		if (filtroFechas) {
			params.put("FECHA_INICIO", fechaInicio);
			params.put("FECHA_FIN", fechaFin);
		}
		if (filtroVenta) {
			params.put("ID_VENTA", Integer.valueOf(idVenta));
		}
		if (filtroDevolucion) {
			params.put("ID_DEVOLUCION", Integer.valueOf(idDevolucion));
		}
		return params;
	}
}
