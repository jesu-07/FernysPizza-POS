package application.Modelo;

public class Venta extends EntidadBase {
	private String folio;
	private int idUsuario;
	private int idCliente;
	private String fechaVenta;
	private double subtotal;
	private double descuento;
	private double impuesto;
	private double total;
	private String metodoPago;
	private String estado;
	private int idTurno;
	private String canalVenta;
	private String modalidadLocal;
	private String nombreClientePedido;
	private String telefonoCliente;
	private String direccionEntrega;
	private int idRepartidor;
	private boolean ticketImpreso;

	public Venta() {
		super();
	}

	public Venta(int id, String folio, int idUsuario, int idCliente, String fechaVenta, double subtotal,
			double descuento, double impuesto, double total, String metodoPago, String estado, int idTurno,
			String canalVenta, String modalidadLocal, String nombreClientePedido, String telefonoCliente,
			String direccionEntrega, int idRepartidor, boolean ticketImpreso) {
		super(id, !"CANCELADA".equalsIgnoreCase(estado));
		this.folio = folio;
		this.idUsuario = idUsuario;
		this.idCliente = idCliente;
		this.fechaVenta = fechaVenta;
		this.subtotal = subtotal;
		this.descuento = descuento;
		this.impuesto = impuesto;
		this.total = total;
		this.metodoPago = metodoPago;
		this.estado = estado;
		this.idTurno = idTurno;
		this.canalVenta = canalVenta;
		this.modalidadLocal = modalidadLocal;
		this.nombreClientePedido = nombreClientePedido;
		this.telefonoCliente = telefonoCliente;
		this.direccionEntrega = direccionEntrega;
		this.idRepartidor = idRepartidor;
		this.ticketImpreso = ticketImpreso;
	}

	public String getFolio() {
		return folio;
	}

	public void setFolio(String folio) {
		this.folio = folio;
	}

	public int getIdUsuario() {
		return idUsuario;
	}

	public void setIdUsuario(int idUsuario) {
		this.idUsuario = idUsuario;
	}

	public int getIdCliente() {
		return idCliente;
	}

	public void setIdCliente(int idCliente) {
		this.idCliente = idCliente;
	}

	public String getFechaVenta() {
		return fechaVenta;
	}

	public void setFechaVenta(String fechaVenta) {
		this.fechaVenta = fechaVenta;
	}

	public double getSubtotal() {
		return subtotal;
	}

	public void setSubtotal(double subtotal) {
		this.subtotal = subtotal;
	}

	public double getDescuento() {
		return descuento;
	}

	public void setDescuento(double descuento) {
		this.descuento = descuento;
	}

	public double getImpuesto() {
		return impuesto;
	}

	public void setImpuesto(double impuesto) {
		this.impuesto = impuesto;
	}

	public double getTotal() {
		return total;
	}

	public void setTotal(double total) {
		this.total = total;
	}

	public String getMetodoPago() {
		return metodoPago;
	}

	public void setMetodoPago(String metodoPago) {
		this.metodoPago = metodoPago;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public int getIdTurno() {
		return idTurno;
	}

	public void setIdTurno(int idTurno) {
		this.idTurno = idTurno;
	}

	public String getCanalVenta() {
		return canalVenta;
	}

	public void setCanalVenta(String canalVenta) {
		this.canalVenta = canalVenta;
	}

	public String getModalidadLocal() {
		return modalidadLocal;
	}

	public void setModalidadLocal(String modalidadLocal) {
		this.modalidadLocal = modalidadLocal;
	}

	public String getNombreClientePedido() {
		return nombreClientePedido;
	}

	public void setNombreClientePedido(String nombreClientePedido) {
		this.nombreClientePedido = nombreClientePedido;
	}

	public String getTelefonoCliente() {
		return telefonoCliente;
	}

	public void setTelefonoCliente(String telefonoCliente) {
		this.telefonoCliente = telefonoCliente;
	}

	public String getDireccionEntrega() {
		return direccionEntrega;
	}

	public void setDireccionEntrega(String direccionEntrega) {
		this.direccionEntrega = direccionEntrega;
	}

	public int getIdRepartidor() {
		return idRepartidor;
	}

	public void setIdRepartidor(int idRepartidor) {
		this.idRepartidor = idRepartidor;
	}

	public boolean isTicketImpreso() {
		return ticketImpreso;
	}

	public void setTicketImpreso(boolean ticketImpreso) {
		this.ticketImpreso = ticketImpreso;
	}

	@Override
	public String getResumen() {
		return String.format("%s | %s | $%.2f", folio, nombreClientePedido, total);
	}
}
