package application.Modelo;

import java.util.Map;

public class ReporteInventario extends ReporteBase {
	private final boolean filtroSoloActivos;
	private final boolean filtroCategoria;
	private final boolean filtroSubcategoria;
	private boolean soloActivos = true;
	private int idCategoria = 0;
	private int idSubcategoria = 0;

	public ReporteInventario(String codigo, String titulo, String descripcion, String rutaJrxml,
			boolean filtroSoloActivos, boolean filtroCategoria, boolean filtroSubcategoria) {
		super(codigo, "Inventario", titulo, descripcion, rutaJrxml);
		this.filtroSoloActivos = filtroSoloActivos;
		this.filtroCategoria = filtroCategoria;
		this.filtroSubcategoria = filtroSubcategoria;
	}

	public boolean isSoloActivos() {
		return soloActivos;
	}

	public void setSoloActivos(boolean soloActivos) {
		this.soloActivos = soloActivos;
	}

	public int getIdCategoria() {
		return idCategoria;
	}

	public void setIdCategoria(int idCategoria) {
		this.idCategoria = idCategoria;
	}

	public int getIdSubcategoria() {
		return idSubcategoria;
	}

	public void setIdSubcategoria(int idSubcategoria) {
		this.idSubcategoria = idSubcategoria;
	}

	@Override
	public boolean usaSoloActivos() {
		return filtroSoloActivos;
	}

	@Override
	public boolean usaCategoria() {
		return filtroCategoria;
	}

	@Override
	public boolean usaSubcategoria() {
		return filtroSubcategoria;
	}

	@Override
	public Map<String, Object> construirParametros() {
		Map<String, Object> params = crearParametrosBase();
		if (filtroSoloActivos) {
			params.put("SOLO_ACTIVOS", Boolean.valueOf(soloActivos));
		}
		if (filtroCategoria) {
			params.put("ID_CATEGORIA", Integer.valueOf(idCategoria));
		}
		if (filtroSubcategoria) {
			params.put("ID_SUBCATEGORIA", Integer.valueOf(idSubcategoria));
		}
		return params;
	}
}
