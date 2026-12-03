package application.Modelo;

import java.util.Locale;

public class Insumo extends EntidadBase {
	private String sku;
	private String nombre;
	private String categoriaInsumo;
	private String unidadBase;
	private String unidadPresentacion;
	private int factorConversion;
	private int stockActual;
	private int stockMinimo;

	public Insumo() {
		super();
		this.factorConversion = 1;
	}

	public Insumo(int id, String sku, String nombre, String categoriaInsumo, String unidadBase,
			String unidadPresentacion, int factorConversion, int stockActual, int stockMinimo, boolean activo) {
		super(id, activo);
		this.sku = sku;
		this.nombre = nombre;
		this.categoriaInsumo = categoriaInsumo;
		this.unidadBase = unidadBase;
		this.unidadPresentacion = unidadPresentacion;
		this.factorConversion = Math.max(1, factorConversion);
		this.stockActual = stockActual;
		this.stockMinimo = stockMinimo;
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

	public String getCategoriaInsumo() {
		return categoriaInsumo;
	}

	public void setCategoriaInsumo(String categoriaInsumo) {
		this.categoriaInsumo = categoriaInsumo;
	}

	public String getUnidadBase() {
		return unidadBase;
	}

	public void setUnidadBase(String unidadBase) {
		this.unidadBase = unidadBase;
	}

	public String getUnidadPresentacion() {
		return unidadPresentacion;
	}

	public void setUnidadPresentacion(String unidadPresentacion) {
		this.unidadPresentacion = unidadPresentacion;
	}

	public int getFactorConversion() {
		return factorConversion;
	}

	public void setFactorConversion(int factorConversion) {
		this.factorConversion = Math.max(1, factorConversion);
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

	public boolean isStockBajo() {
		return stockActual <= stockMinimo;
	}

	public String formatearCantidad(int cantidadBase) {
		if (factorConversion > 1) {
			double pres = cantidadBase / (double) factorConversion;
			return String.format(Locale.US, "%.2f %s (%d %s)", pres, unidadPresentacion, cantidadBase, unidadBase);
		}
		return cantidadBase + " " + unidadBase;
	}

	public String formatearStockPresentacion() {
		return formatearCantidad(stockActual);
	}

	public String formatearMinimoPresentacion() {
		return formatearCantidad(stockMinimo);
	}

	@Override
	public String getResumen() {
		return String.format(Locale.US, "%s | %s", nombre, formatearStockPresentacion());
	}
}
