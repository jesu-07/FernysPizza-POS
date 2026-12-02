package application.Modelo;

public class PagoVenta extends EntidadBase {
	private int idVenta;
	private String metodoPago;
	private double monto;
	private double montoRecibido;
	private double cambio;
	private String fechaPago;

	public PagoVenta() {
		super();
	}

	public PagoVenta(int id, int idVenta, String metodoPago, double monto, double montoRecibido, double cambio,
			String fechaPago) {
		super(id, true);
		this.idVenta = idVenta;
		this.metodoPago = metodoPago;
		this.monto = monto;
		this.montoRecibido = montoRecibido;
		this.cambio = cambio;
		this.fechaPago = fechaPago;
	}

	public int getIdVenta() {
		return idVenta;
	}

	public void setIdVenta(int idVenta) {
		this.idVenta = idVenta;
	}

	public String getMetodoPago() {
		return metodoPago;
	}

	public void setMetodoPago(String metodoPago) {
		this.metodoPago = metodoPago;
	}

	public double getMonto() {
		return monto;
	}

	public void setMonto(double monto) {
		this.monto = monto;
	}

	public double getMontoRecibido() {
		return montoRecibido;
	}

	public void setMontoRecibido(double montoRecibido) {
		this.montoRecibido = montoRecibido;
	}

	public double getCambio() {
		return cambio;
	}

	public void setCambio(double cambio) {
		this.cambio = cambio;
	}

	public String getFechaPago() {
		return fechaPago;
	}

	public void setFechaPago(String fechaPago) {
		this.fechaPago = fechaPago;
	}

	@Override
	public String getResumen() {
		return String.format("%s: $%.2f", metodoPago, monto);
	}
}
