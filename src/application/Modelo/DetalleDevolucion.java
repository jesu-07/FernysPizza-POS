package application.Modelo;

public class DetalleDevolucion extends EntidadBase {
	private int idDevolucion;
	private int idProducto;
	private String nombreProducto;
	private int cantidadComprada;
	private int cantidadYaDevuelta;
	private int cantidadADevolver;
	private double precioUnitarioEfectivo;
	private double montoDevuelto;

	public DetalleDevolucion() {
		super();
	}

	public DetalleDevolucion(int id, int idDevolucion, int idProducto, String nombreProducto, int cantidadComprada,
			int cantidadYaDevuelta, int cantidadADevolver, double precioUnitarioEfectivo, double montoDevuelto) {
		super(id, true);
		this.idDevolucion = idDevolucion;
		this.idProducto = idProducto;
		this.nombreProducto = nombreProducto;
		this.cantidadComprada = cantidadComprada;
		this.cantidadYaDevuelta = cantidadYaDevuelta;
		this.cantidadADevolver = cantidadADevolver;
		this.precioUnitarioEfectivo = precioUnitarioEfectivo;
		this.montoDevuelto = montoDevuelto;
	}

	public int getIdDevolucion() {
		return idDevolucion;
	}

	public void setIdDevolucion(int idDevolucion) {
		this.idDevolucion = idDevolucion;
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

	public int getCantidadComprada() {
		return cantidadComprada;
	}

	public void setCantidadComprada(int cantidadComprada) {
		this.cantidadComprada = cantidadComprada;
	}

	public int getCantidadYaDevuelta() {
		return cantidadYaDevuelta;
	}

	public void setCantidadYaDevuelta(int cantidadYaDevuelta) {
		this.cantidadYaDevuelta = cantidadYaDevuelta;
	}

	public int getDisponibleParaDevolver() {
		return Math.max(0, cantidadComprada - cantidadYaDevuelta);
	}

	public int getCantidadADevolver() {
		return cantidadADevolver;
	}

	public void setCantidadADevolver(int cantidadADevolver) {
		int max = getDisponibleParaDevolver();
		int limpia = Math.max(0, Math.min(cantidadADevolver, max));
		this.cantidadADevolver = limpia;
		this.montoDevuelto = limpia * precioUnitarioEfectivo;
	}

	public double getPrecioUnitarioEfectivo() {
		return precioUnitarioEfectivo;
	}

	public void setPrecioUnitarioEfectivo(double precioUnitarioEfectivo) {
		this.precioUnitarioEfectivo = precioUnitarioEfectivo;
		this.montoDevuelto = cantidadADevolver * precioUnitarioEfectivo;
	}

	public double getMontoDevuelto() {
		return montoDevuelto;
	}

	public void setMontoDevuelto(double montoDevuelto) {
		this.montoDevuelto = montoDevuelto;
	}

	@Override
	public String getResumen() {
		return String.format("%dx %s ($%.2f)", cantidadADevolver, nombreProducto, montoDevuelto);
	}
}
