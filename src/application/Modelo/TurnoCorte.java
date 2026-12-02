package application.Modelo;

public class TurnoCorte extends EntidadBase {
	private int idUsuario;
	private String cajero;
	private String fechaApertura;
	private String fechaCierre;
	private double fondoInicial;
	private double gastosTurno;
	private double fondoSiguienteDia;
	private double totalCuaderno;
	private double diferencia;
	private String estado;
	private String notas;

	private int pedidosCobrados;
	private int pedidosDomicilio;
	private int pedidosLocal;
	private double ventasEfectivo;
	private double ventasTarjeta;
	private double ventasTransferencia;
	private int cantidadTarjeta;
	private int cantidadTransferencia;
	private double totalDescuentos;
	private double totalDevoluciones;

	public TurnoCorte() {
		super();
		this.estado = "ABIERTO";
	}

	public TurnoCorte(int idTurno, int idUsuario, String cajero, String fechaApertura, String fechaCierre,
			double fondoInicial, double gastosTurno, double fondoSiguienteDia, double totalCuaderno, double diferencia,
			String estado, String notas) {
		super(idTurno, "ABIERTO".equalsIgnoreCase(estado));
		this.idUsuario = idUsuario;
		this.cajero = cajero;
		this.fechaApertura = fechaApertura;
		this.fechaCierre = fechaCierre;
		this.fondoInicial = fondoInicial;
		this.gastosTurno = gastosTurno;
		this.fondoSiguienteDia = fondoSiguienteDia;
		this.totalCuaderno = totalCuaderno;
		this.diferencia = diferencia;
		this.estado = estado;
		this.notas = notas;
	}

	public int getIdUsuario() {
		return idUsuario;
	}

	public void setIdUsuario(int idUsuario) {
		this.idUsuario = idUsuario;
	}

	public String getCajero() {
		return cajero;
	}

	public void setCajero(String cajero) {
		this.cajero = cajero;
	}

	public String getFechaApertura() {
		return fechaApertura;
	}

	public void setFechaApertura(String fechaApertura) {
		this.fechaApertura = fechaApertura;
	}

	public String getFechaCierre() {
		return fechaCierre;
	}

	public void setFechaCierre(String fechaCierre) {
		this.fechaCierre = fechaCierre;
	}

	public double getFondoInicial() {
		return fondoInicial;
	}

	public void setFondoInicial(double fondoInicial) {
		this.fondoInicial = fondoInicial;
	}

	public double getGastosTurno() {
		return gastosTurno;
	}

	public void setGastosTurno(double gastosTurno) {
		this.gastosTurno = gastosTurno;
	}

	public double getFondoSiguienteDia() {
		return fondoSiguienteDia;
	}

	public void setFondoSiguienteDia(double fondoSiguienteDia) {
		this.fondoSiguienteDia = fondoSiguienteDia;
	}

	public double getTotalCuaderno() {
		return totalCuaderno;
	}

	public void setTotalCuaderno(double totalCuaderno) {
		this.totalCuaderno = totalCuaderno;
	}

	public double getDiferencia() {
		return diferencia;
	}

	public void setDiferencia(double diferencia) {
		this.diferencia = diferencia;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
		setActivo("ABIERTO".equalsIgnoreCase(estado));
	}

	public String getNotas() {
		return notas;
	}

	public void setNotas(String notas) {
		this.notas = notas;
	}

	public int getPedidosCobrados() {
		return pedidosCobrados;
	}

	public void setPedidosCobrados(int pedidosCobrados) {
		this.pedidosCobrados = pedidosCobrados;
	}

	public int getPedidosDomicilio() {
		return pedidosDomicilio;
	}

	public void setPedidosDomicilio(int pedidosDomicilio) {
		this.pedidosDomicilio = pedidosDomicilio;
	}

	public int getPedidosLocal() {
		return pedidosLocal;
	}

	public void setPedidosLocal(int pedidosLocal) {
		this.pedidosLocal = pedidosLocal;
	}

	public double getVentasEfectivo() {
		return ventasEfectivo;
	}

	public void setVentasEfectivo(double ventasEfectivo) {
		this.ventasEfectivo = ventasEfectivo;
	}

	public double getVentasTarjeta() {
		return ventasTarjeta;
	}

	public void setVentasTarjeta(double ventasTarjeta) {
		this.ventasTarjeta = ventasTarjeta;
	}

	public double getVentasTransferencia() {
		return ventasTransferencia;
	}

	public void setVentasTransferencia(double ventasTransferencia) {
		this.ventasTransferencia = ventasTransferencia;
	}

	public int getCantidadTarjeta() {
		return cantidadTarjeta;
	}

	public void setCantidadTarjeta(int cantidadTarjeta) {
		this.cantidadTarjeta = cantidadTarjeta;
	}

	public int getCantidadTransferencia() {
		return cantidadTransferencia;
	}

	public void setCantidadTransferencia(int cantidadTransferencia) {
		this.cantidadTransferencia = cantidadTransferencia;
	}

	public double getTotalDescuentos() {
		return totalDescuentos;
	}

	public void setTotalDescuentos(double totalDescuentos) {
		this.totalDescuentos = totalDescuentos;
	}

	public double getTotalDevoluciones() {
		return totalDevoluciones;
	}

	public void setTotalDevoluciones(double totalDevoluciones) {
		this.totalDevoluciones = totalDevoluciones;
	}

	public double getTotalVendido() {
		return Math.max(0.0, (ventasEfectivo + ventasTarjeta + ventasTransferencia) - totalDevoluciones);
	}

	public double getEfectivoEnCajaAntesGastos() {
		return Math.max(0.0, (fondoInicial + ventasEfectivo) - totalDevoluciones);
	}

	public double getEfectivoEsperadoNeto() {
		return getEfectivoEnCajaAntesGastos() - (gastosTurno + fondoSiguienteDia);
	}

	@Override
	public String getResumen() {
		return String.format("Turno #%d | %s | %s", getId(), cajero, estado);
	}

	@Override
	public String toString() {
		return "Turno #" + getId() + " — " + (cajero == null ? "" : cajero);
	}
}
