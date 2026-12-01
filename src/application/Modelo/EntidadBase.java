package application.Modelo;

public abstract class EntidadBase {
	private int id;
	private boolean activo;

	public EntidadBase() {
		this.activo = true;
	}

	public EntidadBase(int id, boolean activo) {
		this.id = id;
		this.activo = activo;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public boolean isActivo() {
		return activo;
	}

	public void setActivo(boolean activo) {
		this.activo = activo;
	}

	public abstract String getResumen();
}
