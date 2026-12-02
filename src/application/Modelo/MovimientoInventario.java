package application.Modelo;

public class MovimientoInventario extends EntidadBase {
	private int idProducto;
	private String nombreProducto;
	private int idUsuario;
	private String tipoMovimiento;
	private int cantidad;
	private int stockAnterior;
	private int stockNuevo;
	private String motivo;
	private String fechaMovimiento;

	public MovimientoInventario() {
		super();
	}

	public MovimientoInventario(int id, int idProducto, String nombreProducto, int idUsuario, String tipoMovimiento,
			int cantidad, int stockAnterior, int stockNuevo, String motivo, String fechaMovimiento) {
		super(id, true);
		this.idProducto = idProducto;
		this.nombreProducto = nombreProducto;
		this.idUsuario = idUsuario;
		this.tipoMovimiento = tipoMovimiento;
		this.cantidad = cantidad;
		this.stockAnterior = stockAnterior;
		this.stockNuevo = stockNuevo;
		this.motivo = motivo;
		this.fechaMovimiento = fechaMovimiento;
	}

	public int getIdProducto() {
		return idProducto;
	}

	public void setIdProducto(int idProducto) {
		this.idProducto = idProducto;
	}

	public String getNombreProducto() {
		return nombreProducto;
	}

	public void setNombreProducto(String nombreProducto) {
		this.nombreProducto = nombreProducto;
	}

	public int getIdUsuario() {
		return idUsuario;
	}

	public void setIdUsuario(int idUsuario) {
		this.idUsuario = idUsuario;
	}

	public String getTipoMovimiento() {
		return tipoMovimiento;
	}

	public void setTipoMovimiento(String tipoMovimiento) {
		this.tipoMovimiento = tipoMovimiento;
	}

	public int getCantidad() {
		return cantidad;
	}

	public void setCantidad(int cantidad) {
		this.cantidad = cantidad;
	}

	public int getStockAnterior() {
		return stockAnterior;
	}

	public void setStockAnterior(int stockAnterior) {
		this.stockAnterior = stockAnterior;
	}

	public int getStockNuevo() {
		return stockNuevo;
	}

	public void setStockNuevo(int stockNuevo) {
		this.stockNuevo = stockNuevo;
	}

	public String getMotivo() {
		return motivo;
	}

	public void setMotivo(String motivo) {
		this.motivo = motivo;
	}

	public String getFechaMovimiento() {
		return fechaMovimiento;
	}

	public void setFechaMovimiento(String fechaMovimiento) {
		this.fechaMovimiento = fechaMovimiento;
	}

	@Override
	public String getResumen() {
		return String.format("%s | %s | %d -> %d", tipoMovimiento, nombreProducto, stockAnterior, stockNuevo);
	}
}
