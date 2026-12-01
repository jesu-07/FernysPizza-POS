package application.Controlador;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import application.Modelo.Categoria;
import application.Modelo.ExtraCatalogo;
import application.Modelo.MDatos;
import application.Modelo.Producto;
import application.Modelo.ProductoTamano;
import application.Modelo.Repartidor;
import application.Modelo.Subcategoria;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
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

	public CPrincipal(CVista vista, MDatos datos) {
		this.vista = vista;
		this.datos = datos;
		inicializarNavegacion();
		actualizarEstadoInicial();
		inicializarModuloProductos();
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
		for (int i = 0; i < paneles.length; i++) {
			boolean activo = (i == indiceActivo);
			paneles[i].setVisible(activo);
			paneles[i].setManaged(activo);
			botonesNav[i].getStyleClass().removeAll("nav-btn", "nav-btn-active");
			botonesNav[i].getStyleClass().add(activo ? "nav-btn-active" : "nav-btn");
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
