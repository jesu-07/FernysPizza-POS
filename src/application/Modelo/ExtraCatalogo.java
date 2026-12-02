package application.Modelo;

public class ExtraCatalogo extends EntidadBase {
	private String nombre;
	private String tipo;
	private double precioGrande;
	private double precioFamiliar;
	private double precioJumbo;

	public ExtraCatalogo() {
		super();
	}

	public ExtraCatalogo(int id, String nombre, String tipo, double precioGrande, double precioFamiliar,
			double precioJumbo, boolean activo) {
		super(id, activo);
		this.nombre = nombre;
		this.tipo = tipo;
		this.precioGrande = precioGrande;
		this.precioFamiliar = precioFamiliar;
		this.precioJumbo = precioJumbo;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	public double getPrecioGrande() {
		return precioGrande;
	}

	public void setPrecioGrande(double precioGrande) {
		this.precioGrande = precioGrande;
	}

	public double getPrecioFamiliar() {
		return precioFamiliar;
	}

	public void setPrecioFamiliar(double precioFamiliar) {
		this.precioFamiliar = precioFamiliar;
	}

	public double getPrecioJumbo() {
		return precioJumbo;
	}

	public void setPrecioJumbo(double precioJumbo) {
		this.precioJumbo = precioJumbo;
	}

	public double getPrecioPorTamano(String tamano) {
		if (tamano == null) {
			return precioGrande;
		}
		String t = tamano.trim().toLowerCase();
		if (t.contains("jumbo")) {
			return precioJumbo;
		}
		if (t.contains("familiar")) {
			return precioFamiliar;
		}
		return precioGrande;
	}

	@Override
	public String getResumen() {
		return String.format("%s (%s) — G:$%.2f F:$%.2f J:$%.2f", nombre, tipo, precioGrande, precioFamiliar,
				precioJumbo);
	}
}
