package application.Modelo;

public class MovimientoInsumo extends EntidadBase {
	private int idInsumo;
	private String nombreInsumo;
	private String unidadBase;
	private int idUsuario;
	private String tipoMovimiento;
	private int cantidad;
	private int stockAnterior;
	private int stockNuevo;
	private String motivo;
	private String fechaMovimiento;

	public MovimientoInsumo() {
		super();
	}

	public MovimientoInsumo(int id, int idInsumo, String nombreInsumo, String unidadBase, int idUsuario,
			String tipoMovimiento, int cantidad, int stockAnterior, int stockNuevo, String motivo,
			String fechaMovimiento) {
		super(id, true);
		this.idInsumo = idInsumo;
		this.nombreInsumo = nombreInsumo;
		this.unidadBase = unidadBase;
		this.idUsuario = idUsuario;
		this.tipoMovimiento = tipoMovimiento;
		this.cantidad = cantidad;
		this.stockAnterior = stockAnterior;
		this.stockNuevo = stockNuevo;
		this.motivo = motivo;
		this.fechaMovimiento = fechaMovimiento;
	}

	public int getIdInsumo() {
		return idInsumo;
	}

	public String getNombreInsumo() {
		return nombreInsumo;
	}

	public String getUnidadBase() {
		return unidadBase;
	}

	public int getIdUsuario() {
		return idUsuario;
	}

	public String getTipoMovimiento() {
		return tipoMovimiento;
	}

	public int getCantidad() {
		return cantidad;
	}

	public int getStockAnterior() {
		return stockAnterior;
	}

	public int getStockNuevo() {
		return stockNuevo;
	}

	public String getMotivo() {
		return motivo;
	}

	public String getFechaMovimiento() {
		return fechaMovimiento;
	}

	@Override
	public String getResumen() {
		return String.format("%s | %s | %d -> %d %s", tipoMovimiento, nombreInsumo, stockAnterior, stockNuevo,
				unidadBase);
	}
}
