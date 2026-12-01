package application.Modelo;

public class Producto extends EntidadBase {
	private String sku;
	private String nombre;
	private String descripcion;
	private int idSubcategoria;
	private double precioCompra;
	private double precioVenta;
	private int stockActual;
	private int stockMinimo;
	private String unidadMedida;
	private String imagenRuta;

	public Producto() {
		super();
	}

	public Producto(int id, String sku, String nombre, String descripcion, int idSubcategoria, double precioCompra,
			double precioVenta, int stockActual, int stockMinimo, String unidadMedida, String imagenRuta,
			boolean activo) {
		super(id, activo);
		this.sku = sku;
		this.nombre = nombre;
		this.descripcion = descripcion;
		this.idSubcategoria = idSubcategoria;
		this.precioCompra = precioCompra;
		this.precioVenta = precioVenta;
		this.stockActual = stockActual;
		this.stockMinimo = stockMinimo;
		this.unidadMedida = unidadMedida;
		this.imagenRuta = imagenRuta;
	}

	public String getSku() {
		return sku;
	}

	public void setSku(String sku) {
		this.sku = sku;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public int getIdSubcategoria() {
		return idSubcategoria;
	}

	public void setIdSubcategoria(int idSubcategoria) {
		this.idSubcategoria = idSubcategoria;
	}

	public double getPrecioCompra() {
		return precioCompra;
	}

	public void setPrecioCompra(double precioCompra) {
		this.precioCompra = precioCompra;
	}

	public double getPrecioVenta() {
		return precioVenta;
	}

	public void setPrecioVenta(double precioVenta) {
		this.precioVenta = precioVenta;
	}

	public int getStockActual() {
		return stockActual;
	}

	public void setStockActual(int stockActual) {
		this.stockActual = stockActual;
	}

	public int getStockMinimo() {
		return stockMinimo;
	}

	public void setStockMinimo(int stockMinimo) {
		this.stockMinimo = stockMinimo;
	}

	public String getUnidadMedida() {
		return unidadMedida;
	}

	public void setUnidadMedida(String unidadMedida) {
		this.unidadMedida = unidadMedida;
	}

	public String getImagenRuta() {
		return imagenRuta;
	}

	public void setImagenRuta(String imagenRuta) {
		this.imagenRuta = imagenRuta;
	}

	public boolean isStockBajo() {
		return stockActual <= stockMinimo;
	}

	@Override
	public String getResumen() {
		return String.format("%s | $%.2f | Stock: %d", nombre, precioVenta, stockActual);
	}
}
