package application.Controlador;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import application.Modelo.Categoria;
import application.Modelo.ExtraCatalogo;
import application.Modelo.MDatos;
import application.Modelo.MovimientoInventario;
import application.Modelo.PagoCotejo;
import application.Modelo.Producto;
import application.Modelo.ProductoTamano;
import application.Modelo.Repartidor;
import application.Modelo.Subcategoria;
import application.Modelo.TurnoCorte;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableRow;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;

public class CPrincipal {
	private final CVista vista;
	private final MDatos datos;
	private Button[] botonesNav;
	private VBox[] paneles;

	private final ObservableList<Categoria> listaCategorias = FXCollections.observableArrayList();
	private final ObservableList<Subcategoria> listaSubcategorias = FXCollections.observableArrayList();
	private final ObservableList<Producto> listaProductos = FXCollections.observableArrayList();
	private final ObservableList<ProductoTamano> listaTamanos = FXCollections.observableArrayList();
	private final ObservableList<ExtraCatalogo> listaExtras = FXCollections.observableArrayList();
	private final ObservableList<Repartidor> listaRepartidores = FXCollections.observableArrayList();

	private final Map<Integer, Categoria> mapaCategorias = new HashMap<>();
	private final Map<Integer, Subcategoria> mapaSubcategorias = new HashMap<>();

	private Producto productoSeleccionado;
	private ProductoTamano tamanoSeleccionado;
	private Categoria categoriaSeleccionada;
	private Subcategoria subcategoriaSeleccionada;
	private ExtraCatalogo extraSeleccionado;
	private Repartidor repartidorSeleccionado;

	private final ObservableList<TurnoCorte> listaCortes = FXCollections.observableArrayList();
	private final ObservableList<PagoCotejo> listaPagosTarjeta = FXCollections.observableArrayList();
	private final ObservableList<PagoCotejo> listaPagosTransfer = FXCollections.observableArrayList();
	private TurnoCorte turnoAbierto;
	private TurnoCorte corteSeleccionado;

	private final ObservableList<Producto> listaInventarioExistencias = FXCollections.observableArrayList();
	private final ObservableList<MovimientoInventario> listaMovimientosInventario = FXCollections.observableArrayList();
	private Producto productoInventarioSeleccionado;

	public CPrincipal(CVista vista, MDatos datos) {
		this.vista = vista;
		this.datos = datos;
		inicializarNavegacion();
		actualizarEstadoInicial();
		inicializarModuloProductos();
		inicializarModuloInventario();
		inicializarModuloTurnosYCortes();
		inicializarModuloCotejo();
		sincronizarEstadoTurno();
	}

	private void inicializarNavegacion() {
		botonesNav = new Button[] {
				vista.getBtnNavInicio(), vista.getBtnNavDomicilio(), vista.getBtnNavLocal(),
				vista.getBtnNavCotejo(), vista.getBtnNavDevoluciones(), vista.getBtnNavProductos(),
				vista.getBtnNavInventario(), vista.getBtnNavCortes(), vista.getBtnNavReportes(),
				vista.getBtnNavIA()
		};
		paneles = new VBox[] {
				vista.getPaneInicio(), vista.getPaneDomicilio(), vista.getPaneLocal(),
				vista.getPaneCotejo(), vista.getPaneDevoluciones(), vista.getPaneProductos(),
				vista.getPaneInventario(), vista.getPaneCortes(), vista.getPaneReportes(),
				vista.getPaneIA()
		};

		for (int i = 0; i < botonesNav.length; i++) {
			final int indice = i;
			botonesNav[i].setOnAction(e -> mostrarPanel(indice));
		}
		mostrarPanel(0);
	}

	private void mostrarPanel(int indiceActivo) {
		if ((indiceActivo == 1 || indiceActivo == 2) && turnoAbierto == null) {
			mostrarAlerta(Alert.AlertType.WARNING, "Turno cerrado",
					"Debes abrir un turno con el fondo inicial antes de tomar pedidos a Domicilio o en Local.");
			return;
		}
		for (int i = 0; i < paneles.length; i++) {
			boolean activo = (i == indiceActivo);
			paneles[i].setVisible(activo);
			paneles[i].setManaged(activo);
			botonesNav[i].getStyleClass().removeAll("nav-btn", "nav-btn-active", "nav-btn-locked");
			if ((i == 1 || i == 2) && turnoAbierto == null) {
				botonesNav[i].getStyleClass().add("nav-btn-locked");
			} else {
				botonesNav[i].getStyleClass().add(activo ? "nav-btn-active" : "nav-btn");
			}
		}
		if (indiceActivo == 3) {
			cargarTurnosCotejo();
			cargarCotejo();
		} else if (indiceActivo == 6) {
			cargarCategoriasInventario();
			cargarInventario();
			cargarMovimientosInventario();
		} else if (indiceActivo == 7) {
			sincronizarEstadoTurno();
			cargarHistorialCortes();
		}
	}

	private void actualizarEstadoInicial() {
		if (datos.isConectado()) {
			vista.getLblEstadoConexion().setText("Access: Conectado");
			vista.getLblEstadoConexion().getStyleClass().removeAll("badge-conexion", "badge-conexion-error");
			vista.getLblEstadoConexion().getStyleClass().add("badge-conexion");
			refrescarContadoresInicio();
		} else {
			vista.getLblEstadoConexion().setText("Access: Sin conexion");
			vista.getLblEstadoConexion().getStyleClass().removeAll("badge-conexion", "badge-conexion-error");
			vista.getLblEstadoConexion().getStyleClass().add("badge-conexion-error");
		}
	}

	private void refrescarContadoresInicio() {
		if (!datos.isConectado()) {
			return;
		}
		vista.getLblTotalCategorias().setText(String.valueOf(datos.contarActivos("categorias")));
		vista.getLblTotalSubcategorias().setText(String.valueOf(datos.contarActivos("subcategorias")));
		vista.getLblTotalProductos().setText(String.valueOf(datos.contarActivos("productos")));
	}

	// ==================== MODULO PRODUCTOS (PASO 4) ====================

	private void inicializarModuloProductos() {
		configurarTablas();
		configurarEventosProductos();
		configurarEventosCategoriasYSubcategorias();
		configurarEventosExtras();
		configurarEventosRepartidores();

		vista.getCmbTamanoNombre().setItems(FXCollections.observableArrayList("Grande", "Familiar", "Jumbo"));

		if (datos.isConectado()) {
			recargarTodoCatalogo();
		}
	}

