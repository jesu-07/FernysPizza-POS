package application.Modelo;

public class DetalleVenta extends EntidadBase {
	private int idVenta;
	private int idProducto;
	private String nombreProducto;
	private int cantidad;
	private double precioUnitario;
	private double descuentoLinea;
	private double subtotalLinea;
	private String tamano;
	private String extrasDescripcion;
	private double montoExtras;
	private String notasCocina;

	public DetalleVenta() {
		super();
	}

	public DetalleVenta(int id, int idVenta, int idProducto, String nombreProducto, int cantidad, double precioUnitario,
			double descuentoLinea, double subtotalLinea, String tamano, String extrasDescripcion, double montoExtras,
			String notasCocina) {
		super(id, true);
		this.idVenta = idVenta;
		this.idProducto = idProducto;
		this.nombreProducto = nombreProducto;
		this.cantidad = cantidad;
		this.precioUnitario = precioUnitario;
		this.descuentoLinea = descuentoLinea;
		this.subtotalLinea = subtotalLinea;
		this.tamano = tamano;
		this.extrasDescripcion = extrasDescripcion;
		this.montoExtras = montoExtras;
		this.notasCocina = notasCocina;
	}

	public int getIdVenta() {
		return idVenta;
	}

	public void setIdVenta(int idVenta) {
		this.idVenta = idVenta;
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

	public int getCantidad() {
		return cantidad;
	}

	public void setCantidad(int cantidad) {
		this.cantidad = cantidad;
		recalcularSubtotal();
	}

	public double getPrecioUnitario() {
		return precioUnitario;
	}

	public void setPrecioUnitario(double precioUnitario) {
		this.precioUnitario = precioUnitario;
		recalcularSubtotal();
	}

	public double getDescuentoLinea() {
		return descuentoLinea;
	}

	public void setDescuentoLinea(double descuentoLinea) {
		this.descuentoLinea = descuentoLinea;
		recalcularSubtotal();
	}

	public double getSubtotalLinea() {
		return subtotalLinea;
	}

	public void setSubtotalLinea(double subtotalLinea) {
		this.subtotalLinea = subtotalLinea;
	}

	public String getTamano() {
		return tamano;
	}

	public void setTamano(String tamano) {
		this.tamano = tamano;
	}

	public String getExtrasDescripcion() {
		return extrasDescripcion;
	}

	public void setExtrasDescripcion(String extrasDescripcion) {
		this.extrasDescripcion = extrasDescripcion;
	}

	public double getMontoExtras() {
		return montoExtras;
	}

	public void setMontoExtras(double montoExtras) {
		this.montoExtras = montoExtras;
		recalcularSubtotal();
	}

	public String getNotasCocina() {
		return notasCocina;
	}

	public void setNotasCocina(String notasCocina) {
		this.notasCocina = notasCocina;
	}

	public void recalcularSubtotal() {
		this.subtotalLinea = Math.max(0.0, ((precioUnitario + montoExtras) * cantidad) - descuentoLinea);
	}

	@Override
	public String getResumen() {
		return String.format("%dx %s ($%.2f)", cantidad, nombreProducto, subtotalLinea);
	}
}
