package application.Modelo;

public class Devolucion extends EntidadBase {
	private String folioDevolucion;
	private int idVenta;
	private String folioVenta;
	private String clienteVenta;
	private int idUsuario;
	private String fechaDevolucion;
	private String tipoDevolucion;
	private String motivo;
	private double totalDevuelto;

	public Devolucion() {
		super();
	}

	public Devolucion(int id, String folioDevolucion, int idVenta, String folioVenta, String clienteVenta,
			int idUsuario, String fechaDevolucion, String tipoDevolucion, String motivo, double totalDevuelto) {
		super(id, true);
		this.folioDevolucion = folioDevolucion;
		this.idVenta = idVenta;
		this.folioVenta = folioVenta;
		this.clienteVenta = clienteVenta;
		this.idUsuario = idUsuario;
		this.fechaDevolucion = fechaDevolucion;
		this.tipoDevolucion = tipoDevolucion;
		this.motivo = motivo;
		this.totalDevuelto = totalDevuelto;
	}

	public String getFolioDevolucion() {
		return folioDevolucion;
	}

	public void setFolioDevolucion(String folioDevolucion) {
		this.folioDevolucion = folioDevolucion;
	}

	public int getIdVenta() {
		return idVenta;
	}

	public void setIdVenta(int idVenta) {
		this.idVenta = idVenta;
	}

	public String getFolioVenta() {
		return folioVenta;
	}

	public void setFolioVenta(String folioVenta) {
		this.folioVenta = folioVenta;
	}

	public String getClienteVenta() {
		return clienteVenta;
	}

	public void setClienteVenta(String clienteVenta) {
		this.clienteVenta = clienteVenta;
	}

	public int getIdUsuario() {
		return idUsuario;
	}

	public void setIdUsuario(int idUsuario) {
		this.idUsuario = idUsuario;
	}

	public String getFechaDevolucion() {
		return fechaDevolucion;
	}

	public void setFechaDevolucion(String fechaDevolucion) {
		this.fechaDevolucion = fechaDevolucion;
	}

	public String getTipoDevolucion() {
		return tipoDevolucion;
	}

	public void setTipoDevolucion(String tipoDevolucion) {
		this.tipoDevolucion = tipoDevolucion;
	}

	public String getMotivo() {
		return motivo;
	}

	public void setMotivo(String motivo) {
		this.motivo = motivo;
	}

	public double getTotalDevuelto() {
		return totalDevuelto;
	}

	public void setTotalDevuelto(double totalDevuelto) {
		this.totalDevuelto = totalDevuelto;
	}

	@Override
	public String getResumen() {
		return String.format("%s | %s | $%.2f", folioDevolucion, tipoDevolucion, totalDevuelto);
	}
}
