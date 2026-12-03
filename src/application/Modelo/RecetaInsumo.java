package application.Modelo;

public class RecetaInsumo extends EntidadBase {
	private int idProducto;
	private int idInsumo;
	private String nombreInsumo;
	private String unidadBase;
	private int cantidadGrande;
	private int cantidadFamiliar;
	private int cantidadJumbo;
	private int cantidadUnica;
	private boolean opcional;
	private String palabrasExclusion;
	private String tipoRol;

	public RecetaInsumo() {
		super();
	}

	public RecetaInsumo(int id, int idProducto, int idInsumo, String nombreInsumo, String unidadBase,
			int cantidadGrande, int cantidadFamiliar, int cantidadJumbo, int cantidadUnica, boolean opcional,
			String palabrasExclusion, String tipoRol) {
		super(id, true);
		this.idProducto = idProducto;
		this.idInsumo = idInsumo;
		this.nombreInsumo = nombreInsumo;
		this.unidadBase = unidadBase;
		this.cantidadGrande = cantidadGrande;
		this.cantidadFamiliar = cantidadFamiliar;
		this.cantidadJumbo = cantidadJumbo;
		this.cantidadUnica = cantidadUnica;
		this.opcional = opcional;
		this.palabrasExclusion = palabrasExclusion;
		this.tipoRol = tipoRol;
	}

	public int getIdProducto() {
		return idProducto;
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

	public int getCantidadGrande() {
		return cantidadGrande;
	}

	public int getCantidadFamiliar() {
		return cantidadFamiliar;
	}

	public int getCantidadJumbo() {
		return cantidadJumbo;
	}

	public int getCantidadUnica() {
		return cantidadUnica;
	}

	public boolean isOpcional() {
		return opcional;
	}

	public String getPalabrasExclusion() {
		return palabrasExclusion;
	}

	public String getTipoRol() {
		return tipoRol;
	}

	public int getCantidadPorTamano(String tamano) {
		if (cantidadUnica > 0 && cantidadGrande == 0 && cantidadFamiliar == 0 && cantidadJumbo == 0) {
			return cantidadUnica;
		}
		if (cantidadUnica > 0 && (tamano == null || tamano.trim().isEmpty() || "Único".equalsIgnoreCase(tamano.trim())
				|| "Unico".equalsIgnoreCase(tamano.trim()))) {
			return cantidadUnica;
		}
		if (tamano != null) {
			String t = tamano.trim().toLowerCase();
			if (t.contains("familiar")) {
				return cantidadFamiliar > 0 ? cantidadFamiliar : cantidadGrande;
			}
			if (t.contains("jumbo")) {
				return cantidadJumbo > 0 ? cantidadJumbo : cantidadGrande;
			}
			if (t.contains("grande")) {
				return cantidadGrande;
			}
		}
		return cantidadGrande > 0 ? cantidadGrande : cantidadUnica;
	}

	@Override
	public String getResumen() {
		return String.format("%s (%d/%d/%d)", nombreInsumo, cantidadGrande, cantidadFamiliar, cantidadJumbo);
	}
}
