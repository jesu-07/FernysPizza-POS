package application.Modelo;

public class Repartidor extends EntidadBase {
	private String nombre;
	private String telefono;

	public Repartidor() {
		super();
	}

	public Repartidor(int id, String nombre, String telefono, boolean activo) {
		super(id, activo);
		this.nombre = nombre;
		this.telefono = telefono;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	@Override
	public String getResumen() {
		return nombre + (isActivo() ? "" : " (Inactivo)");
	}

	@Override
	public String toString() {
		return getResumen();
	}
}
