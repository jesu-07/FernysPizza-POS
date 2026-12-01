package application.Modelo;

import java.io.File;
import java.sql.Timestamp;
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
		return parseInt(filas.get(0)[0]);
	}

	public int contarActivos(String tabla) {
		ArrayList<String[]> filas = baseDatos.consultar(tabla, "COUNT(*)", "activo = true");
		if (filas.isEmpty() || filas.get(0).length == 0) {
			return 0;
		}
		return parseInt(filas.get(0)[0]);
	}

	// ==================== CATEGORIAS ====================

	public List<Categoria> listarCategorias() {
		return listarCategorias(true);
	}

	public List<Categoria> listarCategorias(boolean soloActivas) {
		List<Categoria> lista = new ArrayList<>();
		String condicion = soloActivas ? "activo = true ORDER BY nombre" : "1 = 1 ORDER BY activo DESC, nombre";
		ArrayList<String[]> filas = baseDatos.consultar("categorias", "id_categoria, nombre, descripcion, activo",
				condicion);
		for (String[] f : filas) {
			lista.add(new Categoria(parseInt(f[0]), f[1], f[2], parseBoolean(f[3])));
		}
		return lista;
	}

	public boolean guardarCategoria(Categoria categoria) {
		if (categoria.getId() <= 0) {
			int id = baseDatos.insertarYObtenerId("categorias", "nombre, descripcion, activo",
					new Object[] { categoria.getNombre(), categoria.getDescripcion(), categoria.isActivo() });
			if (id > 0) {
				categoria.setId(id);
				return true;
			}
			return false;
		}
		return baseDatos.ejecutarActualizacion(
				"UPDATE categorias SET nombre = ?, descripcion = ?, activo = ? WHERE id_categoria = ?",
				categoria.getNombre(), categoria.getDescripcion(), categoria.isActivo(), categoria.getId());
	}

	public boolean cambiarEstadoCategoria(int idCategoria, boolean activo) {
		return baseDatos.ejecutarActualizacion("UPDATE categorias SET activo = ? WHERE id_categoria = ?", activo,
				idCategoria);
	}

	// ==================== SUBCATEGORIAS ====================

	public List<Subcategoria> listarSubcategorias(Integer idCategoria, boolean soloActivas) {
		List<Subcategoria> lista = new ArrayList<>();
		StringBuilder cond = new StringBuilder();
		if (idCategoria != null && idCategoria > 0) {
			cond.append("id_categoria = ").append(idCategoria);
		}
		if (soloActivas) {
			if (cond.length() > 0) {
				cond.append(" AND ");
			}
			cond.append("activo = true");
		}
		String order = cond.length() > 0 ? cond.toString() + " ORDER BY nombre" : "1 = 1 ORDER BY activo DESC, nombre";
		ArrayList<String[]> filas = baseDatos.consultar("subcategorias",
				"id_subcategoria, id_categoria, nombre, descripcion, activo", order);
		for (String[] f : filas) {
			lista.add(new Subcategoria(parseInt(f[0]), parseInt(f[1]), f[2], f[3], parseBoolean(f[4])));
		}
		return lista;
	}

	public int contarSubcategoriasActivas(int idCategoria) {
		ArrayList<String[]> filas = baseDatos.consultar("subcategorias", "COUNT(*)",
				"id_categoria = " + idCategoria + " AND activo = true");
		if (filas.isEmpty() || filas.get(0).length == 0) {
			return 0;
		}
		return parseInt(filas.get(0)[0]);
	}

	public boolean guardarSubcategoria(Subcategoria sub) {
		if (sub.getId() <= 0) {
			int id = baseDatos.insertarYObtenerId("subcategorias", "id_categoria, nombre, descripcion, activo",
					new Object[] { sub.getIdCategoria(), sub.getNombre(), sub.getDescripcion(), sub.isActivo() });
			if (id > 0) {
				sub.setId(id);
				return true;
			}
			return false;
		}
		return baseDatos.ejecutarActualizacion(
				"UPDATE subcategorias SET id_categoria = ?, nombre = ?, descripcion = ?, activo = ? WHERE id_subcategoria = ?",
				sub.getIdCategoria(), sub.getNombre(), sub.getDescripcion(), sub.isActivo(), sub.getId());
	}

	public boolean cambiarEstadoSubcategoria(int idSubcategoria, boolean activo) {
		return baseDatos.ejecutarActualizacion("UPDATE subcategorias SET activo = ? WHERE id_subcategoria = ?", activo,
				idSubcategoria);
	}

	// ==================== PRODUCTOS ====================

	@Override
	public List<Producto> listarTodos() {
		List<Producto> lista = new ArrayList<>();
		ArrayList<String[]> filas = baseDatos.consultar("productos",
				"id_producto, sku, nombre, descripcion, id_subcategoria, precio_compra, precio_venta, stock_actual, stock_minimo, unidad_medida, imagen_ruta, activo",
				"1 = 1 ORDER BY activo DESC, nombre");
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

	public int guardarProducto(Producto p) {
		if (p.getId() <= 0) {
			int id = baseDatos.insertarYObtenerId("productos",
					"codigo_barras, sku, nombre, descripcion, id_subcategoria, precio_compra, precio_venta, stock_actual, stock_minimo, unidad_medida, imagen_ruta, activo, fecha_registro",
					new Object[] { p.getSku(), p.getSku(), p.getNombre(), p.getDescripcion(), p.getIdSubcategoria(),
							p.getPrecioCompra(), p.getPrecioVenta(), p.getStockActual(), p.getStockMinimo(),
							p.getUnidadMedida(), p.getImagenRuta(), p.isActivo(),
							new Timestamp(System.currentTimeMillis()) });
			if (id > 0) {
				p.setId(id);
			}
			return id;
		}
		boolean ok = baseDatos.ejecutarActualizacion(
				"UPDATE productos SET codigo_barras = ?, sku = ?, nombre = ?, descripcion = ?, id_subcategoria = ?, precio_compra = ?, precio_venta = ?, stock_actual = ?, stock_minimo = ?, unidad_medida = ?, imagen_ruta = ?, activo = ? WHERE id_producto = ?",
				p.getSku(), p.getSku(), p.getNombre(), p.getDescripcion(), p.getIdSubcategoria(), p.getPrecioCompra(),
				p.getPrecioVenta(), p.getStockActual(), p.getStockMinimo(), p.getUnidadMedida(), p.getImagenRuta(),
				p.isActivo(), p.getId());
		return ok ? p.getId() : -1;
	}

	public boolean cambiarEstadoProducto(int idProducto, boolean activo) {
		return baseDatos.ejecutarActualizacion("UPDATE productos SET activo = ? WHERE id_producto = ?", activo,
				idProducto);
	}

	@Override
	public boolean desactivar(int id) {
		return cambiarEstadoProducto(id, false);
	}

	// ==================== TAMANOS DE PRODUCTO ====================

	public List<ProductoTamano> listarTamanosPorProducto(int idProducto, boolean soloActivos) {
		List<ProductoTamano> lista = new ArrayList<>();
		String cond = "id_producto = " + idProducto + (soloActivos ? " AND activo = true" : "") + " ORDER BY precio";
		ArrayList<String[]> filas = baseDatos.consultar("producto_tamanos",
				"id_tamano, id_producto, tamano, precio, activo", cond);
		for (String[] f : filas) {
			lista.add(new ProductoTamano(parseInt(f[0]), parseInt(f[1]), f[2], parseDouble(f[3]), parseBoolean(f[4])));
		}
		return lista;
	}

	public boolean guardarTamano(ProductoTamano tamano) {
		if (tamano.getId() <= 0) {
			int id = baseDatos.insertarYObtenerId("producto_tamanos", "id_producto, tamano, precio, activo",
					new Object[] { tamano.getIdProducto(), tamano.getTamano(), tamano.getPrecio(), tamano.isActivo() });
			if (id > 0) {
				tamano.setId(id);
				return true;
			}
			return false;
		}
		return baseDatos.ejecutarActualizacion(
				"UPDATE producto_tamanos SET tamano = ?, precio = ?, activo = ? WHERE id_tamano = ?",
				tamano.getTamano(), tamano.getPrecio(), tamano.isActivo(), tamano.getId());
	}

	public boolean cambiarEstadoTamano(int idTamano, boolean activo) {
		return baseDatos.ejecutarActualizacion("UPDATE producto_tamanos SET activo = ? WHERE id_tamano = ?", activo,
				idTamano);
	}

	// ==================== EXTRAS CATALOGO ====================

	public List<ExtraCatalogo> listarExtras(boolean soloActivos) {
		List<ExtraCatalogo> lista = new ArrayList<>();
		String cond = soloActivos ? "activo = true ORDER BY nombre" : "1 = 1 ORDER BY activo DESC, nombre";
		ArrayList<String[]> filas = baseDatos.consultar("extras_catalogo",
				"id_extra, nombre, tipo, precio_grande, precio_familiar, precio_jumbo, activo", cond);
		for (String[] f : filas) {
			lista.add(new ExtraCatalogo(parseInt(f[0]), f[1], f[2], parseDouble(f[3]), parseDouble(f[4]),
					parseDouble(f[5]), parseBoolean(f[6])));
		}
		return lista;
	}

	public boolean guardarExtra(ExtraCatalogo extra) {
		if (extra.getId() <= 0) {
			int id = baseDatos.insertarYObtenerId("extras_catalogo",
					"nombre, tipo, precio_grande, precio_familiar, precio_jumbo, activo",
					new Object[] { extra.getNombre(), extra.getTipo(), extra.getPrecioGrande(),
							extra.getPrecioFamiliar(), extra.getPrecioJumbo(), extra.isActivo() });
			if (id > 0) {
				extra.setId(id);
				return true;
			}
			return false;
		}
		return baseDatos.ejecutarActualizacion(
				"UPDATE extras_catalogo SET nombre = ?, tipo = ?, precio_grande = ?, precio_familiar = ?, precio_jumbo = ?, activo = ? WHERE id_extra = ?",
				extra.getNombre(), extra.getTipo(), extra.getPrecioGrande(), extra.getPrecioFamiliar(),
				extra.getPrecioJumbo(), extra.isActivo(), extra.getId());
	}

	public boolean cambiarEstadoExtra(int idExtra, boolean activo) {
		return baseDatos.ejecutarActualizacion("UPDATE extras_catalogo SET activo = ? WHERE id_extra = ?", activo,
				idExtra);
	}

	// ==================== REPARTIDORES ====================

	public List<Repartidor> listarRepartidores(boolean soloActivos) {
		List<Repartidor> lista = new ArrayList<>();
		String cond = soloActivos ? "activo = true ORDER BY nombre" : "1 = 1 ORDER BY activo DESC, nombre";
		ArrayList<String[]> filas = baseDatos.consultar("repartidores", "id_repartidor, nombre, telefono, activo", cond);
		for (String[] f : filas) {
			lista.add(new Repartidor(parseInt(f[0]), f[1], f[2], parseBoolean(f[3])));
		}
		return lista;
	}

	public boolean guardarRepartidor(Repartidor rep) {
		if (rep.getId() <= 0) {
			int id = baseDatos.insertarYObtenerId("repartidores", "nombre, telefono, activo",
					new Object[] { rep.getNombre(), rep.getTelefono(), rep.isActivo() });
			if (id > 0) {
				rep.setId(id);
				return true;
			}
			return false;
		}
		return baseDatos.ejecutarActualizacion(
				"UPDATE repartidores SET nombre = ?, telefono = ?, activo = ? WHERE id_repartidor = ?",
				rep.getNombre(), rep.getTelefono(), rep.isActivo(), rep.getId());
	}

	public boolean cambiarEstadoRepartidor(int idRepartidor, boolean activo) {
		return baseDatos.ejecutarActualizacion("UPDATE repartidores SET activo = ? WHERE id_repartidor = ?", activo,
				idRepartidor);
	}

	// ==================== UTILIDADES PRIVADAS ====================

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
