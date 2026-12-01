package application.Modelo;

public class PagoCotejo {
	private int idPago;
	private int idVenta;
	private String folio;
	private String fechaPago;
	private String cliente;
	private String canal;
	private String metodoPago;
	private double monto;
	private int idTurno;

	public PagoCotejo(int idPago, int idVenta, String folio, String fechaPago, String cliente, String canal,
			String metodoPago, double monto, int idTurno) {
		this.idPago = idPago;
		this.idVenta = idVenta;
		this.folio = folio;
		this.fechaPago = fechaPago;
		this.cliente = cliente;
		this.canal = canal;
		this.metodoPago = metodoPago;
		this.monto = monto;
		this.idTurno = idTurno;
	}

	public int getIdPago() {
		return idPago;
	}

	public int getIdVenta() {
		return idVenta;
	}

	public String getFolio() {
		return folio;
	}

	public String getFechaPago() {
		return fechaPago;
	}

	public String getCliente() {
		return cliente;
	}

	public String getCanal() {
		return canal;
	}

	public String getMetodoPago() {
		return metodoPago;
	}

	public double getMonto() {
		return monto;
	}

	public int getIdTurno() {
		return idTurno;
	}
}
