package application.Modelo;

import java.io.File;
import java.sql.Connection;
import java.sql.Timestamp;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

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

	public Connection getConexion() {
		return conexionAccess != null ? conexionAccess.getConexion() : null;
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

	public Map<Integer, List<ProductoTamano>> listarMapaTamanosActivos() {
		Map<Integer, List<ProductoTamano>> mapa = new HashMap<>();
		ArrayList<String[]> filas = baseDatos.consultar("producto_tamanos",
				"id_tamano, id_producto, tamano, precio, activo", "activo = true ORDER BY precio");
		for (String[] f : filas) {
			ProductoTamano t = new ProductoTamano(parseInt(f[0]), parseInt(f[1]), f[2], parseDouble(f[3]),
					parseBoolean(f[4]));
			mapa.computeIfAbsent(t.getIdProducto(), k -> new ArrayList<>()).add(t);
		}
		return mapa;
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

	// ==================== TURNOS, CORTE Y COTEJO ====================

	public int obtenerIdUsuarioPorDefecto() {
		ArrayList<String[]> filas = baseDatos.consultarSql(
				"SELECT TOP 1 id_usuario FROM usuarios WHERE activo = true ORDER BY id_usuario");
		if (filas.isEmpty()) {
			return 1;
		}
		return parseInt(filas.get(0)[0]);
	}

	public TurnoCorte obtenerTurnoAbierto() {
		ArrayList<String[]> filas = baseDatos.consultarSql(
				"SELECT TOP 1 id_turno, id_usuario, cajero, fecha_apertura, fecha_cierre, fondo_inicial, gastos_turno, fondo_siguiente_dia, total_cuaderno, diferencia, estado, notas "
						+ "FROM turnos_cortes WHERE estado = ? ORDER BY id_turno DESC",
				"ABIERTO");
		if (filas.isEmpty()) {
			return null;
		}
		TurnoCorte turno = mapearTurno(filas.get(0));
		calcularResumenTurno(turno);
		return turno;
	}

	public TurnoCorte abrirTurno(String cajero, double fondoInicial) {
		if (obtenerTurnoAbierto() != null) {
			return null;
		}
		int idUsuario = obtenerIdUsuarioPorDefecto();
		String cajeroFinal = (cajero == null || cajero.trim().isEmpty()) ? "Caja Principal" : cajero.trim();
		Timestamp ahora = Timestamp.valueOf(LocalDateTime.now());
		int id = baseDatos.insertarYObtenerId("turnos_cortes",
				"id_usuario, cajero, fecha_apertura, fondo_inicial, gastos_turno, fondo_siguiente_dia, total_cuaderno, diferencia, estado, notas",
				new Object[] { idUsuario, cajeroFinal, ahora, fondoInicial, 0.0, 0.0, 0.0, 0.0, "ABIERTO", "" });
		if (id <= 0) {
			return null;
		}
		return obtenerTurnoAbierto();
	}

	public void calcularResumenTurno(TurnoCorte turno) {
		if (turno == null) {
			return;
		}
		ArrayList<String[]> ventas = baseDatos.consultarSql(
				"SELECT id_venta, canal_venta, descuento, total, metodo_pago FROM ventas WHERE id_turno = ? AND estado <> ?",
				turno.getId(), "CANCELADA");

		int totalPedidos = ventas.size();
		int dom = 0;
		int loc = 0;
		double descuentos = 0.0;
		for (String[] v : ventas) {
			String canal = v[1] == null ? "" : v[1].trim().toLowerCase();
			if (canal.contains("domicilio")) {
				dom++;
			} else if (canal.contains("local")) {
				loc++;
			}
			descuentos += parseDouble(v[2]);
		}

		ArrayList<String[]> pagos = baseDatos.consultarSql(
				"SELECT p.id_venta, p.metodo_pago, p.monto, p.cambio "
						+ "FROM pagos_venta p INNER JOIN ventas v ON p.id_venta = v.id_venta "
						+ "WHERE v.id_turno = ? AND v.estado <> ?",
				turno.getId(), "CANCELADA");

		double ef = 0.0;
		double tar = 0.0;
		double tra = 0.0;
		int cantTar = 0;
		int cantTra = 0;

		if (!pagos.isEmpty()) {
			for (String[] p : pagos) {
				String metodo = p[1] == null ? "" : p[1].trim().toLowerCase();
				double monto = parseDouble(p[2]);
				double cambio = parseDouble(p[3]);
				if (metodo.contains("efectivo")) {
					ef += monto;
				} else if (metodo.contains("tarjeta")) {
					tar += monto;
					cantTar++;
				} else if (metodo.contains("transfer")) {
					tra += monto;
					cantTra++;
				}
			}
		} else {
			for (String[] v : ventas) {
				double total = parseDouble(v[3]);
				String metodo = v[4] == null ? "" : v[4].trim().toLowerCase();
				if (metodo.contains("tarjeta")) {
					tar += total;
					cantTar++;
				} else if (metodo.contains("transfer")) {
					tra += total;
					cantTra++;
				} else {
					ef += total;
				}
			}
		}

		ArrayList<String[]> devs = baseDatos.consultarSql(
				"SELECT COALESCE(SUM(d.total_devuelto), 0) "
						+ "FROM devoluciones d INNER JOIN ventas v ON d.id_venta = v.id_venta "
						+ "WHERE v.id_turno = ? AND v.estado <> ?",
				turno.getId(), "CANCELADA");
		double totalDev = devs.isEmpty() ? 0.0 : parseDouble(devs.get(0)[0]);

		turno.setPedidosCobrados(totalPedidos);
		turno.setPedidosDomicilio(dom);
		turno.setPedidosLocal(loc);
		turno.setTotalDescuentos(descuentos);
		turno.setTotalDevoluciones(totalDev);
		turno.setVentasEfectivo(ef);
		turno.setVentasTarjeta(tar);
		turno.setVentasTransferencia(tra);
		turno.setCantidadTarjeta(cantTar);
		turno.setCantidadTransferencia(cantTra);
	}

	public boolean cerrarTurno(TurnoCorte turno, double gastosTurno, double fondoSiguienteDia,
			double efectivoContado, double tarjetaCuaderno, double transferenciaCuaderno, String detalleGastos) {
		if (turno == null) {
			return false;
		}
		calcularResumenTurno(turno);
		double efectivoEsperadoNeto = turno.getEfectivoEnCajaAntesGastos() - (gastosTurno + fondoSiguienteDia);
		double diffEfectivo = efectivoContado - efectivoEsperadoNeto;
		double diffTarjeta = tarjetaCuaderno - turno.getVentasTarjeta();
		double diffTransf = transferenciaCuaderno - turno.getVentasTransferencia();
		double totalCuaderno = efectivoContado + tarjetaCuaderno + transferenciaCuaderno;

		String notasLimpias = (detalleGastos == null || detalleGastos.trim().isEmpty()) ? "Sin gastos adicionales"
				: detalleGastos.trim();
		String resumenNotas = String.format(
				"%s | Efec: $%.2f (dif %+.2f) | Tarj: $%.2f (dif %+.2f) | Transf: $%.2f (dif %+.2f)",
				notasLimpias, efectivoContado, diffEfectivo, tarjetaCuaderno, diffTarjeta, transferenciaCuaderno,
				diffTransf);
		if (resumenNotas.length() > 250) {
			resumenNotas = resumenNotas.substring(0, 250);
		}

		Timestamp ahora = Timestamp.valueOf(LocalDateTime.now());
		boolean ok = baseDatos.ejecutarActualizacion(
				"UPDATE turnos_cortes SET fecha_cierre = ?, gastos_turno = ?, fondo_siguiente_dia = ?, total_cuaderno = ?, diferencia = ?, estado = ?, notas = ? WHERE id_turno = ?",
				ahora, gastosTurno, fondoSiguienteDia, totalCuaderno, diffEfectivo, "CERRADO", resumenNotas,
				turno.getId());
		if (ok) {
			turno.setFechaCierre(ahora.toString());
			turno.setGastosTurno(gastosTurno);
			turno.setFondoSiguienteDia(fondoSiguienteDia);
			turno.setTotalCuaderno(totalCuaderno);
			turno.setDiferencia(diffEfectivo);
			turno.setEstado("CERRADO");
			turno.setNotas(resumenNotas);
		}
		return ok;
	}

	public List<TurnoCorte> listarCortesCerrados(LocalDate fechaFiltro) {
		List<TurnoCorte> lista = new ArrayList<>();
		ArrayList<String[]> filas;
		if (fechaFiltro != null) {
			Timestamp inicio = Timestamp.valueOf(fechaFiltro.atStartOfDay());
			Timestamp fin = Timestamp.valueOf(fechaFiltro.plusDays(1).atStartOfDay());
			filas = baseDatos.consultarSql(
					"SELECT id_turno, id_usuario, cajero, fecha_apertura, fecha_cierre, fondo_inicial, gastos_turno, fondo_siguiente_dia, total_cuaderno, diferencia, estado, notas "
							+ "FROM turnos_cortes WHERE estado = ? AND fecha_apertura >= ? AND fecha_apertura < ? ORDER BY id_turno DESC",
					"CERRADO", inicio, fin);
		} else {
			filas = baseDatos.consultarSql(
					"SELECT id_turno, id_usuario, cajero, fecha_apertura, fecha_cierre, fondo_inicial, gastos_turno, fondo_siguiente_dia, total_cuaderno, diferencia, estado, notas "
							+ "FROM turnos_cortes WHERE estado = ? ORDER BY id_turno DESC",
					"CERRADO");
		}
		for (String[] f : filas) {
			TurnoCorte t = mapearTurno(f);
			calcularResumenTurno(t);
			lista.add(t);
		}
		return lista;
	}

	public List<TurnoCorte> listarTurnosPorFecha(LocalDate fecha) {
		List<TurnoCorte> lista = new ArrayList<>();
		if (fecha == null) {
			return lista;
		}
		Timestamp inicio = Timestamp.valueOf(fecha.atStartOfDay());
		Timestamp fin = Timestamp.valueOf(fecha.plusDays(1).atStartOfDay());
		ArrayList<String[]> filas = baseDatos.consultarSql(
				"SELECT id_turno, id_usuario, cajero, fecha_apertura, fecha_cierre, fondo_inicial, gastos_turno, fondo_siguiente_dia, total_cuaderno, diferencia, estado, notas "
						+ "FROM turnos_cortes WHERE fecha_apertura >= ? AND fecha_apertura < ? ORDER BY id_turno DESC",
				inicio, fin);
		for (String[] f : filas) {
			lista.add(mapearTurno(f));
		}
		return lista;
	}

	public List<PagoCotejo> listarPagosCotejo(LocalDate fecha, Integer idTurno, String metodoFiltro) {
		List<PagoCotejo> lista = new ArrayList<>();
		if (fecha == null) {
			return lista;
		}
		Timestamp inicio = Timestamp.valueOf(fecha.atStartOfDay());
		Timestamp fin = Timestamp.valueOf(fecha.plusDays(1).atStartOfDay());

		StringBuilder sql = new StringBuilder(
				"SELECT p.id_pago, p.id_venta, v.folio, p.fecha_pago, v.nombre_cliente_pedido, v.canal_venta, p.metodo_pago, p.monto, v.id_turno "
						+ "FROM pagos_venta p INNER JOIN ventas v ON p.id_venta = v.id_venta "
						+ "WHERE v.estado <> ? AND p.fecha_pago >= ? AND p.fecha_pago < ? AND UPPER(p.metodo_pago) = ?");
		List<Object> params = new ArrayList<>();
		params.add("CANCELADA");
		params.add(inicio);
		params.add(fin);
		params.add(metodoFiltro == null ? "" : metodoFiltro.trim().toUpperCase());

		if (idTurno != null && idTurno > 0) {
			sql.append(" AND v.id_turno = ?");
			params.add(idTurno);
		}
		sql.append(" ORDER BY p.id_pago DESC");

		ArrayList<String[]> filas = baseDatos.consultarSql(sql.toString(), params.toArray());
		for (String[] f : filas) {
			lista.add(new PagoCotejo(parseInt(f[0]), parseInt(f[1]), f[2], f[3],
					(f[4] == null || f[4].isBlank()) ? "Cliente" : f[4],
					(f[5] == null || f[5].isBlank()) ? "Local" : f[5], f[6], parseDouble(f[7]), parseInt(f[8])));
		}
		return lista;
	}

	private TurnoCorte mapearTurno(String[] f) {
		return new TurnoCorte(parseInt(f[0]), parseInt(f[1]), f[2], f[3], f[4], parseDouble(f[5]), parseDouble(f[6]),
				parseDouble(f[7]), parseDouble(f[8]), parseDouble(f[9]), f[10], f[11]);
	}

	// ==================== INVENTARIO ====================

	public List<Producto> listarProductosActivos() {
		List<Producto> lista = new ArrayList<>();
		ArrayList<String[]> filas = baseDatos.consultar("productos",
				"id_producto, sku, nombre, descripcion, id_subcategoria, precio_compra, precio_venta, stock_actual, stock_minimo, unidad_medida, imagen_ruta, activo",
				"activo = true ORDER BY nombre");
		for (String[] f : filas) {
			lista.add(mapearProducto(f));
		}
		return lista;
	}

	public List<Producto> listarProductosStockBajo() {
		List<Producto> lista = new ArrayList<>();
		ArrayList<String[]> filas = baseDatos.consultar("productos",
				"id_producto, sku, nombre, descripcion, id_subcategoria, precio_compra, precio_venta, stock_actual, stock_minimo, unidad_medida, imagen_ruta, activo",
				"activo = true AND stock_actual <= stock_minimo ORDER BY stock_actual ASC, nombre");
		for (String[] f : filas) {
			lista.add(mapearProducto(f));
		}
		return lista;
	}

	public boolean registrarMovimientoInventario(int idProducto, String tipoMovimiento, int cantidad, String motivo) {
		Producto producto = buscarPorId(idProducto);
		if (producto == null || tipoMovimiento == null) {
			return false;
		}
		String tipo = tipoMovimiento.trim().toUpperCase();
		int stockAnterior = producto.getStockActual();
		int stockNuevo;
		int cantidadMovimiento;

		if ("ENTRADA".equals(tipo) || "DEVOLUCION".equals(tipo)) {
			if (cantidad <= 0) {
				return false;
			}
			stockNuevo = stockAnterior + cantidad;
			cantidadMovimiento = cantidad;
		} else if ("SALIDA".equals(tipo) || "VENTA".equals(tipo)) {
			if (cantidad <= 0 || cantidad > stockAnterior) {
				return false;
			}
			stockNuevo = stockAnterior - cantidad;
			cantidadMovimiento = cantidad;
		} else if ("AJUSTE".equals(tipo)) {
			if (cantidad < 0) {
				return false;
			}
			stockNuevo = cantidad;
			cantidadMovimiento = Math.abs(stockNuevo - stockAnterior);
		} else {
			return false;
		}

		boolean actualizado = baseDatos.ejecutarActualizacion(
				"UPDATE productos SET stock_actual = ? WHERE id_producto = ?", stockNuevo, idProducto);
		if (!actualizado) {
			return false;
		}

		String motivoFinal = (motivo == null || motivo.trim().isEmpty()) ? tipo : motivo.trim();
		int idUsuario = obtenerIdUsuarioPorDefecto();
		Timestamp ahora = Timestamp.valueOf(LocalDateTime.now());
		int idMovimiento = baseDatos.insertarYObtenerId("movimientos_inventario",
				"id_producto, id_usuario, tipo_movimiento, cantidad, stock_anterior, stock_nuevo, motivo, fecha_movimiento",
				new Object[] { idProducto, idUsuario, tipo, cantidadMovimiento, stockAnterior, stockNuevo, motivoFinal,
						ahora });
		return idMovimiento > 0;
	}

	public boolean actualizarStockMinimo(int idProducto, int stockMinimo) {
		if (idProducto <= 0 || stockMinimo < 0) {
			return false;
		}
		return baseDatos.ejecutarActualizacion("UPDATE productos SET stock_minimo = ? WHERE id_producto = ?",
				stockMinimo, idProducto);
	}

	public List<MovimientoInventario> listarMovimientosInventario(LocalDate fecha, String tipoFiltro,
			String textoProducto) {
		List<MovimientoInventario> lista = new ArrayList<>();
		StringBuilder sql = new StringBuilder(
				"SELECT m.id_movimiento, m.id_producto, p.nombre, m.id_usuario, m.tipo_movimiento, m.cantidad, m.stock_anterior, m.stock_nuevo, m.motivo, m.fecha_movimiento "
						+ "FROM movimientos_inventario m INNER JOIN productos p ON m.id_producto = p.id_producto WHERE 1 = 1");
		List<Object> params = new ArrayList<>();

		if (fecha != null) {
			Timestamp inicio = Timestamp.valueOf(fecha.atStartOfDay());
			Timestamp fin = Timestamp.valueOf(fecha.plusDays(1).atStartOfDay());
			sql.append(" AND m.fecha_movimiento >= ? AND m.fecha_movimiento < ?");
			params.add(inicio);
			params.add(fin);
		}
		if (tipoFiltro != null && !tipoFiltro.trim().isEmpty() && !"Todos".equalsIgnoreCase(tipoFiltro.trim())) {
			sql.append(" AND m.tipo_movimiento = ?");
			params.add(tipoFiltro.trim().toUpperCase());
		}
		if (textoProducto != null && !textoProducto.trim().isEmpty()) {
			String filtro = "%" + textoProducto.trim().toLowerCase() + "%";
			sql.append(" AND (LOWER(p.nombre) LIKE ? OR LOWER(p.sku) LIKE ?)");
			params.add(filtro);
			params.add(filtro);
		}
		sql.append(" ORDER BY m.id_movimiento DESC");

		ArrayList<String[]> filas = baseDatos.consultarSql(sql.toString(), params.toArray());
		for (String[] f : filas) {
			lista.add(new MovimientoInventario(parseInt(f[0]), parseInt(f[1]), f[2], parseInt(f[3]), f[4],
					parseInt(f[5]), parseInt(f[6]), parseInt(f[7]), f[8], f[9]));
		}
		return lista;
	}

	// ==================== VENTAS Y CLIENTES ====================

	public Cliente buscarClientePorTelefono(String telefono) {
		if (telefono == null || telefono.trim().isEmpty()) {
			return null;
		}
		String tel = telefono.trim();
		ArrayList<String[]> filas = baseDatos.consultarSql(
				"SELECT TOP 1 id_cliente, nombre, telefono, email, direccion, activo FROM clientes WHERE telefono = ? ORDER BY id_cliente DESC",
				tel);
		if (!filas.isEmpty()) {
			String[] f = filas.get(0);
			return new Cliente(parseInt(f[0]), f[1], f[2], f[3], f[4], parseBoolean(f[5]));
		}
		ArrayList<String[]> ventasPrev = baseDatos.consultarSql(
				"SELECT TOP 1 nombre_cliente_pedido, telefono_cliente, direccion_entrega FROM ventas WHERE telefono_cliente = ? ORDER BY id_venta DESC",
				tel);
		if (!ventasPrev.isEmpty()) {
			String[] v = ventasPrev.get(0);
			return new Cliente(0, v[0], v[1], "", v[2], true);
		}
		return null;
	}

	public List<Cliente> buscarClientesPorPrefijo(String prefijo) {
		List<Cliente> lista = new ArrayList<>();
		if (prefijo == null || prefijo.trim().length() < 2) {
			return lista;
		}
		String patron = prefijo.trim() + "%";
		ArrayList<String[]> filas = baseDatos.consultarSql(
				"SELECT TOP 8 id_cliente, nombre, telefono, email, direccion, activo FROM clientes WHERE activo = true AND telefono LIKE ? ORDER BY nombre",
				patron);
		for (String[] f : filas) {
			lista.add(new Cliente(parseInt(f[0]), f[1], f[2], f[3], f[4], parseBoolean(f[5])));
		}
		return lista;
	}

	public int obtenerOCrearCliente(String nombre, String telefono, String direccion) {
		String nom = (nombre == null || nombre.trim().isEmpty()) ? "Cliente Mostrador" : nombre.trim();
		String tel = telefono == null ? "" : telefono.trim();
		String dir = direccion == null ? "" : direccion.trim();

		if (!tel.isEmpty()) {
			ArrayList<String[]> existentes = baseDatos.consultarSql(
					"SELECT TOP 1 id_cliente FROM clientes WHERE telefono = ? ORDER BY id_cliente DESC", tel);
			if (!existentes.isEmpty()) {
				int idExistente = parseInt(existentes.get(0)[0]);
				baseDatos.ejecutarActualizacion(
						"UPDATE clientes SET nombre = ?, direccion = ? WHERE id_cliente = ?", nom, dir, idExistente);
				return idExistente;
			}
		} else {
			ArrayList<String[]> mostrador = baseDatos.consultarSql(
					"SELECT TOP 1 id_cliente FROM clientes WHERE nombre = ? ORDER BY id_cliente", "Cliente Mostrador");
			if (!mostrador.isEmpty()) {
				return parseInt(mostrador.get(0)[0]);
			}
		}

		return baseDatos.insertarYObtenerId("clientes", "nombre, telefono, email, direccion, activo, fecha_registro",
				new Object[] { nom, tel, "", dir, true, Timestamp.valueOf(LocalDateTime.now()) });
	}

	public String generarSiguienteFolio() {
		ArrayList<String[]> filas = baseDatos.consultarSql("SELECT TOP 1 id_venta FROM ventas ORDER BY id_venta DESC");
		int siguiente = filas.isEmpty() ? 1 : parseInt(filas.get(0)[0]) + 1;
		return String.format("FP-%04d", siguiente);
	}

	public int registrarVenta(Venta venta, List<DetalleVenta> detalles, List<PagoVenta> pagos) {
		if (venta == null || detalles == null || detalles.isEmpty() || pagos == null || pagos.isEmpty()) {
			return -1;
		}
		int idUsuario = obtenerIdUsuarioPorDefecto();
		int idCliente = obtenerOCrearCliente(venta.getNombreClientePedido(), venta.getTelefonoCliente(),
				venta.getDireccionEntrega());
		if (idCliente <= 0) {
			return -1;
		}
		String folio = generarSiguienteFolio();
		Timestamp ahora = Timestamp.valueOf(LocalDateTime.now());
		Integer idRepartidor = venta.getIdRepartidor() > 0 ? venta.getIdRepartidor() : null;

		int idVenta = baseDatos.insertarYObtenerId("ventas",
				"folio, id_usuario, id_cliente, fecha_venta, subtotal, descuento, impuesto, total, metodo_pago, estado, id_turno, canal_venta, modalidad_local, nombre_cliente_pedido, telefono_cliente, direccion_entrega, id_repartidor, ticket_impreso",
				new Object[] { folio, idUsuario, idCliente, ahora, venta.getSubtotal(), venta.getDescuento(),
						venta.getImpuesto(), venta.getTotal(), venta.getMetodoPago(), "PAGADA", venta.getIdTurno(),
						venta.getCanalVenta(), venta.getModalidadLocal(), venta.getNombreClientePedido(),
						venta.getTelefonoCliente(), venta.getDireccionEntrega(), idRepartidor,
						venta.isTicketImpreso() });

		if (idVenta <= 0) {
			return -1;
		}
		venta.setId(idVenta);
		venta.setFolio(folio);
		venta.setIdUsuario(idUsuario);
		venta.setIdCliente(idCliente);
		venta.setFechaVenta(ahora.toString());
		venta.setEstado("PAGADA");

		Map<Integer, List<RecetaInsumo>> mapaRecetas = listarMapaRecetas();
		List<Insumo> todosInsumos = listarInsumos(false);
		boolean usoReceta = false;
		for (DetalleVenta d : detalles) {
			baseDatos.insertarYObtenerId("detalle_ventas",
					"id_venta, id_producto, cantidad, precio_unitario, descuento_linea, subtotal_linea, tamano, extras_descripcion, monto_extras, notas_cocina",
					new Object[] { idVenta, d.getIdProducto(), d.getCantidad(), d.getPrecioUnitario(),
							d.getDescuentoLinea(), d.getSubtotalLinea(), d.getTamano(), d.getExtrasDescripcion(),
							d.getMontoExtras(), d.getNotasCocina() });
			if (mapaRecetas.containsKey(d.getIdProducto())) {
				usoReceta = true;
				Map<Integer, Integer> consumo = calcularConsumoDetalle(d, mapaRecetas, todosInsumos);
				for (Map.Entry<Integer, Integer> entry : consumo.entrySet()) {
					if (entry.getValue() > 0) {
						registrarMovimientoInsumoInternal(entry.getKey(), "VENTA", entry.getValue(),
								"Venta " + folio + " (" + d.getNombreProducto() + ")", false);
					}
				}
			} else {
				registrarMovimientoInventario(d.getIdProducto(), "VENTA", d.getCantidad(), "Venta " + folio);
			}
		}
		if (usoReceta) {
			sincronizarDisponibilidadProductosConReceta();
		}

		for (PagoVenta p : pagos) {
			if (p.getMonto() > 0 || p.getMontoRecibido() > 0) {
				baseDatos.insertarYObtenerId("pagos_venta",
						"id_venta, metodo_pago, monto, monto_recibido, cambio, fecha_pago",
						new Object[] { idVenta, p.getMetodoPago(), p.getMonto(), p.getMontoRecibido(), p.getCambio(),
								ahora });
			}
		}

		return idVenta;
	}

	public List<Venta> listarVentas(LocalDate fecha, String textoBusqueda) {
		List<Venta> lista = new ArrayList<>();
		StringBuilder sql = new StringBuilder(
				"SELECT id_venta, folio, id_usuario, id_cliente, fecha_venta, subtotal, descuento, impuesto, total, metodo_pago, estado, id_turno, canal_venta, modalidad_local, nombre_cliente_pedido, telefono_cliente, direccion_entrega, id_repartidor, ticket_impreso "
						+ "FROM ventas WHERE 1 = 1");
		List<Object> params = new ArrayList<>();

		if (fecha != null) {
			Timestamp inicio = Timestamp.valueOf(fecha.atStartOfDay());
			Timestamp fin = Timestamp.valueOf(fecha.plusDays(1).atStartOfDay());
			sql.append(" AND fecha_venta >= ? AND fecha_venta < ?");
			params.add(inicio);
			params.add(fin);
		}
		if (textoBusqueda != null && !textoBusqueda.trim().isEmpty()) {
			String filtro = "%" + textoBusqueda.trim().toLowerCase() + "%";
			sql.append(" AND (LOWER(folio) LIKE ? OR LOWER(nombre_cliente_pedido) LIKE ? OR LOWER(telefono_cliente) LIKE ?)");
			params.add(filtro);
			params.add(filtro);
			params.add(filtro);
		}
		sql.append(" ORDER BY id_venta DESC");

		ArrayList<String[]> filas = baseDatos.consultarSql(sql.toString(), params.toArray());
		for (String[] f : filas) {
			lista.add(new Venta(parseInt(f[0]), f[1], parseInt(f[2]), parseInt(f[3]), f[4], parseDouble(f[5]),
					parseDouble(f[6]), parseDouble(f[7]), parseDouble(f[8]), f[9], f[10], parseInt(f[11]), f[12],
					f[13], f[14], f[15], f[16], parseInt(f[17]), parseBoolean(f[18])));
		}
		return lista;
	}

	public List<DetalleVenta> listarDetallesVenta(int idVenta) {
		List<DetalleVenta> lista = new ArrayList<>();
		ArrayList<String[]> filas = baseDatos.consultarSql(
				"SELECT d.id_detalle, d.id_venta, d.id_producto, p.nombre, d.cantidad, d.precio_unitario, d.descuento_linea, d.subtotal_linea, d.tamano, d.extras_descripcion, d.monto_extras, d.notas_cocina "
						+ "FROM detalle_ventas d INNER JOIN productos p ON d.id_producto = p.id_producto WHERE d.id_venta = ? ORDER BY d.id_detalle",
				idVenta);
		for (String[] f : filas) {
			lista.add(new DetalleVenta(parseInt(f[0]), parseInt(f[1]), parseInt(f[2]), f[3], parseInt(f[4]),
					parseDouble(f[5]), parseDouble(f[6]), parseDouble(f[7]), f[8], f[9], parseDouble(f[10]), f[11]));
		}
		return lista;
	}

	public List<PagoVenta> listarPagosVenta(int idVenta) {
		List<PagoVenta> lista = new ArrayList<>();
		ArrayList<String[]> filas = baseDatos.consultarSql(
				"SELECT id_pago, id_venta, metodo_pago, monto, monto_recibido, cambio, fecha_pago FROM pagos_venta WHERE id_venta = ? ORDER BY id_pago",
				idVenta);
		for (String[] f : filas) {
			lista.add(new PagoVenta(parseInt(f[0]), parseInt(f[1]), f[2], parseDouble(f[3]), parseDouble(f[4]),
					parseDouble(f[5]), f[6]));
		}
		return lista;
	}

	public boolean marcarTicketImpreso(int idVenta, boolean impreso) {
		return baseDatos.ejecutarActualizacion("UPDATE ventas SET ticket_impreso = ? WHERE id_venta = ?", impreso,
				idVenta);
	}

	public boolean cancelarVenta(int idVenta, String motivo) {
		if (idVenta <= 0) {
			return false;
		}
		ArrayList<String[]> filas = baseDatos.consultarSql("SELECT folio, estado FROM ventas WHERE id_venta = ?",
				idVenta);
		if (filas.isEmpty() || "CANCELADA".equalsIgnoreCase(filas.get(0)[1])) {
			return false;
		}
		String folio = filas.get(0)[0];
		boolean ok = baseDatos.ejecutarActualizacion("UPDATE ventas SET estado = ? WHERE id_venta = ?", "CANCELADA",
				idVenta);
		if (ok) {
			List<DetalleVenta> detalles = listarDetallesVenta(idVenta);
			Map<Integer, List<RecetaInsumo>> mapaRecetas = listarMapaRecetas();
			List<Insumo> todosInsumos = listarInsumos(false);
			boolean usoReceta = false;
			String razon = (motivo == null || motivo.trim().isEmpty()) ? "Cancelación" : motivo.trim();
			for (DetalleVenta d : detalles) {
				if (mapaRecetas.containsKey(d.getIdProducto())) {
					usoReceta = true;
					Map<Integer, Integer> consumo = calcularConsumoDetalle(d, mapaRecetas, todosInsumos);
					for (Map.Entry<Integer, Integer> entry : consumo.entrySet()) {
						if (entry.getValue() > 0) {
							registrarMovimientoInsumoInternal(entry.getKey(), "DEVOLUCION", entry.getValue(),
									"Cancelación " + folio + ": " + razon, false);
						}
					}
				} else {
					registrarMovimientoInventario(d.getIdProducto(), "DEVOLUCION", d.getCantidad(),
							"Cancelación " + folio + ": " + razon);
				}
			}
			if (usoReceta) {
				sincronizarDisponibilidadProductosConReceta();
			}
		}
		return ok;
	}

	// ==================== DEVOLUCIONES Y ANALITICA IA ====================

	public List<Venta> listarVentasElegiblesDevolucion(LocalDate fecha, String textoBusqueda) {
		List<Venta> todas = listarVentas(fecha, textoBusqueda);
		List<Venta> filtradas = new ArrayList<>();
		for (Venta v : todas) {
			if (!"CANCELADA".equalsIgnoreCase(v.getEstado())) {
				filtradas.add(v);
			}
		}
		return filtradas;
	}

	public List<DetalleDevolucion> listarLineasParaDevolucion(Venta venta) {
		List<DetalleDevolucion> lineas = new ArrayList<>();
		if (venta == null) {
			return lineas;
		}
		List<DetalleVenta> detalles = listarDetallesVenta(venta.getId());
		double factorNeto = 1.0;
		if (venta.getSubtotal() > 0.0) {
			factorNeto = venta.getTotal() / venta.getSubtotal();
		}
		for (DetalleVenta d : detalles) {
			int yaDevuelta = obtenerCantidadYaDevuelta(venta.getId(), d.getIdProducto());
			int cant = Math.max(1, d.getCantidad());
			double unitarioEfectivo = (d.getSubtotalLinea() * factorNeto) / cant;
			int disponible = Math.max(0, d.getCantidad() - yaDevuelta);
			lineas.add(new DetalleDevolucion(0, 0, d.getIdProducto(), d.getNombreProducto(), d.getCantidad(),
					yaDevuelta, disponible, unitarioEfectivo, disponible * unitarioEfectivo));
		}
		return lineas;
	}

	private int obtenerCantidadYaDevuelta(int idVenta, int idProducto) {
		ArrayList<String[]> filas = baseDatos.consultarSql(
				"SELECT COALESCE(SUM(dd.cantidad_devuelta), 0) "
						+ "FROM detalle_devoluciones dd INNER JOIN devoluciones d ON dd.id_devolucion = d.id_devolucion "
						+ "WHERE d.id_venta = ? AND dd.id_producto = ?",
				idVenta, idProducto);
		if (filas.isEmpty()) {
			return 0;
		}
		return parseInt(filas.get(0)[0]);
	}

	public String generarFolioDevolucion() {
		ArrayList<String[]> filas = baseDatos.consultarSql(
				"SELECT TOP 1 id_devolucion FROM devoluciones ORDER BY id_devolucion DESC");
		int siguiente = filas.isEmpty() ? 1 : parseInt(filas.get(0)[0]) + 1;
		return String.format("DEV-%04d", siguiente);
	}

	public Devolucion registrarDevolucion(Venta venta, String tipoDevolucion, String motivo,
			List<DetalleDevolucion> lineas) {
		if (venta == null || lineas == null || lineas.isEmpty()) {
			return null;
		}
		double totalDevuelto = 0.0;
		int unidadesADevolver = 0;
		for (DetalleDevolucion l : lineas) {
			if (l.getCantidadADevolver() > 0) {
				unidadesADevolver += l.getCantidadADevolver();
				totalDevuelto += l.getMontoDevuelto();
			}
		}
		if (unidadesADevolver <= 0) {
			return null;
		}

		String folioDev = generarFolioDevolucion();
		int idUsuario = obtenerIdUsuarioPorDefecto();
		Timestamp ahora = Timestamp.valueOf(LocalDateTime.now());
		String motivoFinal = (motivo == null || motivo.trim().isEmpty()) ? "Devolución en mostrador" : motivo.trim();
		String tipoFinal = (tipoDevolucion == null || tipoDevolucion.trim().isEmpty()) ? "PARCIAL"
				: tipoDevolucion.trim().toUpperCase();

		int idDev = baseDatos.insertarYObtenerId("devoluciones",
				"folio_devolucion, id_venta, id_usuario, fecha_devolucion, tipo_devolucion, motivo, total_devuelto",
				new Object[] { folioDev, venta.getId(), idUsuario, ahora, tipoFinal, motivoFinal, totalDevuelto });
		if (idDev <= 0) {
			return null;
		}

		List<DetalleVenta> detallesVenta = listarDetallesVenta(venta.getId());
		Map<Integer, List<RecetaInsumo>> mapaRecetas = listarMapaRecetas();
		List<Insumo> todosInsumos = listarInsumos(false);
		boolean usoReceta = false;
		for (DetalleDevolucion l : lineas) {
			if (l.getCantidadADevolver() > 0) {
				baseDatos.insertarYObtenerId("detalle_devoluciones",
						"id_devolucion, id_producto, cantidad_devuelta, monto_devuelto",
						new Object[] { idDev, l.getIdProducto(), l.getCantidadADevolver(), l.getMontoDevuelto() });
				if (mapaRecetas.containsKey(l.getIdProducto())) {
					usoReceta = true;
					DetalleVenta base = buscarDetalleVentaPorProducto(detallesVenta, l.getIdProducto());
					DetalleVenta devDet = base != null
							? new DetalleVenta(0, venta.getId(), l.getIdProducto(), l.getNombreProducto(),
									l.getCantidadADevolver(), base.getPrecioUnitario(), 0.0, 0.0, base.getTamano(),
									base.getExtrasDescripcion(), base.getMontoExtras(), base.getNotasCocina())
							: new DetalleVenta(0, venta.getId(), l.getIdProducto(), l.getNombreProducto(),
									l.getCantidadADevolver(), 0.0, 0.0, 0.0, "Grande", "", 0.0, "");
					Map<Integer, Integer> reponer = calcularConsumoDetalle(devDet, mapaRecetas, todosInsumos);
					for (Map.Entry<Integer, Integer> entry : reponer.entrySet()) {
						if (entry.getValue() > 0) {
							registrarMovimientoInsumoInternal(entry.getKey(), "DEVOLUCION", entry.getValue(),
									"Devolución " + folioDev + " (" + venta.getFolio() + "): " + motivoFinal, false);
						}
					}
				} else {
					registrarMovimientoInventario(l.getIdProducto(), "DEVOLUCION", l.getCantidadADevolver(),
							"Devolución " + folioDev + " (" + venta.getFolio() + "): " + motivoFinal);
				}
			}
		}
		if (usoReceta) {
			sincronizarDisponibilidadProductosConReceta();
		}

		boolean quedaPendiente = false;
		for (DetalleDevolucion l : lineas) {
			if (l.getDisponibleParaDevolver() - l.getCantidadADevolver() > 0) {
				quedaPendiente = true;
				break;
			}
		}
		String nuevoEstado = quedaPendiente ? "DEVUELTA_PARCIAL" : "DEVUELTA_TOTAL";
		baseDatos.ejecutarActualizacion("UPDATE ventas SET estado = ? WHERE id_venta = ?", nuevoEstado, venta.getId());
		venta.setEstado(nuevoEstado);

		return new Devolucion(idDev, folioDev, venta.getId(), venta.getFolio(), venta.getNombreClientePedido(),
				idUsuario, ahora.toString(), tipoFinal, motivoFinal, totalDevuelto);
	}

	public List<Devolucion> listarDevoluciones(LocalDate fecha, String textoBusqueda) {
		List<Devolucion> lista = new ArrayList<>();
		StringBuilder sql = new StringBuilder(
				"SELECT d.id_devolucion, d.folio_devolucion, d.id_venta, v.folio, v.nombre_cliente_pedido, d.id_usuario, d.fecha_devolucion, d.tipo_devolucion, d.motivo, d.total_devuelto "
						+ "FROM devoluciones d INNER JOIN ventas v ON d.id_venta = v.id_venta WHERE 1 = 1");
		List<Object> params = new ArrayList<>();

		if (fecha != null) {
			Timestamp inicio = Timestamp.valueOf(fecha.atStartOfDay());
			Timestamp fin = Timestamp.valueOf(fecha.plusDays(1).atStartOfDay());
			sql.append(" AND d.fecha_devolucion >= ? AND d.fecha_devolucion < ?");
			params.add(inicio);
			params.add(fin);
		}
		if (textoBusqueda != null && !textoBusqueda.trim().isEmpty()) {
			String filtro = "%" + textoBusqueda.trim().toLowerCase() + "%";
			sql.append(" AND (LOWER(d.folio_devolucion) LIKE ? OR LOWER(v.folio) LIKE ? OR LOWER(d.motivo) LIKE ?)");
			params.add(filtro);
			params.add(filtro);
			params.add(filtro);
		}
		sql.append(" ORDER BY d.id_devolucion DESC");

		ArrayList<String[]> filas = baseDatos.consultarSql(sql.toString(), params.toArray());
		for (String[] f : filas) {
			lista.add(new Devolucion(parseInt(f[0]), f[1], parseInt(f[2]), f[3], f[4], parseInt(f[5]), f[6], f[7],
					f[8], parseDouble(f[9])));
		}
		return lista;
	}

	public List<DetalleDevolucion> listarDetallesDeDevolucion(int idDevolucion) {
		List<DetalleDevolucion> lista = new ArrayList<>();
		ArrayList<String[]> filas = baseDatos.consultarSql(
				"SELECT dd.id_detalle_devolucion, dd.id_devolucion, dd.id_producto, p.nombre, dd.cantidad_devuelta, dd.monto_devuelto "
						+ "FROM detalle_devoluciones dd INNER JOIN productos p ON dd.id_producto = p.id_producto "
						+ "WHERE dd.id_devolucion = ? ORDER BY dd.id_detalle_devolucion",
				idDevolucion);
		for (String[] f : filas) {
			int cant = parseInt(f[4]);
			double monto = parseDouble(f[5]);
			double unit = cant > 0 ? monto / cant : 0.0;
			lista.add(new DetalleDevolucion(parseInt(f[0]), parseInt(f[1]), parseInt(f[2]), f[3], cant, 0, cant, unit,
					monto));
		}
		return lista;
	}

	public List<String[]> obtenerTopProductosVendidos(int limite) {
		List<String[]> lista = baseDatos.consultarSql(
				"SELECT TOP " + Math.max(1, limite)
						+ " p.nombre, SUM(dv.cantidad) AS unidades, SUM(dv.subtotal_linea) AS monto "
						+ "FROM (detalle_ventas dv INNER JOIN ventas v ON dv.id_venta = v.id_venta) "
						+ "INNER JOIN productos p ON dv.id_producto = p.id_producto "
						+ "WHERE v.estado <> ? GROUP BY p.nombre ORDER BY SUM(dv.cantidad) DESC",
				"CANCELADA");
		return lista;
	}

	// ==================== INSUMOS Y RECETAS (PIZZAS / BONELESS) ====================

	public List<Insumo> listarInsumos(boolean soloActivos) {
		List<Insumo> lista = new ArrayList<>();
		String cond = soloActivos ? "activo = true ORDER BY categoria_insumo, nombre"
				: "1 = 1 ORDER BY activo DESC, categoria_insumo, nombre";
		ArrayList<String[]> filas = baseDatos.consultar("insumos",
				"id_insumo, sku, nombre, categoria_insumo, unidad_base, unidad_presentacion, factor_conversion, stock_actual, stock_minimo, activo",
				cond);
		for (String[] f : filas) {
			lista.add(mapearInsumo(f));
		}
		return lista;
	}

	public List<Insumo> listarInsumosStockBajo() {
		List<Insumo> lista = new ArrayList<>();
		ArrayList<String[]> filas = baseDatos.consultar("insumos",
				"id_insumo, sku, nombre, categoria_insumo, unidad_base, unidad_presentacion, factor_conversion, stock_actual, stock_minimo, activo",
				"activo = true AND stock_actual <= stock_minimo ORDER BY stock_actual ASC, nombre");
		for (String[] f : filas) {
			lista.add(mapearInsumo(f));
		}
		return lista;
	}

	public Insumo buscarInsumoPorId(int idInsumo) {
		ArrayList<String[]> filas = baseDatos.consultar("insumos",
				"id_insumo, sku, nombre, categoria_insumo, unidad_base, unidad_presentacion, factor_conversion, stock_actual, stock_minimo, activo",
				"id_insumo = " + idInsumo);
		return filas.isEmpty() ? null : mapearInsumo(filas.get(0));
	}

	public boolean registrarMovimientoInsumo(int idInsumo, String tipoMovimiento, int cantidadBase, String motivo) {
		return registrarMovimientoInsumoInternal(idInsumo, tipoMovimiento, cantidadBase, motivo, true);
	}

	private boolean registrarMovimientoInsumoInternal(int idInsumo, String tipoMovimiento, int cantidadBase,
			String motivo, boolean sincronizar) {
		Insumo insumo = buscarInsumoPorId(idInsumo);
		if (insumo == null || tipoMovimiento == null) {
			return false;
		}
		String tipo = tipoMovimiento.trim().toUpperCase();
		int stockAnterior = insumo.getStockActual();
		int stockNuevo;
		int cantidadMovimiento;

		if ("ENTRADA".equals(tipo) || "DEVOLUCION".equals(tipo)) {
			if (cantidadBase <= 0) {
				return false;
			}
			stockNuevo = stockAnterior + cantidadBase;
			cantidadMovimiento = cantidadBase;
		} else if ("SALIDA".equals(tipo) || "VENTA".equals(tipo)) {
			if (cantidadBase <= 0 || cantidadBase > stockAnterior) {
				return false;
			}
			stockNuevo = stockAnterior - cantidadBase;
			cantidadMovimiento = cantidadBase;
		} else if ("AJUSTE".equals(tipo)) {
			if (cantidadBase < 0) {
				return false;
			}
			stockNuevo = cantidadBase;
			cantidadMovimiento = Math.abs(stockNuevo - stockAnterior);
		} else {
			return false;
		}

		boolean actualizado = baseDatos.ejecutarActualizacion(
				"UPDATE insumos SET stock_actual = ? WHERE id_insumo = ?", stockNuevo, idInsumo);
		if (!actualizado) {
			return false;
		}

		String motivoFinal = (motivo == null || motivo.trim().isEmpty()) ? tipo : motivo.trim();
		int idUsuario = obtenerIdUsuarioPorDefecto();
		Timestamp ahora = Timestamp.valueOf(LocalDateTime.now());
		int idMov = baseDatos.insertarYObtenerId("movimientos_insumos",
				"id_insumo, id_usuario, tipo_movimiento, cantidad, stock_anterior, stock_nuevo, motivo, fecha_movimiento",
				new Object[] { idInsumo, idUsuario, tipo, cantidadMovimiento, stockAnterior, stockNuevo, motivoFinal,
						ahora });
		if (sincronizar && idMov > 0) {
			sincronizarDisponibilidadProductosConReceta();
		}
		return idMov > 0;
	}

	public boolean actualizarStockMinimoInsumo(int idInsumo, int stockMinimoBase) {
		if (idInsumo <= 0 || stockMinimoBase < 0) {
			return false;
		}
		return baseDatos.ejecutarActualizacion("UPDATE insumos SET stock_minimo = ? WHERE id_insumo = ?",
				stockMinimoBase, idInsumo);
	}

	public List<MovimientoInsumo> listarMovimientosInsumos(LocalDate fecha, String tipoFiltro, String textoInsumo) {
		List<MovimientoInsumo> lista = new ArrayList<>();
		StringBuilder sql = new StringBuilder(
				"SELECT m.id_movimiento, m.id_insumo, i.nombre, i.unidad_base, m.id_usuario, m.tipo_movimiento, m.cantidad, m.stock_anterior, m.stock_nuevo, m.motivo, m.fecha_movimiento "
						+ "FROM movimientos_insumos m INNER JOIN insumos i ON m.id_insumo = i.id_insumo WHERE 1 = 1");
		List<Object> params = new ArrayList<>();

		if (fecha != null) {
			Timestamp inicio = Timestamp.valueOf(fecha.atStartOfDay());
			Timestamp fin = Timestamp.valueOf(fecha.plusDays(1).atStartOfDay());
			sql.append(" AND m.fecha_movimiento >= ? AND m.fecha_movimiento < ?");
			params.add(inicio);
			params.add(fin);
		}
		if (tipoFiltro != null && !tipoFiltro.trim().isEmpty() && !"Todos".equalsIgnoreCase(tipoFiltro.trim())) {
			sql.append(" AND m.tipo_movimiento = ?");
			params.add(tipoFiltro.trim().toUpperCase());
		}
		if (textoInsumo != null && !textoInsumo.trim().isEmpty()) {
			String filtro = "%" + textoInsumo.trim().toLowerCase() + "%";
			sql.append(" AND (LOWER(i.nombre) LIKE ? OR LOWER(i.sku) LIKE ?)");
			params.add(filtro);
			params.add(filtro);
		}
		sql.append(" ORDER BY m.id_movimiento DESC");

		ArrayList<String[]> filas = baseDatos.consultarSql(sql.toString(), params.toArray());
		for (String[] f : filas) {
			lista.add(new MovimientoInsumo(parseInt(f[0]), parseInt(f[1]), f[2], f[3], parseInt(f[4]), f[5],
					parseInt(f[6]), parseInt(f[7]), parseInt(f[8]), f[9], f[10]));
		}
		return lista;
	}

	public List<Producto> listarProductosDirectosActivos() {
		Set<Integer> idsConReceta = listarIdsProductosConReceta();
		List<Producto> resultado = new ArrayList<>();
		for (Producto p : listarProductosActivos()) {
			if (!idsConReceta.contains(p.getId())) {
				resultado.add(p);
			}
		}
		return resultado;
	}

	public Set<Integer> listarIdsProductosConReceta() {
		Set<Integer> ids = new HashSet<>();
		ArrayList<String[]> filas = baseDatos.consultarSql("SELECT DISTINCT id_producto FROM receta_insumos");
		for (String[] f : filas) {
			ids.add(parseInt(f[0]));
		}
		return ids;
	}

	public List<Producto> listarProductosConReceta() {
		Set<Integer> ids = listarIdsProductosConReceta();
		List<Producto> lista = new ArrayList<>();
		for (Producto p : listarProductosActivos()) {
			if (ids.contains(p.getId())) {
				lista.add(p);
			}
		}
		lista.sort((a, b) -> Integer.compare(a.getId(), b.getId()));
		return lista;
	}

	public List<RecetaInsumo> listarRecetasPorProducto(int idProducto) {
		List<RecetaInsumo> lista = new ArrayList<>();
		ArrayList<String[]> filas = baseDatos.consultarSql(
				"SELECT r.id_receta, r.id_producto, r.id_insumo, i.nombre, i.unidad_base, r.cantidad_grande, r.cantidad_familiar, r.cantidad_jumbo, r.cantidad_unica, r.es_opcional, r.palabras_exclusion, r.tipo_rol "
						+ "FROM receta_insumos r INNER JOIN insumos i ON r.id_insumo = i.id_insumo WHERE r.id_producto = ? ORDER BY r.id_receta",
				idProducto);
		for (String[] f : filas) {
			lista.add(new RecetaInsumo(parseInt(f[0]), parseInt(f[1]), parseInt(f[2]), f[3], f[4],
					parseInt(f[5]), parseInt(f[6]), parseInt(f[7]), parseInt(f[8]), parseBoolean(f[9]), f[10], f[11]));
		}
		return lista;
	}

	public boolean actualizarCantidadesReceta(int idReceta, int grande, int familiar, int jumbo, int unica) {
		if (idReceta <= 0 || grande < 0 || familiar < 0 || jumbo < 0 || unica < 0) {
			return false;
		}
		boolean ok = baseDatos.ejecutarActualizacion(
				"UPDATE receta_insumos SET cantidad_grande = ?, cantidad_familiar = ?, cantidad_jumbo = ?, cantidad_unica = ? WHERE id_receta = ?",
				grande, familiar, jumbo, unica, idReceta);
		if (ok) {
			sincronizarDisponibilidadProductosConReceta();
		}
		return ok;
	}

	public Map<Integer, List<RecetaInsumo>> listarMapaRecetas() {
		Map<Integer, List<RecetaInsumo>> mapa = new HashMap<>();
		ArrayList<String[]> filas = baseDatos.consultarSql(
				"SELECT r.id_receta, r.id_producto, r.id_insumo, i.nombre, i.unidad_base, r.cantidad_grande, r.cantidad_familiar, r.cantidad_jumbo, r.cantidad_unica, r.es_opcional, r.palabras_exclusion, r.tipo_rol "
						+ "FROM receta_insumos r INNER JOIN insumos i ON r.id_insumo = i.id_insumo ORDER BY r.id_producto, r.id_receta");
		for (String[] f : filas) {
			RecetaInsumo rec = new RecetaInsumo(parseInt(f[0]), parseInt(f[1]), parseInt(f[2]), f[3], f[4],
					parseInt(f[5]), parseInt(f[6]), parseInt(f[7]), parseInt(f[8]), parseBoolean(f[9]), f[10], f[11]);
			mapa.computeIfAbsent(rec.getIdProducto(), k -> new ArrayList<>()).add(rec);
		}
		return mapa;
	}

	public Map<Integer, Integer> calcularConsumoDetalle(DetalleVenta detalle,
			Map<Integer, List<RecetaInsumo>> mapaRecetas, List<Insumo> todosInsumos) {
		Map<Integer, Integer> consumo = new LinkedHashMap<>();
		if (detalle == null || detalle.getCantidad() <= 0) {
			return consumo;
		}
		List<RecetaInsumo> receta = mapaRecetas.get(detalle.getIdProducto());
		if (receta == null || receta.isEmpty()) {
			return consumo;
		}

		String notas = normalizarTexto(detalle.getNotasCocina());
		String extras = normalizarTexto(detalle.getExtrasDescripcion());
		String tamano = detalle.getTamano();

		for (RecetaInsumo r : receta) {
			int base = r.getCantidadPorTamano(tamano);
			if (base <= 0) {
				continue;
			}

			int unitario = base;
			if (r.isOpcional() && contieneAlgunaExclusion(notas, r.getPalabrasExclusion())) {
				unitario = 0;
			}

			String rol = r.getTipoRol() == null ? "" : r.getTipoRol().trim().toUpperCase();
			if (unitario > 0 && "SALSA_PIZZA".equals(rol)) {
				if (notas.contains("menos salsa") || notas.contains("poca salsa")) {
					unitario = Math.max(1, (int) Math.round(unitario * 0.5));
				} else if (notas.contains("extra salsa") || notas.contains("salsa extra")) {
					unitario = (int) Math.round(unitario * 1.5);
				}
			} else if (unitario > 0 && "SALSA_BONELESS".equals(rol)) {
				if (notas.contains("sin salsa")) {
					unitario = 0;
				} else if (notas.contains("poca salsa") || notas.contains("menos salsa")) {
					unitario = 50;
				} else if (notas.contains("salsa extra") || notas.contains("extra salsa")) {
					unitario = 140;
				}
			}

			if ("QUESO".equals(rol) && !notas.contains("sin queso")) {
				if (extras.contains("extra queso")) {
					unitario += cantidadExtraPorTamano(tamano, 80, 110, 140);
				}
				if (extras.contains("orilla rellena") && detalle.getIdProducto() != 412) {
					unitario += cantidadExtraPorTamano(tamano, 120, 150, 180);
				}
			}

			if (unitario > 0) {
				consumo.merge(r.getIdInsumo(), unitario * detalle.getCantidad(), Integer::sum);
			}
		}

		if (extras.contains("ingrediente extra (")) {
			int ini = extras.indexOf("ingrediente extra (") + "ingrediente extra (".length();
			int fin = extras.indexOf(')', ini);
			String nombreExtra = fin > ini ? extras.substring(ini, fin).trim() : "";
			if (!nombreExtra.isEmpty()) {
				for (Insumo ins : todosInsumos) {
					String nomIns = normalizarTexto(ins.getNombre());
					if (ins.isActivo() && (nomIns.contains(nombreExtra) || nombreExtra.contains(nomIns))) {
						int extraQty = cantidadExtraPorTamano(tamano, 60, 80, 100) * detalle.getCantidad();
						consumo.merge(ins.getId(), extraQty, Integer::sum);
						break;
					}
				}
			}
		}

		return consumo;
	}

	public Map<Integer, Integer> calcularConsumoLista(List<DetalleVenta> detalles,
			Map<Integer, List<RecetaInsumo>> mapaRecetas, List<Insumo> todosInsumos) {
		Map<Integer, Integer> total = new LinkedHashMap<>();
		if (detalles == null) {
			return total;
		}
		for (DetalleVenta d : detalles) {
			Map<Integer, Integer> linea = calcularConsumoDetalle(d, mapaRecetas, todosInsumos);
			for (Map.Entry<Integer, Integer> e : linea.entrySet()) {
				total.merge(e.getKey(), e.getValue(), Integer::sum);
			}
		}
		return total;
	}

	public String verificarDisponibilidadParaCarrito(List<DetalleVenta> detalles) {
		if (detalles == null || detalles.isEmpty()) {
			return null;
		}
		Map<Integer, List<RecetaInsumo>> mapaRecetas = listarMapaRecetas();
		List<Insumo> todosInsumos = listarInsumos(false);
		Map<Integer, Insumo> mapaInsumos = new HashMap<>();
		for (Insumo ins : todosInsumos) {
			mapaInsumos.put(ins.getId(), ins);
		}

		Map<Integer, Integer> insumosReq = calcularConsumoLista(detalles, mapaRecetas, todosInsumos);
		for (Map.Entry<Integer, Integer> e : insumosReq.entrySet()) {
			Insumo ins = mapaInsumos.get(e.getKey());
			if (ins == null || !ins.isActivo() || ins.getStockActual() < e.getValue()) {
				String nom = ins != null ? ins.getNombre() : "Insumo #" + e.getKey();
				String disp = ins != null ? ins.formatearStockPresentacion() : "0";
				String req = ins != null ? ins.formatearCantidad(e.getValue()) : String.valueOf(e.getValue());
				return "Ingrediente insuficiente: " + nom + " (disponible " + disp + ", requerido " + req + ").";
			}
		}

		Map<Integer, Integer> directosReq = new HashMap<>();
		for (DetalleVenta d : detalles) {
			if (!mapaRecetas.containsKey(d.getIdProducto())) {
				directosReq.merge(d.getIdProducto(), d.getCantidad(), Integer::sum);
			}
		}
		for (Map.Entry<Integer, Integer> e : directosReq.entrySet()) {
			Producto prod = buscarPorId(e.getKey());
			if (prod == null || !prod.isActivo() || prod.getStockActual() < e.getValue()) {
				String nom = prod != null ? prod.getNombre() : "Producto #" + e.getKey();
				return "Stock insuficiente para " + nom + ".";
			}
		}
		return null;
	}

	public int calcularDisponibilidadProducto(int idProducto, String tamano, Map<Integer, Integer> insumosReservados,
			Map<Integer, Insumo> mapaInsumos, Map<Integer, List<RecetaInsumo>> mapaRecetas) {
		List<RecetaInsumo> receta = mapaRecetas.get(idProducto);
		if (receta == null || receta.isEmpty()) {
			Producto prod = buscarPorId(idProducto);
			return prod != null ? Math.max(0, prod.getStockActual()) : 0;
		}
		int minUnidades = Integer.MAX_VALUE;
		for (RecetaInsumo r : receta) {
			int req = r.getCantidadPorTamano(tamano);
			if (req <= 0) {
				continue;
			}
			Insumo ins = mapaInsumos.get(r.getIdInsumo());
			if (ins == null || !ins.isActivo()) {
				return 0;
			}
			int reservado = insumosReservados != null ? insumosReservados.getOrDefault(ins.getId(), 0) : 0;
			int disponible = Math.max(0, ins.getStockActual() - reservado);
			minUnidades = Math.min(minUnidades, disponible / req);
		}
		return minUnidades == Integer.MAX_VALUE ? 0 : minUnidades;
	}

	public void sincronizarDisponibilidadProductosConReceta() {
		Map<Integer, List<RecetaInsumo>> mapaRecetas = listarMapaRecetas();
		if (mapaRecetas.isEmpty()) {
			return;
		}
		Map<Integer, Insumo> mapaInsumos = new HashMap<>();
		for (Insumo ins : listarInsumos(false)) {
			mapaInsumos.put(ins.getId(), ins);
		}
		for (Integer idProd : mapaRecetas.keySet()) {
			int disp = calcularDisponibilidadProducto(idProd, "Grande", Map.of(), mapaInsumos, mapaRecetas);
			baseDatos.ejecutarActualizacion("UPDATE productos SET stock_actual = ? WHERE id_producto = ?", disp, idProd);
		}
	}

	// ==================== UTILIDADES PRIVADAS ====================

	private Producto mapearProducto(String[] f) {
		return new Producto(parseInt(f[0]), f[1], f[2], f[3], parseInt(f[4]), parseDouble(f[5]), parseDouble(f[6]),
				parseInt(f[7]), parseInt(f[8]), f[9], f[10], parseBoolean(f[11]));
	}

	private Insumo mapearInsumo(String[] f) {
		return new Insumo(parseInt(f[0]), f[1], f[2], f[3], f[4], f[5], parseInt(f[6]), parseInt(f[7]),
				parseInt(f[8]), parseBoolean(f[9]));
	}

	private DetalleVenta buscarDetalleVentaPorProducto(List<DetalleVenta> detalles, int idProducto) {
		for (DetalleVenta d : detalles) {
			if (d.getIdProducto() == idProducto) {
				return d;
			}
		}
		return null;
	}

	private int cantidadExtraPorTamano(String tamano, int grande, int familiar, int jumbo) {
		if (tamano != null) {
			String t = tamano.trim().toLowerCase();
			if (t.contains("familiar")) {
				return familiar;
			}
			if (t.contains("jumbo")) {
				return jumbo;
			}
		}
		return grande;
	}

	private boolean contieneAlgunaExclusion(String notasNormalizadas, String palabrasExclusion) {
		if (notasNormalizadas == null || notasNormalizadas.isEmpty() || palabrasExclusion == null
				|| palabrasExclusion.trim().isEmpty()) {
			return false;
		}
		for (String token : palabrasExclusion.split(",")) {
			String limpio = normalizarTexto(token);
			if (!limpio.isEmpty() && notasNormalizadas.contains(limpio)) {
				return true;
			}
		}
		return false;
	}

	private String normalizarTexto(String texto) {
		if (texto == null) {
			return "";
		}
		String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return sinAcentos.trim().toLowerCase();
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
