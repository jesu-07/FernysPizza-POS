package application.Modelo;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MDatos implements GestionDatos<Producto> {
	private static final String RUTA_BD = "fernys_pizza.accdb";
	private ConexionBD conexionAccess;
	private BaseDatos baseDatos;

	public MDatos() {
		File archivo = new File(RUTA_BD);
		this.conexionAccess = new Conexion_Access("localhost", archivo.getAbsolutePath(), "", "");
		this.baseDatos = new BaseDatos(this.conexionAccess.getConexion());
	}

	public boolean isConectado() {
		try {
			return conexionAccess != null && conexionAccess.getConexion() != null
					&& !conexionAccess.getConexion().isClosed();
		} catch (Exception e) {
			return false;
		}
	}

	public BaseDatos getBaseDatos() {
		return baseDatos;
	}

	public void cerrar() {
		if (conexionAccess != null) {
			conexionAccess.cerrarConexion();
		}
	}

	public int contarRegistros(String tabla) {
		ArrayList<String[]> filas = baseDatos.consultar(tabla, "COUNT(*)", null);
		if (filas.isEmpty() || filas.get(0).length == 0) {
			return 0;
		}
		try {
			return Integer.parseInt(filas.get(0)[0]);
		} catch (Exception e) {
			return 0;
		}
	}

	public List<Categoria> listarCategorias() {
		List<Categoria> lista = new ArrayList<>();
		ArrayList<String[]> filas = baseDatos.consultar("categorias", "id_categoria, nombre, descripcion, activo",
				"activo = true");
		for (String[] f : filas) {
			lista.add(new Categoria(parseInt(f[0]), f[1], f[2], parseBoolean(f[3])));
		}
		return lista;
	}

	@Override
	public List<Producto> listarTodos() {
		List<Producto> lista = new ArrayList<>();
		ArrayList<String[]> filas = baseDatos.consultar("productos",
				"id_producto, sku, nombre, descripcion, id_subcategoria, precio_compra, precio_venta, stock_actual, stock_minimo, unidad_medida, imagen_ruta, activo",
				null);
		for (String[] f : filas) {
			lista.add(mapearProducto(f));
		}
		return lista;
	}

	@Override
	public Producto buscarPorId(int id) {
		ArrayList<String[]> filas = baseDatos.consultar("productos",
				"id_producto, sku, nombre, descripcion, id_subcategoria, precio_compra, precio_venta, stock_actual, stock_minimo, unidad_medida, imagen_ruta, activo",
				"id_producto = " + id);
		if (filas.isEmpty()) {
			return null;
		}
		return mapearProducto(filas.get(0));
	}

	@Override
	public boolean desactivar(int id) {
		return baseDatos.ejecutarActualizacion("UPDATE productos SET activo = ? WHERE id_producto = ?", false, id);
	}

	private Producto mapearProducto(String[] f) {
		return new Producto(parseInt(f[0]), f[1], f[2], f[3], parseInt(f[4]), parseDouble(f[5]), parseDouble(f[6]),
				parseInt(f[7]), parseInt(f[8]), f[9], f[10], parseBoolean(f[11]));
	}

	private int parseInt(String val) {
		try {
			return val == null ? 0 : Integer.parseInt(val.trim());
		} catch (Exception e) {
			return 0;
		}
	}

	private double parseDouble(String val) {
		try {
			return val == null ? 0.0 : Double.parseDouble(val.trim());
		} catch (Exception e) {
			return 0.0;
		}
	}

	private boolean parseBoolean(String val) {
		if (val == null) {
			return false;
		}
		String v = val.trim().toLowerCase();
		return v.equals("true") || v.equals("1") || v.equals("si") || v.equals("yes");
	}
}