	private void configurarTablas() {
		// Tabla Productos
		vista.getColProdId().setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
		vista.getColProdSku().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getSku())));
		vista.getColProdNombre()
				.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getNombre())));
		vista.getColProdSubcat().setCellValueFactory(c -> {
			Subcategoria sub = mapaSubcategorias.get(c.getValue().getIdSubcategoria());
			return new SimpleStringProperty(sub != null ? sub.getNombre() : "-");
		});
		vista.getColProdPrecio()
				.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%.2f", c.getValue().getPrecioVenta())));
		vista.getColProdStock().setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getStockActual()));
		vista.getColProdEstado().setCellValueFactory(
				c -> new SimpleStringProperty(c.getValue().isActivo() ? "Activo" : "Inactivo"));
		vista.getTblProductos().setItems(listaProductos);

		// Tabla Tamanos
		vista.getColTamNombre()
				.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getTamano())));
		vista.getColTamPrecio()
				.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%.2f", c.getValue().getPrecio())));
		vista.getColTamEstado().setCellValueFactory(
				c -> new SimpleStringProperty(c.getValue().isActivo() ? "Activo" : "Inactivo"));
		vista.getTblTamanos().setItems(listaTamanos);

		// Tabla Categorias
		vista.getColCatId().setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
		vista.getColCatNombre()
				.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getNombre())));
		vista.getColCatSubCount().setCellValueFactory(
				c -> new SimpleIntegerProperty(datos.contarSubcategoriasActivas(c.getValue().getId())));
		vista.getColCatEstado().setCellValueFactory(
				c -> new SimpleStringProperty(c.getValue().isActivo() ? "Activa" : "Inactiva"));
		vista.getTblCategorias().setItems(listaCategorias);

		// Tabla Subcategorias
		vista.getColSubId().setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
		vista.getColSubCategoria().setCellValueFactory(c -> {
			Categoria cat = mapaCategorias.get(c.getValue().getIdCategoria());
			return new SimpleStringProperty(cat != null ? cat.getNombre() : "-");
		});
		vista.getColSubNombre()
				.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getNombre())));
		vista.getColSubEstado().setCellValueFactory(
				c -> new SimpleStringProperty(c.getValue().isActivo() ? "Activa" : "Inactiva"));
		vista.getTblSubcategorias().setItems(listaSubcategorias);

		// Tabla Extras
		vista.getColExtId().setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
		vista.getColExtNombre()
				.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getNombre())));
		vista.getColExtTipo().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getTipo())));
		vista.getColExtGrande()
				.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%.2f", c.getValue().getPrecioGrande())));
		vista.getColExtFamiliar().setCellValueFactory(
				c -> new SimpleStringProperty(String.format("$%.2f", c.getValue().getPrecioFamiliar())));
		vista.getColExtJumbo()
				.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%.2f", c.getValue().getPrecioJumbo())));
		vista.getColExtEstado().setCellValueFactory(
				c -> new SimpleStringProperty(c.getValue().isActivo() ? "Activo" : "Inactivo"));
		vista.getTblExtras().setItems(listaExtras);

		// Tabla Repartidores
		vista.getColRepId().setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
		vista.getColRepNombre()
				.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getNombre())));
		vista.getColRepTelefono()
				.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getTelefono())));
		vista.getColRepEstado().setCellValueFactory(
				c -> new SimpleStringProperty(c.getValue().isActivo() ? "Activo" : "Inactivo"));
		vista.getTblRepartidores().setItems(listaRepartidores);
	}

	private void configurarEventosProductos() {
		vista.getTxtBuscarProducto().textProperty().addListener((obs, o, n) -> aplicarFiltroProductos());
		vista.getChkMostrarInactivosProd().setOnAction(e -> aplicarFiltroProductos());
		vista.getBtnRefrescarProductos().setOnAction(e -> recargarTodoCatalogo());

		vista.getCmbFiltroCategoria().setOnAction(e -> {
			Categoria cat = vista.getCmbFiltroCategoria().getValue();
			cargarComboSubcategoriasFiltro(cat != null && cat.getId() > 0 ? cat.getId() : null);
			aplicarFiltroProductos();
		});
		vista.getCmbFiltroSubcategoria().setOnAction(e -> aplicarFiltroProductos());

		vista.getCmbProdCategoria().setOnAction(e -> {
			Categoria cat = vista.getCmbProdCategoria().getValue();
			cargarComboSubcategoriasFormulario(cat != null ? cat.getId() : 0, null);
		});

		vista.getTblProductos().getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
			if (newSel != null) {
				cargarProductoEnFormulario(newSel);
			}
		});

		vista.getTxtProdImagen().textProperty().addListener((obs, o, n) -> mostrarImagenProducto(n));
		vista.getBtnSeleccionarImagen().setOnAction(e -> seleccionarImagenProducto());

		vista.getBtnProdNuevo().setOnAction(e -> limpiarFormularioProducto());
		vista.getBtnProdGuardar().setOnAction(e -> guardarProducto());
		vista.getBtnProdBajaLogica().setOnAction(e -> toggleEstadoProducto());

		vista.getTblTamanos().getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
			tamanoSeleccionado = n;
			if (n != null) {
				vista.getCmbTamanoNombre().setValue(n.getTamano());
				vista.getTxtTamanoPrecio().setText(String.valueOf(n.getPrecio()));
				vista.getBtnTamanoBaja().setText(n.isActivo() ? "Baja" : "Activar");
			}
		});
		vista.getBtnTamanoGuardar().setOnAction(e -> guardarTamanoProducto());
		vista.getBtnTamanoBaja().setOnAction(e -> toggleEstadoTamano());
	}

	private void configurarEventosCategoriasYSubcategorias() {
		vista.getChkMostrarInactivasCat().setOnAction(e -> cargarCategorias());
		vista.getChkMostrarInactivasSub().setOnAction(e -> cargarSubcategorias());

		vista.getTblCategorias().getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
			categoriaSeleccionada = n;
			if (n != null) {
				vista.getTxtCatNombre().setText(n.getNombre());
				vista.getTxtCatDescripcion().setText(n.getDescripcion());
				vista.getBtnCatBajaLogica().setText(n.isActivo() ? "Dar de baja" : "Reactivar");
				validarMinimoSubcategorias(n);
			}
		});

		vista.getBtnCatNuevo().setOnAction(e -> limpiarFormularioCategoria());
		vista.getBtnCatGuardar().setOnAction(e -> guardarCategoria());
		vista.getBtnCatBajaLogica().setOnAction(e -> toggleEstadoCategoria());

		vista.getTblSubcategorias().getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
			subcategoriaSeleccionada = n;
			if (n != null) {
				vista.getCmbSubCategoriaPadre().setValue(mapaCategorias.get(n.getIdCategoria()));
				vista.getTxtSubNombre().setText(n.getNombre());
				vista.getTxtSubDescripcion().setText(n.getDescripcion());
				vista.getBtnSubBajaLogica().setText(n.isActivo() ? "Dar de baja" : "Reactivar");
			}
		});

		vista.getBtnSubNuevo().setOnAction(e -> limpiarFormularioSubcategoria());
		vista.getBtnSubGuardar().setOnAction(e -> guardarSubcategoria());
		vista.getBtnSubBajaLogica().setOnAction(e -> toggleEstadoSubcategoria());
	}

	private void configurarEventosExtras() {
		vista.getChkMostrarInactivosExt().setOnAction(e -> cargarExtras());
		vista.getTblExtras().getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
			extraSeleccionado = n;
			if (n != null) {
				vista.getTxtExtNombre().setText(n.getNombre());
				vista.getTxtExtTipo().setText(n.getTipo());
				vista.getTxtExtGrande().setText(String.valueOf(n.getPrecioGrande()));
				vista.getTxtExtFamiliar().setText(String.valueOf(n.getPrecioFamiliar()));
				vista.getTxtExtJumbo().setText(String.valueOf(n.getPrecioJumbo()));
				vista.getBtnExtBajaLogica().setText(n.isActivo() ? "Baja" : "Activar");
			}
		});
		vista.getBtnExtNuevo().setOnAction(e -> limpiarFormularioExtra());
		vista.getBtnExtGuardar().setOnAction(e -> guardarExtra());
		vista.getBtnExtBajaLogica().setOnAction(e -> toggleEstadoExtra());
	}

	private void configurarEventosRepartidores() {
		vista.getChkMostrarInactivosRep().setOnAction(e -> cargarRepartidores());
		vista.getTblRepartidores().getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
			repartidorSeleccionado = n;
			if (n != null) {
				vista.getTxtRepNombre().setText(n.getNombre());
				vista.getTxtRepTelefono().setText(n.getTelefono());
				vista.getBtnRepBajaLogica().setText(n.isActivo() ? "Baja" : "Activar");
			}
		});
		vista.getBtnRepNuevo().setOnAction(e -> limpiarFormularioRepartidor());
		vista.getBtnRepGuardar().setOnAction(e -> guardarRepartidor());
		vista.getBtnRepBajaLogica().setOnAction(e -> toggleEstadoRepartidor());
	}

	private void recargarTodoCatalogo() {
		cargarCategorias();
		cargarSubcategorias();
		cargarCombosCategorias();
		aplicarFiltroProductos();
		cargarExtras();
		cargarRepartidores();
		refrescarContadoresInicio();
	}

	// ==================== LOGICA DE CARGA Y FILTROS ====================

	private void cargarCategorias() {
		boolean soloActivas = !vista.getChkMostrarInactivasCat().isSelected();
		List<Categoria> cats = datos.listarCategorias(soloActivas);
		listaCategorias.setAll(cats);
		mapaCategorias.clear();
		for (Categoria c : datos.listarCategorias(false)) {
			mapaCategorias.put(c.getId(), c);
		}
		vista.getTblCategorias().refresh();
	}

	private void cargarSubcategorias() {
		boolean soloActivas = !vista.getChkMostrarInactivasSub().isSelected();
		List<Subcategoria> subs = datos.listarSubcategorias(null, soloActivas);
		listaSubcategorias.setAll(subs);
		mapaSubcategorias.clear();
		for (Subcategoria s : datos.listarSubcategorias(null, false)) {
			mapaSubcategorias.put(s.getId(), s);
		}
		vista.getTblSubcategorias().refresh();
	}

	private void cargarCombosCategorias() {
		List<Categoria> activas = datos.listarCategorias(true);

		ObservableList<Categoria> filtro = FXCollections.observableArrayList();
		filtro.add(new Categoria(0, "Todas las categorías", "", true));
		filtro.addAll(activas);
		vista.getCmbFiltroCategoria().setItems(filtro);
		vista.getCmbFiltroCategoria().getSelectionModel().selectFirst();

		vista.getCmbProdCategoria().setItems(FXCollections.observableArrayList(activas));
		vista.getCmbSubCategoriaPadre().setItems(FXCollections.observableArrayList(activas));
		cargarComboSubcategoriasFiltro(null);
	}

	private void cargarComboSubcategoriasFiltro(Integer idCategoria) {
		ObservableList<Subcategoria> filtro = FXCollections.observableArrayList();
		filtro.add(new Subcategoria(0, 0, "Todas las subcategorías", "", true));
		filtro.addAll(datos.listarSubcategorias(idCategoria, true));
		vista.getCmbFiltroSubcategoria().setItems(filtro);
		vista.getCmbFiltroSubcategoria().getSelectionModel().selectFirst();
	}

	private void cargarComboSubcategoriasFormulario(int idCategoria, Integer idSubSeleccionada) {
		if (idCategoria <= 0) {
			vista.getCmbProdSubcategoria().setItems(FXCollections.observableArrayList());
			return;
		}
		List<Subcategoria> subs = datos.listarSubcategorias(idCategoria, true);
		vista.getCmbProdSubcategoria().setItems(FXCollections.observableArrayList(subs));
		if (idSubSeleccionada != null) {
			for (Subcategoria s : subs) {
				if (s.getId() == idSubSeleccionada) {
					vista.getCmbProdSubcategoria().setValue(s);
					break;
				}
			}
		} else if (!subs.isEmpty()) {
			vista.getCmbProdSubcategoria().getSelectionModel().selectFirst();
		}
	}

	private void aplicarFiltroProductos() {
		String texto = textoSeguro(vista.getTxtBuscarProducto().getText()).trim().toLowerCase();
		boolean mostrarInactivos = vista.getChkMostrarInactivosProd().isSelected();
		Categoria catFiltro = vista.getCmbFiltroCategoria().getValue();
		Subcategoria subFiltro = vista.getCmbFiltroSubcategoria().getValue();

		List<Producto> todos = datos.listarTodos();
		listaProductos.clear();
		for (Producto p : todos) {
			if (!mostrarInactivos && !p.isActivo()) {
				continue;
			}
			if (!texto.isEmpty()) {
				boolean coincideNombre = textoSeguro(p.getNombre()).toLowerCase().contains(texto);
				boolean coincideSku = textoSeguro(p.getSku()).toLowerCase().contains(texto);
				if (!coincideNombre && !coincideSku) {
					continue;
				}
			}
			if (subFiltro != null && subFiltro.getId() > 0 && p.getIdSubcategoria() != subFiltro.getId()) {
				continue;
			}
			if (catFiltro != null && catFiltro.getId() > 0) {
				Subcategoria subProd = mapaSubcategorias.get(p.getIdSubcategoria());
				if (subProd == null || subProd.getIdCategoria() != catFiltro.getId()) {
					continue;
				}
			}
			listaProductos.add(p);
		}
	}

	// ==================== CRUD PRODUCTOS Y TAMANOS ====================

	private void cargarProductoEnFormulario(Producto p) {
		productoSeleccionado = p;
		vista.getTxtProdSku().setText(p.getSku());
		vista.getTxtProdNombre().setText(p.getNombre());
		vista.getTxtProdDescripcion().setText(p.getDescripcion());
		vista.getTxtProdPrecioCompra().setText(String.valueOf(p.getPrecioCompra()));
		vista.getTxtProdPrecioVenta().setText(String.valueOf(p.getPrecioVenta()));
		vista.getTxtProdUnidad().setText(p.getUnidadMedida());
		vista.getTxtProdStockActual().setText(String.valueOf(p.getStockActual()));
		vista.getTxtProdStockMinimo().setText(String.valueOf(p.getStockMinimo()));
		vista.getTxtProdImagen().setText(p.getImagenRuta());
		vista.getBtnProdBajaLogica().setText(p.isActivo() ? "Dar de baja" : "Reactivar");

		Subcategoria sub = mapaSubcategorias.get(p.getIdSubcategoria());
		if (sub != null) {
			Categoria cat = mapaCategorias.get(sub.getIdCategoria());
			vista.getCmbProdCategoria().setValue(cat);
			cargarComboSubcategoriasFormulario(sub.getIdCategoria(), sub.getId());
		}

		mostrarImagenProducto(p.getImagenRuta());
		cargarTamanosProducto(p.getId());
	}

	private void limpiarFormularioProducto() {
		productoSeleccionado = null;
		tamanoSeleccionado = null;
		vista.getTblProductos().getSelectionModel().clearSelection();
		vista.getTxtProdSku().clear();
		vista.getTxtProdNombre().clear();
		vista.getTxtProdDescripcion().clear();
		vista.getTxtProdPrecioCompra().setText("0");
		vista.getTxtProdPrecioVenta().setText("0");
		vista.getTxtProdUnidad().setText("Pieza");
		vista.getTxtProdStockActual().setText("50");
		vista.getTxtProdStockMinimo().setText("10");
		vista.getTxtProdImagen().clear();
		vista.getImgPreviewProducto().setImage(null);
		vista.getBtnProdBajaLogica().setText("Dar de baja");
		listaTamanos.clear();
		vista.getCmbTamanoNombre().setValue(null);
		vista.getTxtTamanoPrecio().clear();
	}

	private void guardarProducto() {
		String sku = textoSeguro(vista.getTxtProdSku().getText()).trim();
		String nombre = textoSeguro(vista.getTxtProdNombre().getText()).trim();
		Subcategoria sub = vista.getCmbProdSubcategoria().getValue();
		String img = textoSeguro(vista.getTxtProdImagen().getText()).trim();

		if (sku.isEmpty() || nombre.isEmpty() || sub == null || img.isEmpty()) {
			mostrarAlerta(Alert.AlertType.WARNING, "Campos requeridos",
					"Captura SKU, Nombre, Subcategoría y Ruta de imagen.");
			return;
		}

		double precioCompra = parseDouble(vista.getTxtProdPrecioCompra().getText(), 0.0);
		double precioVenta = parseDouble(vista.getTxtProdPrecioVenta().getText(), -1.0);
		int stockActual = parseInt(vista.getTxtProdStockActual().getText(), 0);
		int stockMinimo = parseInt(vista.getTxtProdStockMinimo().getText(), 0);
		String unidad = textoSeguro(vista.getTxtProdUnidad().getText()).trim();
		if (unidad.isEmpty()) {
			unidad = "Pieza";
		}

		if (precioVenta < 0) {
			mostrarAlerta(Alert.AlertType.WARNING, "Precio inválido", "Ingresa un precio base válido.");
			return;
		}

		Producto p = productoSeleccionado != null ? productoSeleccionado : new Producto();
		p.setSku(sku);
		p.setNombre(nombre);
		p.setDescripcion(textoSeguro(vista.getTxtProdDescripcion().getText()).trim());
		p.setIdSubcategoria(sub.getId());
		p.setPrecioCompra(precioCompra);
		p.setPrecioVenta(precioVenta);
		p.setStockActual(stockActual);
		p.setStockMinimo(stockMinimo);
		p.setUnidadMedida(unidad);
		p.setImagenRuta(img);
		if (productoSeleccionado == null) {
			p.setActivo(true);
		}

		int id = datos.guardarProducto(p);
		if (id > 0) {
			productoSeleccionado = p;
			aplicarFiltroProductos();
			refrescarContadoresInicio();
			mostrarAlerta(Alert.AlertType.INFORMATION, "Producto guardado",
					"Se guardó correctamente: " + p.getNombre());
		} else {
			mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo guardar el producto en Access.");
		}
	}

	private void toggleEstadoProducto() {
		if (productoSeleccionado == null) {
			mostrarAlerta(Alert.AlertType.WARNING, "Selecciona un producto",
					"Selecciona un producto de la tabla primero.");
			return;
		}
		boolean nuevoEstado = !productoSeleccionado.isActivo();
		if (datos.cambiarEstadoProducto(productoSeleccionado.getId(), nuevoEstado)) {
			productoSeleccionado.setActivo(nuevoEstado);
			vista.getBtnProdBajaLogica().setText(nuevoEstado ? "Dar de baja" : "Reactivar");
			aplicarFiltroProductos();
			refrescarContadoresInicio();
		}
	}

	private void seleccionarImagenProducto() {
		FileChooser fc = new FileChooser();
		fc.setTitle("Seleccionar imagen del producto");
		fc.getExtensionFilters().add(
				new FileChooser.ExtensionFilter("Imágenes (*.png, *.jpg, *.jpeg)", "*.png", "*.jpg", "*.jpeg"));
		Window owner = vista.getPaneProductos().getScene() != null ? vista.getPaneProductos().getScene().getWindow()
				: null;
		File archivo = fc.showOpenDialog(owner);
		if (archivo == null) {
			return;
		}
		try {
			Path carpetaImagenes = Paths.get("imagenes");
			if (!Files.exists(carpetaImagenes)) {
				Files.createDirectories(carpetaImagenes);
			}
			Path destino = carpetaImagenes.resolve(archivo.getName());
			if (!archivo.toPath().toAbsolutePath().equals(destino.toAbsolutePath())) {
				Files.copy(archivo.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
			}
			vista.getTxtProdImagen().setText("imagenes/" + archivo.getName());
		} catch (Exception ex) {
			mostrarAlerta(Alert.AlertType.ERROR, "Error al copiar imagen", ex.getMessage());
		}
	}

	private void mostrarImagenProducto(String ruta) {
		if (ruta == null || ruta.trim().isEmpty()) {
			vista.getImgPreviewProducto().setImage(null);
			return;
		}
		File f = new File(ruta.trim());
		if (f.exists() && f.isFile()) {
			vista.getImgPreviewProducto().setImage(new Image(f.toURI().toString(), true));
		} else {
			vista.getImgPreviewProducto().setImage(null);
		}
	}

	private void cargarTamanosProducto(int idProducto) {
		listaTamanos.setAll(datos.listarTamanosPorProducto(idProducto, false));
		tamanoSeleccionado = null;
		vista.getCmbTamanoNombre().setValue(null);
		vista.getTxtTamanoPrecio().clear();
	}

	private void guardarTamanoProducto() {
		if (productoSeleccionado == null || productoSeleccionado.getId() <= 0) {
			mostrarAlerta(Alert.AlertType.WARNING, "Producto no guardado",
					"Guarda o selecciona un producto antes de agregar tamaños.");
			return;
		}
		String nombreTam = textoSeguro(vista.getCmbTamanoNombre().getEditor().getText()).trim();
		if (nombreTam.isEmpty() && vista.getCmbTamanoNombre().getValue() != null) {
			nombreTam = vista.getCmbTamanoNombre().getValue().trim();
		}
		double precio = parseDouble(vista.getTxtTamanoPrecio().getText(), -1.0);
		if (nombreTam.isEmpty() || precio < 0) {
			mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", "Indica tamaño y precio válido.");
			return;
		}

		ProductoTamano t = tamanoSeleccionado != null ? tamanoSeleccionado : new ProductoTamano();
		t.setIdProducto(productoSeleccionado.getId());
		t.setTamano(nombreTam);
		t.setPrecio(precio);
		if (tamanoSeleccionado == null) {
			t.setActivo(true);
		}

		if (datos.guardarTamano(t)) {
			cargarTamanosProducto(productoSeleccionado.getId());
		}
	}

	private void toggleEstadoTamano() {
		if (tamanoSeleccionado == null) {
			return;
		}
		boolean nuevo = !tamanoSeleccionado.isActivo();
		if (datos.cambiarEstadoTamano(tamanoSeleccionado.getId(), nuevo)) {
			cargarTamanosProducto(productoSeleccionado.getId());
		}
	}

	// ==================== CRUD CATEGORIAS Y SUBCATEGORIAS ====================

	private void validarMinimoSubcategorias(Categoria cat) {
		if (cat == null) {
			return;
		}
		int count = datos.contarSubcategoriasActivas(cat.getId());
		vista.getLblAvisoSubcategorias().getStyleClass().removeAll("ok-banner", "warning-banner");
		if (cat.isActivo() && count < 2) {
			vista.getLblAvisoSubcategorias().getStyleClass().add("warning-banner");
			vista.getLblAvisoSubcategorias().setText("Atención: '" + cat.getNombre() + "' tiene " + count
					+ " subcategoría(s) activa(s). Se requieren mínimo 2.");
		} else {
			vista.getLblAvisoSubcategorias().getStyleClass().add("ok-banner");
			vista.getLblAvisoSubcategorias().setText(
					"'" + cat.getNombre() + "' cumple con " + count + " subcategoría(s) activa(s).");
		}
	}

	private void limpiarFormularioCategoria() {
		categoriaSeleccionada = null;
		vista.getTblCategorias().getSelectionModel().clearSelection();
		vista.getTxtCatNombre().clear();
		vista.getTxtCatDescripcion().clear();
		vista.getBtnCatBajaLogica().setText("Dar de baja");
	}

	private void guardarCategoria() {
		String nombre = textoSeguro(vista.getTxtCatNombre().getText()).trim();
		if (nombre.isEmpty()) {
			mostrarAlerta(Alert.AlertType.WARNING, "Nombre requerido", "Escribe el nombre de la categoría.");
			return;
		}
		Categoria c = categoriaSeleccionada != null ? categoriaSeleccionada : new Categoria();
		c.setNombre(nombre);
		c.setDescripcion(textoSeguro(vista.getTxtCatDescripcion().getText()).trim());
		if (categoriaSeleccionada == null) {
			c.setActivo(true);
		}
		if (datos.guardarCategoria(c)) {
			recargarTodoCatalogo();
			limpiarFormularioCategoria();
		}
	}

	private void toggleEstadoCategoria() {
		if (categoriaSeleccionada == null) {
			return;
		}
		boolean nuevo = !categoriaSeleccionada.isActivo();
		if (datos.cambiarEstadoCategoria(categoriaSeleccionada.getId(), nuevo)) {
			recargarTodoCatalogo();
			limpiarFormularioCategoria();
		}
	}

	private void limpiarFormularioSubcategoria() {
		subcategoriaSeleccionada = null;
		vista.getTblSubcategorias().getSelectionModel().clearSelection();
		vista.getTxtSubNombre().clear();
		vista.getTxtSubDescripcion().clear();
		vista.getBtnSubBajaLogica().setText("Dar de baja");
	}

	private void guardarSubcategoria() {
		Categoria padre = vista.getCmbSubCategoriaPadre().getValue();
		String nombre = textoSeguro(vista.getTxtSubNombre().getText()).trim();
		if (padre == null || nombre.isEmpty()) {
			mostrarAlerta(Alert.AlertType.WARNING, "Datos requeridos",
					"Selecciona la categoría padre y escribe el nombre.");
			return;
		}
		Subcategoria s = subcategoriaSeleccionada != null ? subcategoriaSeleccionada : new Subcategoria();
		s.setIdCategoria(padre.getId());
		s.setNombre(nombre);
		s.setDescripcion(textoSeguro(vista.getTxtSubDescripcion().getText()).trim());
		if (subcategoriaSeleccionada == null) {
			s.setActivo(true);
		}
		if (datos.guardarSubcategoria(s)) {
			recargarTodoCatalogo();
			limpiarFormularioSubcategoria();
		}
	}

	private void toggleEstadoSubcategoria() {
		if (subcategoriaSeleccionada == null) {
			return;
		}
		boolean nuevo = !subcategoriaSeleccionada.isActivo();
		if (datos.cambiarEstadoSubcategoria(subcategoriaSeleccionada.getId(), nuevo)) {
			recargarTodoCatalogo();
			limpiarFormularioSubcategoria();
		}
	}

	// ==================== CRUD EXTRAS ====================

	private void cargarExtras() {
		boolean soloActivos = !vista.getChkMostrarInactivosExt().isSelected();
		listaExtras.setAll(datos.listarExtras(soloActivos));
	}

	private void limpiarFormularioExtra() {
		extraSeleccionado = null;
		vista.getTblExtras().getSelectionModel().clearSelection();
		vista.getTxtExtNombre().clear();
		vista.getTxtExtTipo().clear();
		vista.getTxtExtGrande().clear();
		vista.getTxtExtFamiliar().clear();
		vista.getTxtExtJumbo().clear();
		vista.getBtnExtBajaLogica().setText("Baja");
	}

	private void guardarExtra() {
		String nombre = textoSeguro(vista.getTxtExtNombre().getText()).trim();
		String tipo = textoSeguro(vista.getTxtExtTipo().getText()).trim();
		if (nombre.isEmpty() || tipo.isEmpty()) {
			mostrarAlerta(Alert.AlertType.WARNING, "Campos requeridos", "Ingresa nombre y tipo del extra.");
			return;
		}
		ExtraCatalogo e = extraSeleccionado != null ? extraSeleccionado : new ExtraCatalogo();
		e.setNombre(nombre);
		e.setTipo(tipo);
		e.setPrecioGrande(parseDouble(vista.getTxtExtGrande().getText(), 0.0));
		e.setPrecioFamiliar(parseDouble(vista.getTxtExtFamiliar().getText(), 0.0));
		e.setPrecioJumbo(parseDouble(vista.getTxtExtJumbo().getText(), 0.0));
		if (extraSeleccionado == null) {
			e.setActivo(true);
		}
		if (datos.guardarExtra(e)) {
			cargarExtras();
			limpiarFormularioExtra();
		}
	}

	private void toggleEstadoExtra() {
		if (extraSeleccionado == null) {
			return;
		}
		boolean nuevo = !extraSeleccionado.isActivo();
		if (datos.cambiarEstadoExtra(extraSeleccionado.getId(), nuevo)) {
			cargarExtras();
			limpiarFormularioExtra();
		}
	}

	// ==================== CRUD REPARTIDORES ====================

	private void cargarRepartidores() {
		boolean soloActivos = !vista.getChkMostrarInactivosRep().isSelected();
		listaRepartidores.setAll(datos.listarRepartidores(soloActivos));
	}

	private void limpiarFormularioRepartidor() {
		repartidorSeleccionado = null;
		vista.getTblRepartidores().getSelectionModel().clearSelection();
		vista.getTxtRepNombre().clear();
		vista.getTxtRepTelefono().clear();
		vista.getBtnRepBajaLogica().setText("Baja");
	}

	private void guardarRepartidor() {
		String nombre = textoSeguro(vista.getTxtRepNombre().getText()).trim();
		if (nombre.isEmpty()) {
			mostrarAlerta(Alert.AlertType.WARNING, "Nombre requerido", "Ingresa el nombre del repartidor.");
			return;
		}
		Repartidor r = repartidorSeleccionado != null ? repartidorSeleccionado : new Repartidor();
		r.setNombre(nombre);
		r.setTelefono(textoSeguro(vista.getTxtRepTelefono().getText()).trim());
		if (repartidorSeleccionado == null) {
			r.setActivo(true);
		}
		if (datos.guardarRepartidor(r)) {
			cargarRepartidores();
			limpiarFormularioRepartidor();
		}
	}

	private void toggleEstadoRepartidor() {
		if (repartidorSeleccionado == null) {
			return;
		}
		boolean nuevo = !repartidorSeleccionado.isActivo();
		if (datos.cambiarEstadoRepartidor(repartidorSeleccionado.getId(), nuevo)) {
			cargarRepartidores();
			limpiarFormularioRepartidor();
		}
	}

	// ==================== TURNOS, CORTE DE CAJA Y COTEJO ====================

	private void inicializarModuloTurnosYCortes() {
		vista.getBtnInicioAbrirTurno().setOnAction(e -> {
			mostrarPanel(7);
			vista.getTabPaneCortes().getSelectionModel().select(0);
		});
		vista.getBtnInicioIrCorte().setOnAction(e -> {
			mostrarPanel(7);
			vista.getTabPaneCortes().getSelectionModel().select(0);
		});
		vista.getBtnAbrirTurno().setOnAction(e -> abrirTurno());
		vista.getBtnRefrescarTurno().setOnAction(e -> sincronizarEstadoTurno());
		vista.getBtnCerrarTurno().setOnAction(e -> cerrarTurno());

		vista.getTxtCorteFondoSiguiente().textProperty().addListener((o, a, b) -> actualizarArqueoEnVivo());
		vista.getTxtCorteGastos().textProperty().addListener((o, a, b) -> actualizarArqueoEnVivo());
		vista.getTxtCorteEfectivoContado().textProperty().addListener((o, a, b) -> actualizarArqueoEnVivo());
		vista.getTxtCorteTarjetaCuaderno().textProperty().addListener((o, a, b) -> actualizarArqueoEnVivo());
		vista.getTxtCorteTransferCuaderno().textProperty().addListener((o, a, b) -> actualizarArqueoEnVivo());

		vista.getColCorteId().setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
		vista.getColCorteFecha().setCellValueFactory(c -> new SimpleStringProperty(textoCortoFecha(c.getValue().getFechaApertura())));
		vista.getColCorteCajero().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getCajero())));
		vista.getColCorteFondo().setCellValueFactory(c -> new SimpleStringProperty(formatearMoneda(c.getValue().getFondoInicial())));
		vista.getColCorteVendido().setCellValueFactory(c -> new SimpleStringProperty(formatearMoneda(c.getValue().getTotalVendido())));
		vista.getColCorteGastos().setCellValueFactory(c -> new SimpleStringProperty(formatearMoneda(c.getValue().getGastosTurno())));
		vista.getColCorteDiferencia().setCellValueFactory(c -> new SimpleStringProperty(String.format("$%+.2f", c.getValue().getDiferencia())));
		vista.getColCorteEstado().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getEstado())));
		vista.getTblCortes().setItems(listaCortes);

		vista.getTblCortes().getSelectionModel().selectedItemProperty().addListener((obs, oldV, nuevo) -> {
			corteSeleccionado = nuevo;
			mostrarDetalleCorte(nuevo);
		});

		vista.getBtnFiltrarCortes().setOnAction(e -> cargarHistorialCortes());
		vista.getBtnVerTodosCortes().setOnAction(e -> {
			vista.getDpFiltroCortes().setValue(null);
			cargarHistorialCortes();
		});
		vista.getBtnVerTicketCorte().setOnAction(e -> {
			if (corteSeleccionado == null) {
				mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Selecciona un corte de la tabla para ver su ticket.");
				return;
			}
			mostrarTicketCorte(corteSeleccionado);
		});

		cargarHistorialCortes();
	}

	private void inicializarModuloCotejo() {
		vista.getDpFechaCotejo().setValue(LocalDate.now());
		vista.getBtnCotejoHoy().setOnAction(e -> {
			vista.getDpFechaCotejo().setValue(LocalDate.now());
			cargarTurnosCotejo();
			cargarCotejo();
		});
		vista.getDpFechaCotejo().setOnAction(e -> {
			cargarTurnosCotejo();
			cargarCotejo();
		});
		vista.getCmbTurnoCotejo().setOnAction(e -> cargarCotejo());
		vista.getBtnRefrescarCotejo().setOnAction(e -> {
			cargarTurnosCotejo();
			cargarCotejo();
		});

		vista.getColTarFolio().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getFolio())));
		vista.getColTarHora().setCellValueFactory(c -> new SimpleStringProperty(textoCortoHora(c.getValue().getFechaPago())));
		vista.getColTarCliente().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getCliente())));
		vista.getColTarCanal().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getCanal())));
		vista.getColTarMonto().setCellValueFactory(c -> new SimpleStringProperty(formatearMoneda(c.getValue().getMonto())));
		vista.getTblCotejoTarjeta().setItems(listaPagosTarjeta);

		vista.getColTraFolio().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getFolio())));
		vista.getColTraHora().setCellValueFactory(c -> new SimpleStringProperty(textoCortoHora(c.getValue().getFechaPago())));
		vista.getColTraCliente().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getCliente())));
		vista.getColTraCanal().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getCanal())));
		vista.getColTraMonto().setCellValueFactory(c -> new SimpleStringProperty(formatearMoneda(c.getValue().getMonto())));
		vista.getTblCotejoTransfer().setItems(listaPagosTransfer);

		vista.getTxtTicketsFisicosTarjeta().textProperty().addListener((o, a, b) -> compararTicketsFisicos());
		vista.getTxtTicketsFisicosTransfer().textProperty().addListener((o, a, b) -> compararTicketsFisicos());

		cargarTurnosCotejo();
		cargarCotejo();
	}

	private void sincronizarEstadoTurno() {
		turnoAbierto = datos.obtenerTurnoAbierto();
		boolean abierto = turnoAbierto != null;

		vista.getLblEstadoTurno().getStyleClass().removeAll("badge-turno-abierto", "badge-turno-cerrado");
		if (abierto) {
			vista.getLblEstadoTurno().setText("Turno: Abierto • Fondo " + formatearMoneda(turnoAbierto.getFondoInicial()));
			vista.getLblEstadoTurno().getStyleClass().add("badge-turno-abierto");
			vista.getLblInicioTurnoDetalle().setText("Turno #" + turnoAbierto.getId() + " abierto por "
					+ turnoAbierto.getCajero() + " (" + textoCortoFecha(turnoAbierto.getFechaApertura())
					+ ") con fondo inicial de " + formatearMoneda(turnoAbierto.getFondoInicial()) + ".");
			vista.getLblInicioVentasTurno().setText(formatearMoneda(turnoAbierto.getTotalVendido()));
			vista.getBtnInicioAbrirTurno().setVisible(false);
			vista.getBtnInicioAbrirTurno().setManaged(false);
			vista.getBtnInicioIrCorte().setVisible(true);
			vista.getBtnInicioIrCorte().setManaged(true);

			vista.getBoxAbrirTurno().setVisible(false);
			vista.getBoxAbrirTurno().setManaged(false);
			vista.getBoxCerrarTurno().setVisible(true);
			vista.getBoxCerrarTurno().setManaged(true);

			vista.getLblTurnoInfoApertura().setText("Turno #" + turnoAbierto.getId() + " | Cajero: "
					+ turnoAbierto.getCajero() + " | Apertura: " + textoCortoFecha(turnoAbierto.getFechaApertura()));
			vista.getLblTurnoPedidos().setText(String.format("Pedidos cobrados: %d (%d Domicilio / %d Local)",
					turnoAbierto.getPedidosCobrados(), turnoAbierto.getPedidosDomicilio(),
					turnoAbierto.getPedidosLocal()));
			vista.getLblTurnoFondoInicial().setText("Fondo inicial: " + formatearMoneda(turnoAbierto.getFondoInicial()));
			vista.getLblTurnoVentasEfec().setText("Ventas Efectivo: " + formatearMoneda(turnoAbierto.getVentasEfectivo()));
			vista.getLblTurnoVentasTarj().setText(String.format("Ventas Tarjeta (%d pagos): %s",
					turnoAbierto.getCantidadTarjeta(), formatearMoneda(turnoAbierto.getVentasTarjeta())));
			vista.getLblTurnoVentasTransf().setText(String.format("Ventas Transferencia (%d pagos): %s",
					turnoAbierto.getCantidadTransferencia(), formatearMoneda(turnoAbierto.getVentasTransferencia())));
			vista.getLblTurnoDescuentos().setText("Descuentos otorgados: " + formatearMoneda(turnoAbierto.getTotalDescuentos()));
			vista.getLblTurnoTotalVendido().setText("Total Vendido: " + formatearMoneda(turnoAbierto.getTotalVendido()));
			vista.getLblTurnoEfectivoAntesGastos().setText(
					"Efectivo en caja antes de gastos: " + formatearMoneda(turnoAbierto.getEfectivoEnCajaAntesGastos()));
			actualizarArqueoEnVivo();
		} else {
			vista.getLblEstadoTurno().setText("Turno: Cerrado");
			vista.getLblEstadoTurno().getStyleClass().add("badge-turno-cerrado");
			vista.getLblInicioTurnoDetalle().setText(
					"No hay un turno abierto actualmente. Abre turno con el fondo inicial para habilitar Domicilio y Local.");
			vista.getLblInicioVentasTurno().setText("$0.00");
			vista.getBtnInicioAbrirTurno().setVisible(true);
			vista.getBtnInicioAbrirTurno().setManaged(true);
			vista.getBtnInicioIrCorte().setVisible(false);
			vista.getBtnInicioIrCorte().setManaged(false);

			vista.getBoxAbrirTurno().setVisible(true);
			vista.getBoxAbrirTurno().setManaged(true);
			vista.getBoxCerrarTurno().setVisible(false);
			vista.getBoxCerrarTurno().setManaged(false);
		}

		for (int i = 1; i <= 2; i++) {
			botonesNav[i].getStyleClass().removeAll("nav-btn", "nav-btn-active", "nav-btn-locked");
			if (!abierto) {
				botonesNav[i].getStyleClass().add("nav-btn-locked");
			} else {
				boolean esActivo = paneles[i].isVisible();
				botonesNav[i].getStyleClass().add(esActivo ? "nav-btn-active" : "nav-btn");
			}
		}
	}

	private void abrirTurno() {
		String cajero = vista.getTxtTurnoCajero().getText().trim();
		double fondo = parseDouble(vista.getTxtTurnoFondoInicial().getText(), -1);
		if (fondo < 0) {
			mostrarAlerta(Alert.AlertType.WARNING, "Dato inválido", "Ingresa un fondo inicial válido mayor o igual a 0.");
			return;
		}
		TurnoCorte creado = datos.abrirTurno(cajero, fondo);
		if (creado == null) {
			mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo abrir el turno (verifica si ya hay uno abierto).");
			return;
		}
		vista.getTxtCorteFondoSiguiente().setText(String.valueOf((int) fondo));
		vista.getTxtCorteGastos().setText("0");
		vista.getTxtCorteDetalleGastos().clear();
		vista.getTxtCorteEfectivoContado().clear();
		vista.getTxtCorteTarjetaCuaderno().clear();
		vista.getTxtCorteTransferCuaderno().clear();
		sincronizarEstadoTurno();
		mostrarAlerta(Alert.AlertType.INFORMATION, "Turno abierto",
				"Turno #" + creado.getId() + " abierto con fondo de " + formatearMoneda(fondo) + ".");
	}

	private void actualizarArqueoEnVivo() {
		if (turnoAbierto == null) {
			return;
		}
		double fondoManana = Math.max(0, parseDouble(vista.getTxtCorteFondoSiguiente().getText(), 0));
		double gastos = Math.max(0, parseDouble(vista.getTxtCorteGastos().getText(), 0));
		double esperadoNeto = turnoAbierto.getEfectivoEnCajaAntesGastos() - (fondoManana + gastos);
		vista.getLblCorteEsperadoNeto().setText("Efectivo esperado después de gastos: " + formatearMoneda(esperadoNeto));

		String efRaw = vista.getTxtCorteEfectivoContado().getText().trim();
		String tarRaw = vista.getTxtCorteTarjetaCuaderno().getText().trim();
		String traRaw = vista.getTxtCorteTransferCuaderno().getText().trim();

		vista.getLblCorteDiffEfectivo().setText("Diferencia Efectivo: "
				+ (efRaw.isEmpty() ? "Ingresa efectivo contado" : formatearDiferencia(parseDouble(efRaw, 0) - esperadoNeto)));
		vista.getLblCorteDiffTarjeta().setText("Diferencia Tarjeta: "
				+ (tarRaw.isEmpty() ? "Ingresa tarjeta del cuaderno" : formatearDiferencia(parseDouble(tarRaw, 0) - turnoAbierto.getVentasTarjeta())));
		vista.getLblCorteDiffTransfer().setText("Diferencia Transferencia: "
				+ (traRaw.isEmpty() ? "Ingresa transf. del cuaderno" : formatearDiferencia(parseDouble(traRaw, 0) - turnoAbierto.getVentasTransferencia())));
	}

	private void cerrarTurno() {
		if (turnoAbierto == null) {
			return;
		}
		double fondoManana = Math.max(0, parseDouble(vista.getTxtCorteFondoSiguiente().getText(), 0));
		double gastos = Math.max(0, parseDouble(vista.getTxtCorteGastos().getText(), 0));
		double esperadoNeto = turnoAbierto.getEfectivoEnCajaAntesGastos() - (fondoManana + gastos);

		double efContado = vista.getTxtCorteEfectivoContado().getText().trim().isEmpty() ? esperadoNeto
				: Math.max(0, parseDouble(vista.getTxtCorteEfectivoContado().getText(), 0));
		double tarCuaderno = vista.getTxtCorteTarjetaCuaderno().getText().trim().isEmpty()
				? turnoAbierto.getVentasTarjeta()
				: Math.max(0, parseDouble(vista.getTxtCorteTarjetaCuaderno().getText(), 0));
		double traCuaderno = vista.getTxtCorteTransferCuaderno().getText().trim().isEmpty()
				? turnoAbierto.getVentasTransferencia()
				: Math.max(0, parseDouble(vista.getTxtCorteTransferCuaderno().getText(), 0));

		TurnoCorte cerrado = turnoAbierto;
		boolean ok = datos.cerrarTurno(cerrado, gastos, fondoManana, efContado, tarCuaderno, traCuaderno,
				vista.getTxtCorteDetalleGastos().getText());
		if (!ok) {
			mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo cerrar el turno en Access.");
			return;
		}

		sincronizarEstadoTurno();
		cargarHistorialCortes();
		vista.getTabPaneCortes().getSelectionModel().select(1);
		mostrarTicketCorte(cerrado);
	}

	private void cargarHistorialCortes() {
		LocalDate fecha = vista.getDpFiltroCortes().getValue();
		listaCortes.setAll(datos.listarCortesCerrados(fecha));
		if (!listaCortes.isEmpty()) {
			vista.getTblCortes().getSelectionModel().select(0);
		} else {
			vista.getTxtAreaCorteDetalle().setText("No hay cortes cerrados para mostrar.");
		}
	}

	private void mostrarDetalleCorte(TurnoCorte corte) {
		if (corte == null) {
			vista.getTxtAreaCorteDetalle().clear();
			return;
		}
		vista.getTxtAreaCorteDetalle().setText(construirTextoTicketCorte(corte));
	}

	private void mostrarTicketCorte(TurnoCorte corte) {
		Alert dialogo = new Alert(Alert.AlertType.INFORMATION);
		dialogo.setTitle("Ticket de Corte de Caja");
		dialogo.setHeaderText("Ferny's Pizza — Corte de Turno #" + corte.getId());
		TextArea area = new TextArea(construirTextoTicketCorte(corte));
		area.setEditable(false);
		area.setWrapText(true);
		area.setPrefSize(440, 360);
		dialogo.getDialogPane().setContent(area);
		dialogo.showAndWait();
	}

	private String construirTextoTicketCorte(TurnoCorte c) {
		StringBuilder sb = new StringBuilder();
		sb.append("========================================\n");
		sb.append("          FERNY'S PIZZA POS\n");
		sb.append("         TICKET DE CORTE DE CAJA\n");
		sb.append("========================================\n");
		sb.append("Turno ID:      #").append(c.getId()).append("\n");
		sb.append("Cajero:        ").append(textoSeguro(c.getCajero())).append("\n");
		sb.append("Apertura:      ").append(textoCortoFecha(c.getFechaApertura())).append("\n");
		sb.append("Cierre:        ").append(textoCortoFecha(c.getFechaCierre())).append("\n");
		sb.append("----------------------------------------\n");
		sb.append("Pedidos:       ").append(c.getPedidosCobrados()).append(" (")
				.append(c.getPedidosDomicilio()).append(" Dom / ").append(c.getPedidosLocal()).append(" Local)\n");
		sb.append("Fondo inicial: ").append(formatearMoneda(c.getFondoInicial())).append("\n");
		sb.append("Ventas Efec.:  ").append(formatearMoneda(c.getVentasEfectivo())).append("\n");
		sb.append("Ventas Tarj.:  ").append(formatearMoneda(c.getVentasTarjeta())).append(" (").append(c.getCantidadTarjeta()).append(")\n");
		sb.append("Ventas Trans.: ").append(formatearMoneda(c.getVentasTransferencia())).append(" (").append(c.getCantidadTransferencia()).append(")\n");
		sb.append("Descuentos:    ").append(formatearMoneda(c.getTotalDescuentos())).append("\n");
		sb.append("TOTAL VENDIDO: ").append(formatearMoneda(c.getTotalVendido())).append("\n");
		sb.append("----------------------------------------\n");
		sb.append("Fondo mañana:  -").append(formatearMoneda(c.getFondoSiguienteDia())).append("\n");
		sb.append("Otros gastos:  -").append(formatearMoneda(c.getGastosTurno())).append("\n");
		sb.append("Efec. esperado:").append(formatearMoneda(c.getEfectivoEsperadoNeto())).append("\n");
		sb.append("Total cuaderno:").append(formatearMoneda(c.getTotalCuaderno())).append("\n");
		sb.append("Dif. Efectivo: ").append(formatearDiferencia(c.getDiferencia())).append("\n");
		if (c.getNotas() != null && !c.getNotas().isBlank()) {
			sb.append("----------------------------------------\n");
			sb.append("Notas: ").append(c.getNotas()).append("\n");
		}
		sb.append("========================================");
		return sb.toString();
	}

	private void cargarTurnosCotejo() {
		LocalDate fecha = vista.getDpFechaCotejo().getValue();
		List<TurnoCorte> turnos = datos.listarTurnosPorFecha(fecha);
		TurnoCorte todos = new TurnoCorte();
		todos.setId(0);
		todos.setCajero("Todos los turnos");
		vista.getCmbTurnoCotejo().getItems().setAll(todos);
		vista.getCmbTurnoCotejo().getItems().addAll(turnos);
		vista.getCmbTurnoCotejo().getSelectionModel().select(0);
	}

	private void cargarCotejo() {
		LocalDate fecha = vista.getDpFechaCotejo().getValue();
		if (fecha == null) {
			fecha = LocalDate.now();
			vista.getDpFechaCotejo().setValue(fecha);
		}
		TurnoCorte sel = vista.getCmbTurnoCotejo().getValue();
		Integer idTurno = (sel == null || sel.getId() <= 0) ? null : sel.getId();

		listaPagosTarjeta.setAll(datos.listarPagosCotejo(fecha, idTurno, "Tarjeta"));
		listaPagosTransfer.setAll(datos.listarPagosCotejo(fecha, idTurno, "Transferencia"));

		double sumTar = listaPagosTarjeta.stream().mapToDouble(PagoCotejo::getMonto).sum();
		double sumTra = listaPagosTransfer.stream().mapToDouble(PagoCotejo::getMonto).sum();

		vista.getLblCotejoTotalTarjeta().setText(String.format("%s (%d)", formatearMoneda(sumTar), listaPagosTarjeta.size()));
		vista.getLblCotejoTotalTransfer().setText(String.format("%s (%d)", formatearMoneda(sumTra), listaPagosTransfer.size()));
		vista.getLblCotejoTotalElectronico().setText(formatearMoneda(sumTar + sumTra));
		compararTicketsFisicos();
	}

	private void compararTicketsFisicos() {
		String tarRaw = vista.getTxtTicketsFisicosTarjeta().getText().trim();
		if (tarRaw.isEmpty()) {
			vista.getLblCotejoMatchTarjeta().setText("Ingresa cantidad para comparar");
		} else {
			int fisicos = parseInt(tarRaw, -1);
			int sistema = listaPagosTarjeta.size();
			if (fisicos < 0) {
				vista.getLblCotejoMatchTarjeta().setText("Número inválido");
			} else if (fisicos == sistema) {
				vista.getLblCotejoMatchTarjeta().setText("Cuadra exacto (" + sistema + " tickets)");
			} else {
				vista.getLblCotejoMatchTarjeta().setText("Diferencia: físicos " + fisicos + " vs sistema " + sistema);
			}
		}

		String traRaw = vista.getTxtTicketsFisicosTransfer().getText().trim();
		if (traRaw.isEmpty()) {
			vista.getLblCotejoMatchTransfer().setText("Ingresa cantidad para comparar");
		} else {
			int fisicos = parseInt(traRaw, -1);
			int sistema = listaPagosTransfer.size();
			if (fisicos < 0) {
				vista.getLblCotejoMatchTransfer().setText("Número inválido");
			} else if (fisicos == sistema) {
				vista.getLblCotejoMatchTransfer().setText("Cuadra exacto (" + sistema + " tickets)");
			} else {
				vista.getLblCotejoMatchTransfer().setText("Diferencia: físicos " + fisicos + " vs sistema " + sistema);
			}
		}
	}

	private String formatearMoneda(double monto) {
		return String.format("$%.2f", monto);
	}

	private String formatearDiferencia(double diff) {
		if (Math.abs(diff) < 0.01) {
			return "Cuadra exacto ($0.00)";
		}
		if (diff < 0) {
			return String.format("Faltó $%.2f", Math.abs(diff));
		}
		return String.format("Sobró $%.2f", diff);
	}

	private String textoCortoFecha(String fecha) {
		if (fecha == null || fecha.isBlank()) {
			return "-";
		}
		return fecha.length() >= 16 ? fecha.substring(0, 16) : fecha;
	}

	private String textoCortoHora(String fecha) {
		if (fecha == null || fecha.length() < 16) {
			return textoSeguro(fecha);
		}
		return fecha.substring(11, 16);
	}

	// ==================== MODULO INVENTARIO (PASO 5) ====================

	private void inicializarModuloInventario() {
		configurarTablasInventario();

		vista.getCmbInvTipoMovimiento().setItems(FXCollections.observableArrayList("ENTRADA", "SALIDA", "AJUSTE"));
		vista.getCmbInvTipoMovimiento().setValue("ENTRADA");
		vista.getCmbInvTipoMovimiento().setOnAction(e -> actualizarAyudaTipoMovimiento());
		actualizarAyudaTipoMovimiento();

		vista.getCmbInvFiltroTipo().setItems(
				FXCollections.observableArrayList("Todos", "ENTRADA", "SALIDA", "AJUSTE", "VENTA", "DEVOLUCION"));
		vista.getCmbInvFiltroTipo().setValue("Todos");

		vista.getTxtInvBuscar().textProperty().addListener((o, a, b) -> cargarInventario());
		vista.getCmbInvCategoria().setOnAction(e -> cargarInventario());
		vista.getChkInvSoloStockBajo().setOnAction(e -> cargarInventario());
		vista.getBtnInvRefrescar().setOnAction(e -> {
			cargarCategoriasInventario();
			cargarInventario();
			cargarMovimientosInventario();
		});

		vista.getTblInvExistencias().getSelectionModel().selectedItemProperty()
				.addListener((obs, oldSel, newSel) -> seleccionarProductoInventario(newSel));

		vista.getBtnInvAplicarMovimiento().setOnAction(e -> aplicarMovimientoInventario());
		vista.getBtnInvActualizarMinimo().setOnAction(e -> actualizarStockMinimoInventario());

		vista.getBtnInvFiltrarMov().setOnAction(e -> cargarMovimientosInventario());
		vista.getBtnInvTodosMov().setOnAction(e -> {
			vista.getDpInvFechaMov().setValue(null);
			vista.getCmbInvFiltroTipo().setValue("Todos");
			vista.getTxtInvFiltroProdMov().clear();
			cargarMovimientosInventario();
		});

		cargarCategoriasInventario();
		cargarInventario();
		cargarMovimientosInventario();
	}

	private void configurarTablasInventario() {
		vista.getColInvSku().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getSku())));
		vista.getColInvNombre()
				.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getNombre())));
		vista.getColInvSubcategoria().setCellValueFactory(c -> {
			Subcategoria sub = mapaSubcategorias.get(c.getValue().getIdSubcategoria());
			return new SimpleStringProperty(sub != null ? sub.getNombre() : "Sin subcategoría");
		});
		vista.getColInvStockActual()
				.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getStockActual()));
		vista.getColInvStockMinimo()
				.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getStockMinimo()));
		vista.getColInvUnidad()
				.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getUnidadMedida())));
		vista.getColInvEstado().setCellValueFactory(c -> new SimpleStringProperty(obtenerEstadoStock(c.getValue())));
		vista.getTblInvExistencias().setItems(listaInventarioExistencias);

		vista.getTblInvExistencias().setRowFactory(tv -> new TableRow<>() {
			@Override
			protected void updateItem(Producto item, boolean empty) {
				super.updateItem(item, empty);
				getStyleClass().removeAll("stock-bajo-row", "stock-agotado-row");
				if (!empty && item != null) {
					if (item.getStockActual() <= 0) {
						getStyleClass().add("stock-agotado-row");
					} else if (item.isStockBajo()) {
						getStyleClass().add("stock-bajo-row");
					}
				}
			}
		});

		vista.getColMovId().setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
		vista.getColMovFecha()
				.setCellValueFactory(c -> new SimpleStringProperty(textoCortoFecha(c.getValue().getFechaMovimiento())));
		vista.getColMovProducto()
				.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getNombreProducto())));
		vista.getColMovTipo()
				.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getTipoMovimiento())));
		vista.getColMovCantidad().setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCantidad()));
		vista.getColMovStockAnt().setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getStockAnterior()));
		vista.getColMovStockNuevo().setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getStockNuevo()));
		vista.getColMovMotivo()
				.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getMotivo())));
		vista.getTblInvMovimientos().setItems(listaMovimientosInventario);
	}

	private void cargarCategoriasInventario() {
		Categoria seleccionActual = vista.getCmbInvCategoria().getValue();
		int idSel = seleccionActual != null ? seleccionActual.getId() : 0;

		ObservableList<Categoria> opciones = FXCollections.observableArrayList();
		opciones.add(new Categoria(0, "Todas las categorías", "", true));
		opciones.addAll(datos.listarCategorias(true));
		vista.getCmbInvCategoria().setItems(opciones);

		Categoria restaurar = opciones.get(0);
		for (Categoria cat : opciones) {
			if (cat.getId() == idSel) {
				restaurar = cat;
				break;
			}
		}
		vista.getCmbInvCategoria().setValue(restaurar);
	}

	private void cargarInventario() {
		List<Producto> activos = datos.listarProductosActivos();
		String filtroTexto = vista.getTxtInvBuscar().getText() == null ? ""
				: vista.getTxtInvBuscar().getText().trim().toLowerCase();
		Categoria catFiltro = vista.getCmbInvCategoria().getValue();
		int idCategoriaFiltro = catFiltro != null ? catFiltro.getId() : 0;
		boolean soloStockBajo = vista.getChkInvSoloStockBajo().isSelected();

		int totalActivos = activos.size();
		int totalStockBajo = 0;
		int totalUnidades = 0;
		StringBuilder nombresAlerta = new StringBuilder();

		listaInventarioExistencias.clear();
		for (Producto p : activos) {
			totalUnidades += Math.max(0, p.getStockActual());
			if (p.isStockBajo()) {
				totalStockBajo++;
				if (totalStockBajo <= 5) {
					if (nombresAlerta.length() > 0) {
						nombresAlerta.append(", ");
					}
					nombresAlerta.append(p.getNombre()).append(" (").append(p.getStockActual()).append("/")
							.append(p.getStockMinimo()).append(")");
				}
			}

			if (soloStockBajo && !p.isStockBajo()) {
				continue;
			}
			if (idCategoriaFiltro > 0) {
				Subcategoria sub = mapaSubcategorias.get(p.getIdSubcategoria());
				if (sub == null || sub.getIdCategoria() != idCategoriaFiltro) {
					continue;
				}
			}
			if (!filtroTexto.isEmpty()) {
				String nombre = textoSeguro(p.getNombre()).toLowerCase();
				String sku = textoSeguro(p.getSku()).toLowerCase();
				if (!nombre.contains(filtroTexto) && !sku.contains(filtroTexto)) {
					continue;
				}
			}
			listaInventarioExistencias.add(p);
		}

		vista.getLblInvTotalProductos().setText(String.valueOf(totalActivos));
		vista.getLblInvTotalStockBajo().setText(String.valueOf(totalStockBajo));
		vista.getLblInvTotalUnidades().setText(String.valueOf(totalUnidades));

		vista.getLblInvAlertaStockBajo().getStyleClass().removeAll("warning-banner", "ok-banner");
		if (totalStockBajo > 0) {
			String sufijo = totalStockBajo > 5 ? " y " + (totalStockBajo - 5) + " más." : ".";
			vista.getLblInvAlertaStockBajo().setText("ALERTA DE INVENTARIO BAJO: " + totalStockBajo
					+ " producto(s) en mínimo o agotados: " + nombresAlerta + sufijo);
			vista.getLblInvAlertaStockBajo().getStyleClass().add("warning-banner");
		} else {
			vista.getLblInvAlertaStockBajo()
					.setText("Inventario saludable: todos los productos activos están por encima de su stock mínimo.");
			vista.getLblInvAlertaStockBajo().getStyleClass().add("ok-banner");
		}

		if (productoInventarioSeleccionado != null) {
			Producto actualizado = datos.buscarPorId(productoInventarioSeleccionado.getId());
			seleccionarProductoInventario(actualizado);
		}
	}

	private void seleccionarProductoInventario(Producto p) {
		productoInventarioSeleccionado = p;
		if (p == null) {
			vista.getLblInvProdSeleccionado().setText("Selecciona un producto de la tabla");
			vista.getLblInvStockInfo().setText("Stock actual: — | Mínimo: —");
			vista.getTxtInvNuevoStockMinimo().clear();
			return;
		}
		vista.getLblInvProdSeleccionado().setText(p.getNombre() + " (" + textoSeguro(p.getSku()) + ")");
		vista.getLblInvStockInfo().setText("Stock actual: " + p.getStockActual() + " " + textoSeguro(p.getUnidadMedida())
				+ " | Mínimo: " + p.getStockMinimo() + " | Estado: " + obtenerEstadoStock(p));
		vista.getTxtInvNuevoStockMinimo().setText(String.valueOf(p.getStockMinimo()));
	}

	private void actualizarAyudaTipoMovimiento() {
		String tipo = vista.getCmbInvTipoMovimiento().getValue();
		if ("SALIDA".equals(tipo)) {
			vista.getLblInvTipoAyuda().setText("SALIDA resta unidades al stock actual (no permite stock negativo).");
		} else if ("AJUSTE".equals(tipo)) {
			vista.getLblInvTipoAyuda().setText("AJUSTE fija el stock actual exactamente al nuevo valor indicado.");
		} else {
			vista.getLblInvTipoAyuda().setText("ENTRADA suma unidades al stock actual.");
		}
	}

	private void aplicarMovimientoInventario() {
		if (productoInventarioSeleccionado == null) {
			mostrarAlerta(Alert.AlertType.WARNING, "Producto requerido",
					"Selecciona un producto de la tabla de existencias.");
			return;
		}
		String tipo = vista.getCmbInvTipoMovimiento().getValue();
		int cantidad = parseInt(vista.getTxtInvCantidad().getText(), -1);
		if ("AJUSTE".equals(tipo)) {
			if (cantidad < 0) {
				mostrarAlerta(Alert.AlertType.WARNING, "Cantidad inválida",
						"Ingresa un nuevo stock válido mayor o igual a 0.");
				return;
			}
		} else if (cantidad <= 0) {
			mostrarAlerta(Alert.AlertType.WARNING, "Cantidad inválida",
					"Ingresa una cantidad entera mayor a 0.");
			return;
		}

		if ("SALIDA".equals(tipo) && cantidad > productoInventarioSeleccionado.getStockActual()) {
			mostrarAlerta(Alert.AlertType.WARNING, "Stock insuficiente",
					"La salida (" + cantidad + ") supera el stock actual ("
							+ productoInventarioSeleccionado.getStockActual() + ").");
			return;
		}

		String motivo = vista.getTxtInvMotivo().getText();
		boolean ok = datos.registrarMovimientoInventario(productoInventarioSeleccionado.getId(), tipo, cantidad, motivo);
		if (!ok) {
			mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo registrar el movimiento en Access.");
			return;
		}

		vista.getTxtInvCantidad().clear();
		vista.getTxtInvMotivo().clear();
		cargarInventario();
		cargarMovimientosInventario();
		aplicarFiltroProductos();
		mostrarAlerta(Alert.AlertType.INFORMATION, "Movimiento registrado",
				"Se aplicó " + tipo + " correctamente al inventario.");
	}

	private void actualizarStockMinimoInventario() {
		if (productoInventarioSeleccionado == null) {
			mostrarAlerta(Alert.AlertType.WARNING, "Producto requerido",
					"Selecciona un producto de la tabla para actualizar su stock mínimo.");
			return;
		}
		int nuevoMinimo = parseInt(vista.getTxtInvNuevoStockMinimo().getText(), -1);
		if (nuevoMinimo < 0) {
			mostrarAlerta(Alert.AlertType.WARNING, "Dato inválido",
					"Ingresa un stock mínimo válido mayor o igual a 0.");
			return;
		}
		if (!datos.actualizarStockMinimo(productoInventarioSeleccionado.getId(), nuevoMinimo)) {
			mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo actualizar el stock mínimo.");
			return;
		}
		cargarInventario();
		aplicarFiltroProductos();
		mostrarAlerta(Alert.AlertType.INFORMATION, "Stock mínimo actualizado",
				"Stock mínimo actualizado a " + nuevoMinimo + " para " + productoInventarioSeleccionado.getNombre() + ".");
	}

	private void cargarMovimientosInventario() {
		LocalDate fecha = vista.getDpInvFechaMov().getValue();
		String tipo = vista.getCmbInvFiltroTipo().getValue();
		String textoProd = vista.getTxtInvFiltroProdMov().getText();
		listaMovimientosInventario.setAll(datos.listarMovimientosInventario(fecha, tipo, textoProd));
	}

	private String obtenerEstadoStock(Producto p) {
		if (p == null) {
			return "";
		}
		if (p.getStockActual() <= 0) {
			return "AGOTADO";
		}
		return p.isStockBajo() ? "STOCK BAJO" : "OK";
	}

	// ==================== UTILIDADES ====================

	private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
		Alert alerta = new Alert(tipo);
		alerta.setTitle(titulo);
		alerta.setHeaderText(null);
		alerta.setContentText(mensaje);
		alerta.showAndWait();
	}

	private String textoSeguro(String val) {
		return val == null ? "" : val;
	}

	private int parseInt(String val, int defecto) {
		try {
			return Integer.parseInt(val.trim());
		} catch (Exception e) {
			return defecto;
		}
	}

	private double parseDouble(String val, double defecto) {
		try {
			return Double.parseDouble(val.trim());
		} catch (Exception e) {
			return defecto;
		}
	}
}
