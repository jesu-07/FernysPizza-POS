package application.Modelo;

public class ProductoTamano extends EntidadBase {
	private int idProducto;
	private String tamano;
	private double precio;

	public ProductoTamano() {
		super();
	}

	public ProductoTamano(int id, int idProducto, String tamano, double precio, boolean activo) {
		super(id, activo);
		this.idProducto = idProducto;
		this.tamano = tamano;
		this.precio = precio;
	}

	public int getIdProducto() {
		return idProducto;
	}

	public void setIdProducto(int idProducto) {
		this.idProducto = idProducto;
	}

	public String getTamano() {
		return tamano;
	}

	public void setTamano(String tamano) {
		this.tamano = tamano;
	}

	public double getPrecio() {
		return precio;
	}

	public void setPrecio(double precio) {
		this.precio = precio;
	}

	@Override
	public String getResumen() {
		return String.format("%s - $%.2f%s", tamano, precio, isActivo() ? "" : " (Inactivo)");
	}
}
