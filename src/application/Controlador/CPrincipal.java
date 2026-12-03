package application.Controlador;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.swing.SwingUtilities;

import application.Modelo.Categoria;
import application.Modelo.Cliente;
import application.Modelo.DetalleDevolucion;
import application.Modelo.DetalleVenta;
import application.Modelo.Devolucion;
import application.Modelo.ExtraCatalogo;
import application.Modelo.GeneradorReportes;
import application.Modelo.Insumo;
import application.Modelo.MDatos;
import application.Modelo.MovimientoInsumo;
import application.Modelo.MovimientoInventario;
import application.Modelo.PagoCotejo;
import application.Modelo.PagoVenta;
import application.Modelo.Producto;
import application.Modelo.ProductoTamano;
import application.Modelo.RecetaInsumo;
import application.Modelo.Repartidor;
import application.Modelo.ReporteBase;
import application.Modelo.ReporteDevoluciones;
import application.Modelo.ReporteInventario;
import application.Modelo.ReporteVentas;
import application.Modelo.ServicioIA;
import application.Modelo.Subcategoria;
import application.Modelo.TurnoCorte;
import application.Modelo.Venta;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Separator;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableRow;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.util.Duration;
import javafx.util.StringConverter;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;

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

	private final ObservableList<Insumo> listaInsumosExistencias = FXCollections.observableArrayList();
	private final ObservableList<Producto> listaInventarioExistencias = FXCollections.observableArrayList();
	private final ObservableList<MovimientoInventario> listaMovimientosInventario = FXCollections.observableArrayList();
	private final ObservableList<RecetaInsumo> listaRecetasProducto = FXCollections.observableArrayList();
	private Insumo insumoSeleccionado;
	private Producto productoInventarioSeleccionado;
	private RecetaInsumo recetaSeleccionada;

	private final ObservableList<DetalleVenta> listaCarrito = FXCollections.observableArrayList();
	private final ObservableList<Venta> listaHistorialVentas = FXCollections.observableArrayList();
	private final Map<String, Image> cacheImagenesPos = new HashMap<>();
	private boolean cargandoCategoriasPos = false;
	private String canalVentaActual = "Domicilio";
	private double posSubtotal = 0.0;
	private double posDescuento = 0.0;
	private double posIva = 0.0;
	private double posTotal = 0.0;

	private final ServicioIA servicioIA = new ServicioIA();
	private final ObservableList<Venta> listaDevVentas = FXCollections.observableArrayList();
	private final ObservableList<DetalleDevolucion> listaDevLineas = FXCollections.observableArrayList();
	private final ObservableList<Devolucion> listaDevolucionesHist = FXCollections.observableArrayList();
	private Image avatarAsistenteIA;
	private Venta ventaParaDevolucion;
	private DetalleDevolucion lineaDevSeleccionada;
	private Devolucion devolucionSeleccionada;

	private final GeneradorReportes generadorReportes = new GeneradorReportes();
	private final ObservableList<ReporteBase> catalogoReportes = FXCollections.observableArrayList();
	private JasperPrint jasperPrintActual;
	private final List<Image> paginasReporteActual = new ArrayList<>();
	private int indicePaginaReporte = 0;
	private float zoomReporte = 1.15f;

	public CPrincipal(CVista vista, MDatos datos) {
		this.vista = vista;
		this.datos = datos;
		inicializarNavegacion();
		actualizarEstadoInicial();
		inicializarModuloProductos();
		inicializarModuloInventario();
		inicializarModuloVentas();
		inicializarModuloTurnosYCortes();
		inicializarModuloCotejo();
		inicializarModuloDevoluciones();
		inicializarModuloReportes();
		inicializarModuloIA();
		sincronizarEstadoTurno();
		verificarOllamaAlIniciar();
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
		if (indiceActivo == 1) {
			activarCanalVenta("Domicilio");
		} else if (indiceActivo == 2) {
			activarCanalVenta("Local");
		} else if (indiceActivo == 3) {
			cargarTurnosCotejo();
			cargarCotejo();
		} else if (indiceActivo == 4) {
			cargarVentasParaDevolucion();
			cargarHistorialDevoluciones();
		} else if (indiceActivo == 6) {
			cargarInsumos();
			cargarCategoriasInventario();
			cargarInventario();
			cargarMovimientosInventario();
			cargarProductosConReceta();
		} else if (indiceActivo == 7) {
			sincronizarEstadoTurno();
			cargarHistorialCortes();
		} else if (indiceActivo == 8) {
			cargarFiltrosReportes();
		} else if (indiceActivo == 9) {
			actualizarBadgeEstadoIA();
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

	// ==================== MODULO PRODUCTOS ====================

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
		if (c.getTotalDevoluciones() > 0) {
			sb.append("Devoluciones:  -").append(formatearMoneda(c.getTotalDevoluciones())).append("\n");
		}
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

	// ==================== MODULO INVENTARIO ====================

	private void inicializarModuloInventario() {
		configurarTablaInsumos();
		configurarTablasInventario();
		configurarTablaRecetas();

		vista.getCmbInsCategoria().setItems(FXCollections.observableArrayList("Todos", "Ingrediente Pizza",
				"Base Boneless", "Salsa Boneless"));
		vista.getCmbInsCategoria().setValue("Todos");
		vista.getCmbInsTipoMovimiento().setItems(FXCollections.observableArrayList("ENTRADA", "SALIDA", "AJUSTE"));
		vista.getCmbInsTipoMovimiento().setValue("ENTRADA");
		vista.getCmbInsTipoMovimiento().setOnAction(e -> actualizarAyudaTipoInsumo());
		actualizarAyudaTipoInsumo();

		vista.getCmbInsUnidadEntrada().setItems(FXCollections.observableArrayList("g / ml / orden", "kg / L"));
		vista.getCmbInsUnidadEntrada().setValue("g / ml / orden");

		vista.getTxtInsBuscar().textProperty().addListener((o, a, b) -> cargarInsumos());
		vista.getCmbInsCategoria().setOnAction(e -> cargarInsumos());
		vista.getChkInsSoloStockBajo().setOnAction(e -> cargarInsumos());
		vista.getBtnInsRefrescar().setOnAction(e -> {
			cargarInsumos();
			cargarInventario();
			cargarMovimientosInventario();
		});
		vista.getTblInsExistencias().getSelectionModel().selectedItemProperty()
				.addListener((obs, oldSel, newSel) -> seleccionarInsumo(newSel));
		vista.getBtnInsAplicarMovimiento().setOnAction(e -> aplicarMovimientoInsumo());
		vista.getBtnInsActualizarMinimo().setOnAction(e -> actualizarStockMinimoInsumo());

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
			cargarInsumos();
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

		vista.getCmbRecProducto().setConverter(new javafx.util.StringConverter<>() {
			@Override
			public String toString(Producto p) {
				return p == null ? "" : p.getNombre() + " (" + textoSeguro(p.getSku()) + ")";
			}

			@Override
			public Producto fromString(String s) {
				return null;
			}
		});
		vista.getCmbRecProducto().setOnAction(e -> cargarRecetaProductoSeleccionado());
		vista.getBtnRecRefrescar().setOnAction(e -> cargarProductosConReceta());
		vista.getTblRecetas().getSelectionModel().selectedItemProperty()
				.addListener((obs, oldSel, newSel) -> seleccionarReceta(newSel));
		vista.getBtnRecGuardar().setOnAction(e -> guardarMedidasReceta());

		cargarInsumos();
		cargarCategoriasInventario();
		cargarInventario();
		cargarMovimientosInventario();
		cargarProductosConReceta();
	}

	private void configurarTablaInsumos() {
		vista.getColInsSku().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getSku())));
		vista.getColInsNombre().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getNombre())));
		vista.getColInsCategoria()
				.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getCategoriaInsumo())));
		vista.getColInsStock()
				.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().formatearStockPresentacion()));
		vista.getColInsMinimo()
				.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().formatearMinimoPresentacion()));
		vista.getColInsEstado().setCellValueFactory(c -> new SimpleStringProperty(obtenerEstadoInsumo(c.getValue())));
		vista.getTblInsExistencias().setItems(listaInsumosExistencias);

		vista.getTblInsExistencias().setRowFactory(tv -> new TableRow<>() {
			@Override
			protected void updateItem(Insumo item, boolean empty) {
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
	}

	private void cargarInsumos() {
		List<Insumo> activos = datos.listarInsumos(true);
		String filtroTexto = vista.getTxtInsBuscar().getText() == null ? ""
				: vista.getTxtInsBuscar().getText().trim().toLowerCase();
		String catFiltro = vista.getCmbInsCategoria().getValue();
		boolean soloStockBajo = vista.getChkInsSoloStockBajo().isSelected();

		listaInsumosExistencias.clear();
		for (Insumo ins : activos) {
			if (soloStockBajo && !ins.isStockBajo()) {
				continue;
			}
			if (catFiltro != null && !"Todos".equalsIgnoreCase(catFiltro)
					&& !catFiltro.equalsIgnoreCase(ins.getCategoriaInsumo())) {
				continue;
			}
			if (!filtroTexto.isEmpty()) {
				String nombre = textoSeguro(ins.getNombre()).toLowerCase();
				String sku = textoSeguro(ins.getSku()).toLowerCase();
				if (!nombre.contains(filtroTexto) && !sku.contains(filtroTexto)) {
					continue;
				}
			}
			listaInsumosExistencias.add(ins);
		}

		if (insumoSeleccionado != null) {
			seleccionarInsumo(datos.buscarInsumoPorId(insumoSeleccionado.getId()));
		}
		actualizarIndicadoresInventario();
	}

	private void seleccionarInsumo(Insumo ins) {
		insumoSeleccionado = ins;
		if (ins == null) {
			vista.getLblInsSeleccionado().setText("Selecciona un insumo de la tabla");
			vista.getLblInsStockInfo().setText("Stock actual: — | Mínimo: —");
			vista.getTxtInsNuevoStockMinimo().clear();
			vista.getCmbInsUnidadEntrada().setItems(FXCollections.observableArrayList("g / ml / orden", "kg / L"));
			vista.getCmbInsUnidadEntrada().setValue("g / ml / orden");
			return;
		}
		vista.getLblInsSeleccionado().setText(ins.getNombre() + " (" + textoSeguro(ins.getSku()) + ")");
		vista.getLblInsStockInfo().setText("Stock: " + ins.formatearStockPresentacion() + " | Mínimo: "
				+ ins.formatearMinimoPresentacion() + " | Estado: " + obtenerEstadoInsumo(ins));
		vista.getTxtInsNuevoStockMinimo().setText(String.valueOf(ins.getStockMinimo()));
		if (ins.getFactorConversion() > 1) {
			vista.getCmbInsUnidadEntrada().setItems(
					FXCollections.observableArrayList(ins.getUnidadBase(), ins.getUnidadPresentacion()));
			vista.getCmbInsUnidadEntrada().setValue(ins.getUnidadPresentacion());
		} else {
			vista.getCmbInsUnidadEntrada().setItems(FXCollections.observableArrayList(ins.getUnidadBase()));
			vista.getCmbInsUnidadEntrada().setValue(ins.getUnidadBase());
		}
	}

	private void actualizarAyudaTipoInsumo() {
		String tipo = vista.getCmbInsTipoMovimiento().getValue();
		if ("SALIDA".equals(tipo)) {
			vista.getLblInsTipoAyuda().setText("SALIDA descuenta cantidad del stock actual (sin permitir negativos).");
		} else if ("AJUSTE".equals(tipo)) {
			vista.getLblInsTipoAyuda().setText("AJUSTE fija el stock actual exactamente al nuevo valor capturado.");
		} else {
			vista.getLblInsTipoAyuda().setText("ENTRADA suma cantidad al stock actual (en g/ml/orden o kg/L).");
		}
	}

	private void aplicarMovimientoInsumo() {
		if (insumoSeleccionado == null) {
			mostrarAlerta(Alert.AlertType.WARNING, "Insumo requerido",
					"Selecciona un ingrediente o insumo de la tabla.");
			return;
		}
		String tipo = vista.getCmbInsTipoMovimiento().getValue();
		double valor = parseDouble(vista.getTxtInsCantidad().getText(), -1.0);
		if ("AJUSTE".equals(tipo)) {
			if (valor < 0.0) {
				mostrarAlerta(Alert.AlertType.WARNING, "Cantidad inválida",
						"Ingresa un nuevo stock válido mayor o igual a 0.");
				return;
			}
		} else if (valor <= 0.0) {
			mostrarAlerta(Alert.AlertType.WARNING, "Cantidad inválida", "Ingresa una cantidad mayor a 0.");
			return;
		}

		String unidadSel = vista.getCmbInsUnidadEntrada().getValue();
		boolean usaPresentacion = insumoSeleccionado.getFactorConversion() > 1
				&& (insumoSeleccionado.getUnidadPresentacion().equalsIgnoreCase(unidadSel)
						|| "kg / L".equals(unidadSel));
		int cantidadBase = usaPresentacion
				? (int) Math.round(valor * insumoSeleccionado.getFactorConversion())
				: (int) Math.round(valor);

		if (!"AJUSTE".equals(tipo) && cantidadBase <= 0) {
			mostrarAlerta(Alert.AlertType.WARNING, "Cantidad inválida",
					"La cantidad convertida debe ser al menos 1 " + insumoSeleccionado.getUnidadBase() + ".");
			return;
		}
		if ("SALIDA".equals(tipo) && cantidadBase > insumoSeleccionado.getStockActual()) {
			mostrarAlerta(Alert.AlertType.WARNING, "Stock insuficiente",
					"La salida (" + insumoSeleccionado.formatearCantidad(cantidadBase) + ") supera el stock actual ("
							+ insumoSeleccionado.formatearStockPresentacion() + ").");
			return;
		}

		String motivo = vista.getTxtInsMotivo().getText();
		if (!datos.registrarMovimientoInsumo(insumoSeleccionado.getId(), tipo, cantidadBase, motivo)) {
			mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo registrar el movimiento del insumo en Access.");
			return;
		}

		vista.getTxtInsCantidad().clear();
		vista.getTxtInsMotivo().clear();
		cargarInsumos();
		cargarMovimientosInventario();
		cargarCatalogoPos();
		aplicarFiltroProductos();
		mostrarAlerta(Alert.AlertType.INFORMATION, "Movimiento registrado",
				"Se aplicó " + tipo + " correctamente al insumo " + insumoSeleccionado.getNombre() + ".");
	}

	private void actualizarStockMinimoInsumo() {
		if (insumoSeleccionado == null) {
			mostrarAlerta(Alert.AlertType.WARNING, "Insumo requerido",
					"Selecciona un insumo de la tabla para actualizar su stock mínimo.");
			return;
		}
		int nuevoMinimo = parseInt(vista.getTxtInsNuevoStockMinimo().getText(), -1);
		if (nuevoMinimo < 0) {
			mostrarAlerta(Alert.AlertType.WARNING, "Dato inválido",
					"Ingresa un stock mínimo válido en " + insumoSeleccionado.getUnidadBase() + " (>= 0).");
			return;
		}
		if (!datos.actualizarStockMinimoInsumo(insumoSeleccionado.getId(), nuevoMinimo)) {
			mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo actualizar el stock mínimo del insumo.");
			return;
		}
		cargarInsumos();
		mostrarAlerta(Alert.AlertType.INFORMATION, "Stock mínimo actualizado", "Stock mínimo actualizado a "
				+ insumoSeleccionado.formatearCantidad(nuevoMinimo) + " para " + insumoSeleccionado.getNombre() + ".");
	}

	private String obtenerEstadoInsumo(Insumo ins) {
		if (ins == null) {
			return "";
		}
		if (ins.getStockActual() <= 0) {
			return "AGOTADO";
		}
		return ins.isStockBajo() ? "STOCK BAJO" : "OK";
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
		List<Producto> activos = datos.listarProductosDirectosActivos();
		String filtroTexto = vista.getTxtInvBuscar().getText() == null ? ""
				: vista.getTxtInvBuscar().getText().trim().toLowerCase();
		Categoria catFiltro = vista.getCmbInvCategoria().getValue();
		int idCategoriaFiltro = catFiltro != null ? catFiltro.getId() : 0;
		boolean soloStockBajo = vista.getChkInvSoloStockBajo().isSelected();

		listaInventarioExistencias.clear();
		for (Producto p : activos) {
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

		if (productoInventarioSeleccionado != null) {
			Producto actualizado = datos.buscarPorId(productoInventarioSeleccionado.getId());
			seleccionarProductoInventario(actualizado);
		}
		actualizarIndicadoresInventario();
	}

	private void actualizarIndicadoresInventario() {
		List<Insumo> insumosActivos = datos.listarInsumos(true);
		List<Producto> directosActivos = datos.listarProductosDirectosActivos();

		int totalActivos = insumosActivos.size() + directosActivos.size();
		int totalStockBajo = 0;
		int totalUnidades = 0;
		StringBuilder nombresAlerta = new StringBuilder();

		for (Insumo ins : insumosActivos) {
			if (ins.isStockBajo()) {
				totalStockBajo++;
				if (totalStockBajo <= 5) {
					if (nombresAlerta.length() > 0) {
						nombresAlerta.append(", ");
					}
					nombresAlerta.append(ins.getNombre()).append(" (").append(ins.formatearStockPresentacion())
							.append(")");
				}
			}
		}

		for (Producto p : directosActivos) {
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
		}

		vista.getLblInvTotalProductos().setText(String.valueOf(totalActivos));
		vista.getLblInvTotalStockBajo().setText(String.valueOf(totalStockBajo));
		vista.getLblInvTotalUnidades().setText(String.valueOf(totalUnidades));

		vista.getLblInvAlertaStockBajo().getStyleClass().removeAll("warning-banner", "ok-banner");
		if (totalStockBajo > 0) {
			String sufijo = totalStockBajo > 5 ? " y " + (totalStockBajo - 5) + " más." : ".";
			vista.getLblInvAlertaStockBajo().setText("ALERTA DE INVENTARIO BAJO: " + totalStockBajo
					+ " insumo(s)/producto(s) en mínimo o agotados: " + nombresAlerta + sufijo);
			vista.getLblInvAlertaStockBajo().getStyleClass().add("warning-banner");
		} else {
			vista.getLblInvAlertaStockBajo()
					.setText("Inventario saludable: todos los insumos y productos directos están sobre su mínimo.");
			vista.getLblInvAlertaStockBajo().getStyleClass().add("ok-banner");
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
		List<MovimientoInventario> combinados = new ArrayList<>();
		for (MovimientoInsumo m : datos.listarMovimientosInsumos(fecha, tipo, textoProd)) {
			combinados.add(new MovimientoInventario(m.getId(), m.getIdInsumo(),
					"[Insumo] " + m.getNombreInsumo() + " (" + m.getUnidadBase() + ")", m.getIdUsuario(),
					m.getTipoMovimiento(), m.getCantidad(), m.getStockAnterior(), m.getStockNuevo(), m.getMotivo(),
					m.getFechaMovimiento()));
		}
		combinados.addAll(datos.listarMovimientosInventario(fecha, tipo, textoProd));
		combinados.sort((a, b) -> textoSeguro(b.getFechaMovimiento()).compareTo(textoSeguro(a.getFechaMovimiento())));
		listaMovimientosInventario.setAll(combinados);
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

	private void configurarTablaRecetas() {
		vista.getColRecInsumo()
				.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getNombreInsumo())));
		vista.getColRecUnidad()
				.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getUnidadBase())));
		vista.getColRecGrande().setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCantidadGrande()));
		vista.getColRecFamiliar()
				.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCantidadFamiliar()));
		vista.getColRecJumbo().setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCantidadJumbo()));
		vista.getColRecUnica().setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCantidadUnica()));
		vista.getColRecRol().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getTipoRol())));
		vista.getTblRecetas().setItems(listaRecetasProducto);
	}

	private void cargarProductosConReceta() {
		Producto sel = vista.getCmbRecProducto().getValue();
		int idSel = sel != null ? sel.getId() : 0;
		List<Producto> lista = datos.listarProductosConReceta();
		vista.getCmbRecProducto().setItems(FXCollections.observableArrayList(lista));
		if (!lista.isEmpty()) {
			Producto restaurar = lista.get(0);
			for (Producto p : lista) {
				if (p.getId() == idSel) {
					restaurar = p;
					break;
				}
			}
			vista.getCmbRecProducto().setValue(restaurar);
			cargarRecetaProductoSeleccionado();
		} else {
			listaRecetasProducto.clear();
			seleccionarReceta(null);
		}
	}

	private void cargarRecetaProductoSeleccionado() {
		Producto sel = vista.getCmbRecProducto().getValue();
		if (sel == null) {
			listaRecetasProducto.clear();
			vista.getLblRecResumen().setText("Selecciona un producto para ver sus ingredientes.");
			seleccionarReceta(null);
			return;
		}
		List<RecetaInsumo> filas = datos.listarRecetasPorProducto(sel.getId());
		listaRecetasProducto.setAll(filas);
		vista.getLblRecResumen().setText(
				filas.size() + " ingrediente(s)/insumo(s) | Disp. estimada actual: " + sel.getStockActual());
		if (!filas.isEmpty()) {
			vista.getTblRecetas().getSelectionModel().select(0);
		} else {
			seleccionarReceta(null);
		}
	}

	private void seleccionarReceta(RecetaInsumo rec) {
		recetaSeleccionada = rec;
		if (rec == null) {
			vista.getLblRecInsumoSel().setText("Selecciona un ingrediente de la tabla");
			vista.getTxtRecGrande().clear();
			vista.getTxtRecFamiliar().clear();
			vista.getTxtRecJumbo().clear();
			vista.getTxtRecUnica().clear();
			return;
		}
		vista.getLblRecInsumoSel()
				.setText(rec.getNombreInsumo() + " (" + textoSeguro(rec.getUnidadBase()) + ")");
		vista.getTxtRecGrande().setText(String.valueOf(rec.getCantidadGrande()));
		vista.getTxtRecFamiliar().setText(String.valueOf(rec.getCantidadFamiliar()));
		vista.getTxtRecJumbo().setText(String.valueOf(rec.getCantidadJumbo()));
		vista.getTxtRecUnica().setText(String.valueOf(rec.getCantidadUnica()));
	}

	private void guardarMedidasReceta() {
		if (recetaSeleccionada == null) {
			mostrarAlerta(Alert.AlertType.WARNING, "Ingrediente requerido",
					"Selecciona un ingrediente de la tabla de recetas.");
			return;
		}
		int g = parseInt(vista.getTxtRecGrande().getText(), -1);
		int f = parseInt(vista.getTxtRecFamiliar().getText(), -1);
		int j = parseInt(vista.getTxtRecJumbo().getText(), -1);
		int u = parseInt(vista.getTxtRecUnica().getText(), -1);
		if (g < 0 || f < 0 || j < 0 || u < 0) {
			mostrarAlerta(Alert.AlertType.WARNING, "Dato inválido",
					"Todas las cantidades deben ser números enteros mayores o iguales a 0.");
			return;
		}
		if (!datos.actualizarCantidadesReceta(recetaSeleccionada.getId(), g, f, j, u)) {
			mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo guardar la receta en Access.");
			return;
		}
		cargarProductosConReceta();
		cargarCatalogoPos();
		cargarInsumos();
		mostrarAlerta(Alert.AlertType.INFORMATION, "Receta actualizada",
				"Se guardaron las medidas para " + recetaSeleccionada.getNombreInsumo() + ".");
	}

	// ==================== MODULO VENTAS ====================

	private void inicializarModuloVentas() {
		vista.getCmbLocModalidad().setItems(FXCollections.observableArrayList("Comiendo aquí", "Para llevar"));
		vista.getCmbLocModalidad().setValue("Comiendo aquí");

		vista.getColCarProducto()
				.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getNombreProducto())));
		vista.getColCarTamano().setCellValueFactory(c -> new SimpleStringProperty(formatearDetalleLinea(c.getValue())));
		vista.getColCarCant().setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCantidad()));
		vista.getColCarSubtotal()
				.setCellValueFactory(c -> new SimpleStringProperty(formatearMoneda(c.getValue().getSubtotalLinea())));
		vista.getTblPosCarrito().setItems(listaCarrito);

		vista.getColVenFolio().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getFolio())));
		vista.getColVenFecha()
				.setCellValueFactory(c -> new SimpleStringProperty(textoCortoFecha(c.getValue().getFechaVenta())));
		vista.getColVenCanal()
				.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getCanalVenta())));
		vista.getColVenCliente()
				.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getNombreClientePedido())));
		vista.getColVenMetodo()
				.setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getMetodoPago())));
		vista.getColVenTotal()
				.setCellValueFactory(c -> new SimpleStringProperty(formatearMoneda(c.getValue().getTotal())));
		vista.getColVenEstado().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getEstado())));
		vista.getTblVentasHistorial().setItems(listaHistorialVentas);

		vista.getTxtDomTelefono().textProperty().addListener((o, a, b) -> autocompletarClientePorTelefono(b));
		vista.getBtnDomBuscarCliente().setOnAction(e -> buscarClienteManual());

		vista.getTxtPosBuscar().textProperty().addListener((o, a, b) -> cargarCatalogoPos());
		vista.getCmbPosCategoria().setOnAction(e -> {
			if (!cargandoCategoriasPos) {
				cargarCatalogoPos();
			}
		});
		vista.getBtnPosLimpiarFiltro().setOnAction(e -> {
			vista.getTxtPosBuscar().clear();
			if (!vista.getCmbPosCategoria().getItems().isEmpty()) {
				vista.getCmbPosCategoria().setValue(vista.getCmbPosCategoria().getItems().get(0));
			}
			cargarCatalogoPos();
		});

		vista.getBtnCarMas().setOnAction(e -> ajustarCantidadCarrito(1));
		vista.getBtnCarMenos().setOnAction(e -> ajustarCantidadCarrito(-1));
		vista.getBtnCarQuitar().setOnAction(e -> quitarLineaCarrito());
		vista.getBtnCarVaciar().setOnAction(e -> {
			listaCarrito.clear();
			recalcularTotalesPos();
			cargarCatalogoPos();
		});

		vista.getTxtPosDescuento().textProperty().addListener((o, a, b) -> recalcularTotalesPos());
		vista.getChkPosAplicarIva().setOnAction(e -> recalcularTotalesPos());
		vista.getTxtPosPagoEfectivo().textProperty().addListener((o, a, b) -> actualizarCambioPos());
		vista.getTxtPosPagoTarjeta().textProperty().addListener((o, a, b) -> actualizarCambioPos());
		vista.getTxtPosPagoTransfer().textProperty().addListener((o, a, b) -> actualizarCambioPos());
		vista.getBtnPosConfirmarVenta().setOnAction(e -> confirmarVentaPos());

		vista.getDpVenFecha().setValue(LocalDate.now());
		vista.getBtnVenHoy().setOnAction(e -> {
			vista.getDpVenFecha().setValue(LocalDate.now());
			cargarHistorialVentas();
		});
		vista.getBtnVenFiltrar().setOnAction(e -> cargarHistorialVentas());
		vista.getBtnVenVerTicket().setOnAction(e -> verTicketVentaSeleccionada());
		vista.getBtnVenCancelar().setOnAction(e -> cancelarVentaSeleccionada());

		cargarRepartidoresDomicilio();
		cargarCategoriasPos();
		cargarCatalogoPos();
		recalcularTotalesPos();
	}

	private void activarCanalVenta(String canal) {
		canalVentaActual = canal;
		VBox destino = "Domicilio".equals(canal) ? vista.getBoxDomicilioWorkspace() : vista.getBoxLocalWorkspace();
		if (!destino.getChildren().contains(vista.getTabPaneVentas())) {
			vista.getBoxDomicilioWorkspace().getChildren().remove(vista.getTabPaneVentas());
			vista.getBoxLocalWorkspace().getChildren().remove(vista.getTabPaneVentas());
			destino.getChildren().add(vista.getTabPaneVentas());
		}
		if ("Domicilio".equals(canal)) {
			cargarRepartidoresDomicilio();
		}
		cargarCategoriasPos();
		cargarCatalogoPos();
		cargarHistorialVentas();
	}

	private void cargarRepartidoresDomicilio() {
		Repartidor sel = vista.getCmbDomRepartidor().getValue();
		List<Repartidor> activos = datos.listarRepartidores(true);
		vista.getCmbDomRepartidor().setItems(FXCollections.observableArrayList(activos));
		if (sel != null) {
			for (Repartidor r : activos) {
				if (r.getId() == sel.getId()) {
					vista.getCmbDomRepartidor().setValue(r);
					break;
				}
			}
		} else if (!activos.isEmpty()) {
			vista.getCmbDomRepartidor().setValue(activos.get(0));
		}
	}

	private void autocompletarClientePorTelefono(String telefono) {
		String limpio = telefono == null ? "" : telefono.trim();
		if (limpio.length() < 4) {
			vista.getLblDomClienteSugerencia().setText("Ingresa un teléfono para autocompletar clientes frecuentes.");
			return;
		}
		Cliente exacto = datos.buscarClientePorTelefono(limpio);
		if (exacto != null) {
			vista.getTxtDomNombre().setText(textoSeguro(exacto.getNombre()));
			vista.getTxtDomDireccion().setText(textoSeguro(exacto.getDireccion()));
			vista.getLblDomClienteSugerencia()
					.setText("Cliente frecuente encontrado: " + textoSeguro(exacto.getNombre()));
			return;
		}
		List<Cliente> sugerencias = datos.buscarClientesPorPrefijo(limpio);
		if (!sugerencias.isEmpty()) {
			Cliente primero = sugerencias.get(0);
			vista.getLblDomClienteSugerencia().setText(
					"Sugerencia: " + primero.getTelefono() + " - " + primero.getNombre() + " (pulsa Buscar para usar)");
		} else {
			vista.getLblDomClienteSugerencia().setText("Cliente nuevo: completa nombre y dirección.");
		}
	}

	private void buscarClienteManual() {
		String tel = textoSeguro(vista.getTxtDomTelefono().getText()).trim();
		if (tel.isEmpty()) {
			mostrarAlerta(Alert.AlertType.WARNING, "Teléfono requerido", "Ingresa un teléfono para buscar.");
			return;
		}
		Cliente cliente = datos.buscarClientePorTelefono(tel);
		if (cliente == null) {
			List<Cliente> prefijos = datos.buscarClientesPorPrefijo(tel);
			if (!prefijos.isEmpty()) {
				cliente = prefijos.get(0);
				vista.getTxtDomTelefono().setText(textoSeguro(cliente.getTelefono()));
			}
		}
		if (cliente != null) {
			vista.getTxtDomNombre().setText(textoSeguro(cliente.getNombre()));
			vista.getTxtDomDireccion().setText(textoSeguro(cliente.getDireccion()));
			vista.getLblDomClienteSugerencia()
					.setText("Cliente cargado: " + textoSeguro(cliente.getNombre()));
		} else {
			vista.getLblDomClienteSugerencia().setText("No se encontró historial previo con ese teléfono.");
		}
	}

	private void cargarCategoriasPos() {
		cargandoCategoriasPos = true;
		try {
			Categoria sel = vista.getCmbPosCategoria().getValue();
			int idSel = sel != null ? sel.getId() : 0;
			ObservableList<Categoria> opciones = FXCollections.observableArrayList();
			opciones.add(new Categoria(0, "Todas las categorías", "", true));
			opciones.addAll(datos.listarCategorias(true));
			vista.getCmbPosCategoria().setItems(opciones);
			Categoria restaurar = opciones.get(0);
			for (Categoria c : opciones) {
				if (c.getId() == idSel) {
					restaurar = c;
					break;
				}
			}
			vista.getCmbPosCategoria().setValue(restaurar);
		} finally {
			cargandoCategoriasPos = false;
		}
	}

	private void cargarCatalogoPos() {
		vista.getFlowPosCatalogo().getChildren().clear();
		List<Producto> activos = datos.listarProductosActivos();
		Map<Integer, List<ProductoTamano>> mapaTamanos = datos.listarMapaTamanosActivos();
		Map<Integer, List<RecetaInsumo>> mapaRecetas = datos.listarMapaRecetas();
		List<Insumo> todosInsumos = datos.listarInsumos(false);
		Map<Integer, Insumo> mapaInsumos = new HashMap<>();
		for (Insumo ins : todosInsumos) {
			mapaInsumos.put(ins.getId(), ins);
		}
		Map<Integer, Integer> reservadoInsumos = datos.calcularConsumoLista(listaCarrito, mapaRecetas, todosInsumos);
		String filtro = textoSeguro(vista.getTxtPosBuscar().getText()).trim().toLowerCase();
		Categoria cat = vista.getCmbPosCategoria().getValue();
		int idCat = cat != null ? cat.getId() : 0;

		for (Producto p : activos) {
			if (idCat > 0) {
				Subcategoria sub = mapaSubcategorias.get(p.getIdSubcategoria());
				if (sub == null || sub.getIdCategoria() != idCat) {
					continue;
				}
			}
			if (!filtro.isEmpty()) {
				boolean matchNombre = textoSeguro(p.getNombre()).toLowerCase().contains(filtro);
				boolean matchSku = textoSeguro(p.getSku()).toLowerCase().contains(filtro);
				if (!matchNombre && !matchSku) {
					continue;
				}
			}
			List<ProductoTamano> tamanos = mapaTamanos.getOrDefault(p.getId(), List.of());
			boolean usaReceta = mapaRecetas.containsKey(p.getId());
			String tamanoRef = tamanos.isEmpty() ? "Único" : tamanos.get(0).getTamano();
			int disp = usaReceta
					? datos.calcularDisponibilidadProducto(p.getId(), tamanoRef, reservadoInsumos, mapaInsumos,
							mapaRecetas)
					: Math.max(0, p.getStockActual() - contarCantidadEnCarrito(p.getId()));
			vista.getFlowPosCatalogo().getChildren().add(crearTarjetaProductoPos(p, tamanos, disp, usaReceta));
		}
	}

	private VBox crearTarjetaProductoPos(Producto p, List<ProductoTamano> tamanos, int disp, boolean usaReceta) {
		VBox card = new VBox(6.0);
		card.setPrefWidth(166.0);
		card.setAlignment(Pos.TOP_CENTER);
		boolean disponible = disp > 0;
		card.getStyleClass().add(disponible ? "product-tile" : "product-tile-disabled");

		ImageView imgView = new ImageView();
		imgView.setFitWidth(130.0);
		imgView.setFitHeight(82.0);
		imgView.setPreserveRatio(true);
		Image img = cargarImagenProductoSeguro(p.getImagenRuta());
		if (img != null) {
			imgView.setImage(img);
		}

		Label lblNombre = new Label(textoSeguro(p.getNombre()));
		lblNombre.setWrapText(true);
		lblNombre.getStyleClass().add("field-label");
		lblNombre.setAlignment(Pos.CENTER);

		String precioTexto = tamanos.isEmpty() ? formatearMoneda(p.getPrecioVenta())
				: "Desde " + formatearMoneda(tamanos.get(0).getPrecio());
		Label lblPrecio = new Label(precioTexto);
		lblPrecio.getStyleClass().add("section-subtitle");

		String txtDisp = disponible ? (usaReceta ? "Disp: " + disp : "Stock: " + disp) : "AGOTADO";
		Label lblStock = new Label(txtDisp);
		lblStock.getStyleClass().add("page-desc");

		card.getChildren().addAll(imgView, lblNombre, lblPrecio, lblStock);
		if (disponible) {
			card.setOnMouseClicked(e -> abrirWizardProducto(p, tamanos));
		}
		return card;
	}

	private Image cargarImagenProductoSeguro(String ruta) {
		if (ruta == null || ruta.isBlank()) {
			return null;
		}
		try {
			File archivo = new File(ruta);
			if (archivo.exists()) {
				String clave = archivo.getAbsolutePath() + "|" + archivo.lastModified();
				Image enCache = cacheImagenesPos.get(clave);
				if (enCache != null) {
					return enCache;
				}
				Image nueva = new Image(archivo.toURI().toString(), 130, 82, true, true, true);
				cacheImagenesPos.put(clave, nueva);
				return nueva;
			}
		} catch (Exception e) {
			return null;
		}
		return null;
	}

	private void abrirWizardProducto(Producto p, List<ProductoTamano> tamanos) {
		Map<Integer, List<RecetaInsumo>> mapaRecetas = datos.listarMapaRecetas();
		boolean usaReceta = mapaRecetas.containsKey(p.getId());
		List<Insumo> todosInsumos = datos.listarInsumos(false);
		Map<Integer, Insumo> mapaInsumos = new HashMap<>();
		for (Insumo ins : todosInsumos) {
			mapaInsumos.put(ins.getId(), ins);
		}
		Map<Integer, Integer> reservado = datos.calcularConsumoLista(listaCarrito, mapaRecetas, todosInsumos);
		String tamInicial = tamanos.isEmpty() ? "Único" : tamanos.get(0).getTamano();

		int disponible = usaReceta
				? datos.calcularDisponibilidadProducto(p.getId(), tamInicial, reservado, mapaInsumos, mapaRecetas)
				: (p.getStockActual() - contarCantidadEnCarrito(p.getId()));
		if (disponible <= 0) {
			mostrarAlerta(Alert.AlertType.WARNING, "Stock insuficiente",
					usaReceta ? "No alcanzan los ingredientes disponibles para agregar " + p.getNombre() + "."
							: "Ya agregaste todo el stock disponible de " + p.getNombre() + ".");
			return;
		}

		Dialog<DetalleVenta> dialog = new Dialog<>();
		dialog.setTitle("Configurar producto");
		dialog.setHeaderText(p.getNombre() + (usaReceta ? " (Disp. estimada: " + disponible + ")"
				: " (Disponible: " + disponible + ")"));
		ButtonType btnAgregar = new ButtonType("Agregar al carrito", ButtonBar.ButtonData.OK_DONE);
		dialog.getDialogPane().getButtonTypes().addAll(btnAgregar, ButtonType.CANCEL);

		VBox contenido = new VBox(10.0);
		contenido.setPadding(new Insets(12.0));
		contenido.setPrefWidth(460.0);

		ToggleGroup grupoTamanos = new ToggleGroup();
		List<RadioButton> radiosTamano = new ArrayList<>();
		if (!tamanos.isEmpty()) {
			contenido.getChildren().add(new Label("1. Selecciona el tamaño:"));
			HBox boxTamanos = new HBox(10.0);
			for (ProductoTamano t : tamanos) {
				RadioButton rb = new RadioButton(t.getTamano() + " (" + formatearMoneda(t.getPrecio()) + ")");
				rb.setUserData(t);
				rb.setToggleGroup(grupoTamanos);
				radiosTamano.add(rb);
				boxTamanos.getChildren().add(rb);
			}
			radiosTamano.get(0).setSelected(true);
			contenido.getChildren().add(boxTamanos);
		}

		List<ExtraCatalogo> extrasActivos = datos.listarExtras(true);
		List<CheckBox> checksExtras = new ArrayList<>();
		TextField txtIngredienteExtra = new TextField();
		txtIngredienteExtra.setPromptText("Especifica ingrediente extra (opcional)");
		txtIngredienteExtra.setDisable(true);

		if (!tamanos.isEmpty() && !extrasActivos.isEmpty()) {
			contenido.getChildren().add(new Label("2. Extras:"));
			VBox boxExtras = new VBox(6.0);
			for (ExtraCatalogo ex : extrasActivos) {
				CheckBox cb = new CheckBox(ex.getNombre());
				cb.setUserData(ex);
				checksExtras.add(cb);
				boxExtras.getChildren().add(cb);
				if (ex.getNombre().toLowerCase().contains("ingrediente")) {
					cb.selectedProperty().addListener((o, a, b) -> txtIngredienteExtra.setDisable(!b));
				}
			}
			boxExtras.getChildren().add(txtIngredienteExtra);
			contenido.getChildren().add(boxExtras);
		}

		Subcategoria subWizard = mapaSubcategorias.get(p.getIdSubcategoria());
		Categoria catWizard = subWizard != null ? mapaCategorias.get(subWizard.getIdCategoria()) : null;
		String nombreCatWizard = catWizard != null ? textoSeguro(catWizard.getNombre()).toLowerCase() : "";
		boolean esPizza = nombreCatWizard.contains("pizza");
		boolean esBoneless = nombreCatWizard.contains("boneless") && textoSeguro(p.getNombre()).toLowerCase().contains("boneless");
		boolean esBebida = nombreCatWizard.contains("bebida") || nombreCatWizard.contains("refresc");

		List<ToggleButton> botonesChips = new ArrayList<>();
		if (esPizza || esBoneless) {
			contenido.getChildren().add(new Label(esPizza ? "Indicaciones rápidas de cocina:" : "Nivel de salsa (boneless):"));
			String[] chips = esPizza
					? new String[] { "Sin queso", "Sin salsa", "Sin cebolla", "Sin piña", "Menos salsa", "Extra salsa",
							"Más cocida", "Partida en 12" }
					: new String[] { "Poca salsa", "Salsa extra", "Sin salsa", "Salsa aparte" };
			FlowPane flowChips = new FlowPane(6.0, 6.0);
			for (String chip : chips) {
				ToggleButton tb = new ToggleButton(chip);
				tb.getStyleClass().add("chip-btn");
				tb.selectedProperty().addListener((o, a, b) -> {
					tb.getStyleClass().removeAll("chip-btn", "chip-btn-active");
					tb.getStyleClass().add(b ? "chip-btn-active" : "chip-btn");
				});
				botonesChips.add(tb);
				flowChips.getChildren().add(tb);
			}
			contenido.getChildren().add(flowChips);
		}

		TextField txtNotas = new TextField();
		txtNotas.setPromptText(esBebida ? "Notas adicionales (ej. bien fría, sin popote...)"
				: "Notas adicionales (ej. sin pepperoni, sin jamón, salsa aparte...)");
		contenido.getChildren().addAll(new Label("Notas:"), txtNotas);

		int maxSpinner = usaReceta ? 99 : disponible;
		Spinner<Integer> spCantidad = new Spinner<>(1, maxSpinner, 1);
		spCantidad.setEditable(true);
		Label lblTotalLinea = new Label();
		lblTotalLinea.getStyleClass().add("section-subtitle");
		HBox boxCant = new HBox(12.0, new Label("Cantidad:"), spCantidad, lblTotalLinea);
		boxCant.setAlignment(Pos.CENTER_LEFT);
		contenido.getChildren().add(boxCant);

		Runnable actualizarResumenWizard = () -> {
			ProductoTamano tamSel = grupoTamanos.getSelectedToggle() != null
					? (ProductoTamano) grupoTamanos.getSelectedToggle().getUserData()
					: null;
			double precioBase = tamSel != null ? tamSel.getPrecio() : p.getPrecioVenta();
			String nomTam = tamSel != null ? tamSel.getTamano() : "Único";
			double montoEx = 0.0;
			for (CheckBox cb : checksExtras) {
				ExtraCatalogo ex = (ExtraCatalogo) cb.getUserData();
				double pEx = ex.getPrecioPorTamano(nomTam);
				cb.setText(ex.getNombre() + " (+" + formatearMoneda(pEx) + ")");
				if (cb.isSelected()) {
					montoEx += pEx;
				}
			}
			int cant = spCantidad.getValue() != null ? spCantidad.getValue() : 1;
			lblTotalLinea.setText("Total línea: " + formatearMoneda((precioBase + montoEx) * cant));
		};

		grupoTamanos.selectedToggleProperty().addListener((o, a, b) -> actualizarResumenWizard.run());
		for (CheckBox cb : checksExtras) {
			cb.selectedProperty().addListener((o, a, b) -> actualizarResumenWizard.run());
		}
		spCantidad.valueProperty().addListener((o, a, b) -> actualizarResumenWizard.run());
		actualizarResumenWizard.run();

		dialog.getDialogPane().setContent(contenido);

		java.util.function.Supplier<DetalleVenta> construirDetalle = () -> {
			ProductoTamano tamSel = grupoTamanos.getSelectedToggle() != null
					? (ProductoTamano) grupoTamanos.getSelectedToggle().getUserData()
					: null;
			double precioBase = tamSel != null ? tamSel.getPrecio() : p.getPrecioVenta();
			String nomTam = tamSel != null ? tamSel.getTamano() : "Único";

			StringBuilder extrasDesc = new StringBuilder();
			double montoEx = 0.0;
			for (CheckBox cb : checksExtras) {
				if (cb.isSelected()) {
					ExtraCatalogo ex = (ExtraCatalogo) cb.getUserData();
					montoEx += ex.getPrecioPorTamano(nomTam);
					if (extrasDesc.length() > 0) {
						extrasDesc.append(", ");
					}
					extrasDesc.append(ex.getNombre());
					if (ex.getNombre().toLowerCase().contains("ingrediente")
							&& !txtIngredienteExtra.getText().trim().isEmpty()) {
						extrasDesc.append(" (").append(txtIngredienteExtra.getText().trim()).append(")");
					}
				}
			}

			StringBuilder notas = new StringBuilder();
			for (ToggleButton tb : botonesChips) {
				if (tb.isSelected()) {
					if (notas.length() > 0) {
						notas.append(", ");
					}
					notas.append(tb.getText());
				}
			}
			if (!txtNotas.getText().trim().isEmpty()) {
				if (notas.length() > 0) {
					notas.append(" | ");
				}
				notas.append(txtNotas.getText().trim());
			}

			int cant = spCantidad.getValue() != null ? spCantidad.getValue() : 1;
			double subLinea = (precioBase + montoEx) * cant;
			return new DetalleVenta(0, 0, p.getId(), p.getNombre(), cant, precioBase, 0.0, subLinea, nomTam,
					extrasDesc.toString(), montoEx, notas.toString());
		};

		javafx.scene.Node nodoBtnAgregar = dialog.getDialogPane().lookupButton(btnAgregar);
		nodoBtnAgregar.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
			DetalleVenta candidato = construirDetalle.get();
			List<DetalleVenta> simulado = new ArrayList<>(listaCarrito);
			simulado.add(candidato);
			String errorDisp = datos.verificarDisponibilidadParaCarrito(simulado);
			if (errorDisp != null) {
				mostrarAlerta(Alert.AlertType.WARNING, "Stock insuficiente", errorDisp);
				ev.consume();
			}
		});

		dialog.setResultConverter(bt -> bt == btnAgregar ? construirDetalle.get() : null);

		Optional<DetalleVenta> res = dialog.showAndWait();
		res.ifPresent(det -> {
			listaCarrito.add(det);
			recalcularTotalesPos();
			cargarCatalogoPos();
		});
	}

	private int contarCantidadEnCarrito(int idProducto) {
		int total = 0;
		for (DetalleVenta d : listaCarrito) {
			if (d.getIdProducto() == idProducto) {
				total += d.getCantidad();
			}
		}
		return total;
	}

	private void ajustarCantidadCarrito(int delta) {
		DetalleVenta sel = vista.getTblPosCarrito().getSelectionModel().getSelectedItem();
		if (sel == null) {
			return;
		}
		int nueva = sel.getCantidad() + delta;
		if (nueva <= 0) {
			listaCarrito.remove(sel);
		} else {
			if (delta > 0) {
				int anterior = sel.getCantidad();
				sel.setCantidad(nueva);
				String errorDisp = datos.verificarDisponibilidadParaCarrito(listaCarrito);
				if (errorDisp != null) {
					sel.setCantidad(anterior);
					mostrarAlerta(Alert.AlertType.WARNING, "Stock insuficiente", errorDisp);
					return;
				}
			} else {
				sel.setCantidad(nueva);
			}
			vista.getTblPosCarrito().refresh();
		}
		recalcularTotalesPos();
		cargarCatalogoPos();
	}

	private void quitarLineaCarrito() {
		DetalleVenta sel = vista.getTblPosCarrito().getSelectionModel().getSelectedItem();
		if (sel != null) {
			listaCarrito.remove(sel);
			recalcularTotalesPos();
			cargarCatalogoPos();
		}
	}

	private void recalcularTotalesPos() {
		posSubtotal = 0.0;
		for (DetalleVenta d : listaCarrito) {
			posSubtotal += d.getSubtotalLinea();
		}
		posDescuento = Math.max(0.0, Math.min(posSubtotal, parseDouble(vista.getTxtPosDescuento().getText(), 0.0)));
		double base = Math.max(0.0, posSubtotal - posDescuento);
		posIva = vista.getChkPosAplicarIva().isSelected() ? Math.round(base * 0.16 * 100.0) / 100.0 : 0.0;
		posTotal = Math.round((base + posIva) * 100.0) / 100.0;

		vista.getLblPosSubtotal().setText("Sub: " + formatearMoneda(posSubtotal));
		vista.getLblPosIva().setText("IVA: " + formatearMoneda(posIva));
		vista.getLblPosTotal().setText(formatearMoneda(posTotal));
		actualizarCambioPos();
	}

	private void actualizarCambioPos() {
		if (posTotal <= 0.0) {
			vista.getLblPosCambio().setText("Agrega productos al carrito.");
			return;
		}
		double ef = Math.max(0.0, parseDouble(vista.getTxtPosPagoEfectivo().getText(), 0.0));
		double tar = Math.max(0.0, parseDouble(vista.getTxtPosPagoTarjeta().getText(), 0.0));
		double tra = Math.max(0.0, parseDouble(vista.getTxtPosPagoTransfer().getText(), 0.0));
		double pagado = ef + tar + tra;
		double diff = pagado - posTotal;

		if (diff < -0.009) {
			vista.getLblPosCambio().setText("Falta por cubrir: " + formatearMoneda(Math.abs(diff)));
		} else if ((tar + tra) > posTotal + 0.009) {
			vista.getLblPosCambio().setText("Tarjeta + Transferencia exceden el total.");
		} else if (diff > 0.009) {
			vista.getLblPosCambio().setText("Cambio a entregar: " + formatearMoneda(diff));
		} else {
			vista.getLblPosCambio().setText("Pago exacto cubierto.");
		}
	}

	private void confirmarVentaPos() {
		if (turnoAbierto == null) {
			mostrarAlerta(Alert.AlertType.WARNING, "Turno cerrado", "Debes abrir turno antes de cobrar.");
			return;
		}
		if (listaCarrito.isEmpty()) {
			mostrarAlerta(Alert.AlertType.WARNING, "Carrito vacío", "Agrega al menos un producto al pedido.");
			return;
		}

		String nombreCliente;
		String telefono = "";
		String direccion = "";
		String modalidad = "";
		int idRepartidor = 0;
		boolean ticketImpreso = false;

		if ("Domicilio".equals(canalVentaActual)) {
			telefono = textoSeguro(vista.getTxtDomTelefono().getText()).trim();
			nombreCliente = textoSeguro(vista.getTxtDomNombre().getText()).trim();
			direccion = textoSeguro(vista.getTxtDomDireccion().getText()).trim();
			if (telefono.isEmpty() || nombreCliente.isEmpty() || direccion.isEmpty()) {
				mostrarAlerta(Alert.AlertType.WARNING, "Datos incompletos",
						"Para Domicilio captura teléfono, nombre y dirección.");
				return;
			}
			Repartidor rep = vista.getCmbDomRepartidor().getValue();
			idRepartidor = rep != null ? rep.getId() : 0;
			ticketImpreso = vista.getChkDomTicketImpreso().isSelected();
		} else {
			nombreCliente = textoSeguro(vista.getTxtLocNombreMesa().getText()).trim();
			if (nombreCliente.isEmpty()) {
				nombreCliente = "Cliente Mostrador";
			}
			modalidad = vista.getCmbLocModalidad().getValue();
		}

		double ef = Math.max(0.0, parseDouble(vista.getTxtPosPagoEfectivo().getText(), 0.0));
		double tar = Math.max(0.0, parseDouble(vista.getTxtPosPagoTarjeta().getText(), 0.0));
		double tra = Math.max(0.0, parseDouble(vista.getTxtPosPagoTransfer().getText(), 0.0));
		double pagado = ef + tar + tra;

		if (pagado + 0.009 < posTotal) {
			mostrarAlerta(Alert.AlertType.WARNING, "Pago insuficiente",
					"El monto pagado no cubre el total de " + formatearMoneda(posTotal) + ".");
			return;
		}
		if ((tar + tra) > posTotal + 0.009) {
			mostrarAlerta(Alert.AlertType.WARNING, "Monto electrónico inválido",
					"La suma de Tarjeta y Transferencia no puede superar el total.");
			return;
		}

		String errorStock = datos.verificarDisponibilidadParaCarrito(listaCarrito);
		if (errorStock != null) {
			mostrarAlerta(Alert.AlertType.WARNING, "Stock insuficiente", errorStock);
			return;
		}

		double cambio = Math.max(0.0, Math.round((pagado - posTotal) * 100.0) / 100.0);
		double efAplicado = Math.max(0.0, ef - cambio);

		List<PagoVenta> pagos = new ArrayList<>();
		if (ef > 0) {
			pagos.add(new PagoVenta(0, 0, "EFECTIVO", efAplicado, ef, cambio, ""));
		}
		if (tar > 0) {
			pagos.add(new PagoVenta(0, 0, "TARJETA", tar, tar, 0.0, ""));
		}
		if (tra > 0) {
			pagos.add(new PagoVenta(0, 0, "TRANSFERENCIA", tra, tra, 0.0, ""));
		}

		String metodoResumen = pagos.size() > 1 ? "MIXTO" : pagos.get(0).getMetodoPago();
		Venta venta = new Venta(0, "", 0, 0, "", posSubtotal, posDescuento, posIva, posTotal, metodoResumen, "PAGADA",
				turnoAbierto.getId(), canalVentaActual, modalidad, nombreCliente, telefono, direccion, idRepartidor,
				ticketImpreso);

		List<DetalleVenta> detallesGuardar = new ArrayList<>(listaCarrito);
		int idVenta = datos.registrarVenta(venta, detallesGuardar, pagos);
		if (idVenta <= 0) {
			mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo registrar la venta en Access.");
			return;
		}

		mostrarTicketVenta(venta, detallesGuardar, pagos);
		limpiarPedidoActual();
		sincronizarEstadoTurno();
		cargarCatalogoPos();
		cargarInsumos();
		cargarInventario();
		cargarMovimientosInventario();
		cargarHistorialVentas();
		aplicarFiltroProductos();
	}

	private void limpiarPedidoActual() {
		listaCarrito.clear();
		vista.getTxtPosDescuento().setText("0");
		vista.getTxtPosPagoEfectivo().clear();
		vista.getTxtPosPagoTarjeta().clear();
		vista.getTxtPosPagoTransfer().clear();
		vista.getTxtDomTelefono().clear();
		vista.getTxtDomNombre().clear();
		vista.getTxtDomDireccion().clear();
		vista.getTxtLocNombreMesa().clear();
		recalcularTotalesPos();
	}

	private void cargarHistorialVentas() {
		LocalDate fecha = vista.getDpVenFecha().getValue();
		String filtro = vista.getTxtVenBuscar().getText();
		listaHistorialVentas.setAll(datos.listarVentas(fecha, filtro));
	}

	private void verTicketVentaSeleccionada() {
		Venta sel = vista.getTblVentasHistorial().getSelectionModel().getSelectedItem();
		if (sel == null) {
			mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Selecciona una venta de la tabla.");
			return;
		}
		mostrarTicketVenta(sel, datos.listarDetallesVenta(sel.getId()), datos.listarPagosVenta(sel.getId()));
	}

	private void cancelarVentaSeleccionada() {
		Venta sel = vista.getTblVentasHistorial().getSelectionModel().getSelectedItem();
		if (sel == null) {
			mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Selecciona una venta para cancelar.");
			return;
		}
		if ("CANCELADA".equalsIgnoreCase(sel.getEstado())) {
			mostrarAlerta(Alert.AlertType.INFORMATION, "Ya cancelada", "Esta venta ya se encuentra cancelada.");
			return;
		}
		TextInputDialog dlg = new TextInputDialog("Cancelación solicitada");
		dlg.setTitle("Cancelar Venta");
		dlg.setHeaderText("Cancelar pedido " + sel.getFolio() + " (" + formatearMoneda(sel.getTotal()) + ")");
		dlg.setContentText("Motivo de cancelación:");
		Optional<String> motivo = dlg.showAndWait();
		if (motivo.isEmpty()) {
			return;
		}
		if (datos.cancelarVenta(sel.getId(), motivo.get())) {
			sincronizarEstadoTurno();
			cargarHistorialVentas();
			cargarCatalogoPos();
			cargarInsumos();
			cargarInventario();
			cargarMovimientosInventario();
			aplicarFiltroProductos();
			mostrarAlerta(Alert.AlertType.INFORMATION, "Pedido cancelado",
					"Se canceló el pedido " + sel.getFolio() + " y se repuso el stock.");
		} else {
			mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo cancelar el pedido.");
		}
	}

	private void mostrarTicketVenta(Venta v, List<DetalleVenta> detalles, List<PagoVenta> pagos) {
		StringBuilder sb = new StringBuilder();
		sb.append("========================================\n");
		sb.append("             FERNY'S PIZZA              \n");
		sb.append("            TICKET DE VENTA             \n");
		sb.append("========================================\n");
		sb.append("Folio:    ").append(textoSeguro(v.getFolio())).append("\n");
		sb.append("Fecha:    ").append(textoCortoFecha(v.getFechaVenta())).append("\n");
		sb.append("Canal:    ").append(textoSeguro(v.getCanalVenta()));
		if (!textoSeguro(v.getModalidadLocal()).isBlank()) {
			sb.append(" (").append(v.getModalidadLocal()).append(")");
		}
		sb.append("\n");
		sb.append("Cliente:  ").append(textoSeguro(v.getNombreClientePedido())).append("\n");
		if (!textoSeguro(v.getTelefonoCliente()).isBlank()) {
			sb.append("Tel:      ").append(v.getTelefonoCliente()).append("\n");
		}
		if (!textoSeguro(v.getDireccionEntrega()).isBlank()) {
			sb.append("Dir:      ").append(v.getDireccionEntrega()).append("\n");
		}
		sb.append("Estado:   ").append(textoSeguro(v.getEstado())).append("\n");
		sb.append("----------------------------------------\n");
		for (DetalleVenta d : detalles) {
			sb.append(String.format("%dx %s (%s)  %s\n", d.getCantidad(), textoSeguro(d.getNombreProducto()),
					textoSeguro(d.getTamano()), formatearMoneda(d.getSubtotalLinea())));
			if (!textoSeguro(d.getExtrasDescripcion()).isBlank()) {
				sb.append("   + Extras: ").append(d.getExtrasDescripcion()).append("\n");
			}
			if (!textoSeguro(d.getNotasCocina()).isBlank()) {
				sb.append("   * Notas: ").append(d.getNotasCocina()).append("\n");
			}
		}
		sb.append("----------------------------------------\n");
		sb.append(String.format("Subtotal:  %s\n", formatearMoneda(v.getSubtotal())));
		if (v.getDescuento() > 0) {
			sb.append(String.format("Descuento: -%s\n", formatearMoneda(v.getDescuento())));
		}
		sb.append(String.format("IVA (16%%): %s\n", formatearMoneda(v.getImpuesto())));
		sb.append(String.format("TOTAL:     %s\n", formatearMoneda(v.getTotal())));
		sb.append("----------------------------------------\n");
		for (PagoVenta p : pagos) {
			sb.append(String.format("Pago %-13s %s", p.getMetodoPago() + ":", formatearMoneda(p.getMontoRecibido())));
			if (p.getCambio() > 0) {
				sb.append(" (Cambio: ").append(formatearMoneda(p.getCambio())).append(")");
			}
			sb.append("\n");
		}
		sb.append("========================================\n");
		sb.append("      ¡Gracias por su preferencia!      \n");

		Alert dlg = new Alert(Alert.AlertType.INFORMATION);
		dlg.setTitle("Ticket " + textoSeguro(v.getFolio()));
		dlg.setHeaderText("Ticket de Venta — " + textoSeguro(v.getFolio()));
		TextArea area = new TextArea(sb.toString());
		area.setEditable(false);
		area.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 12px;");
		area.setPrefWidth(430);
		area.setPrefHeight(400);
		dlg.getDialogPane().setContent(area);
		dlg.showAndWait();
	}

	private String formatearDetalleLinea(DetalleVenta d) {
		StringBuilder sb = new StringBuilder(textoSeguro(d.getTamano()));
		if (!textoSeguro(d.getExtrasDescripcion()).isBlank()) {
			sb.append(" | ").append(d.getExtrasDescripcion());
		}
		if (!textoSeguro(d.getNotasCocina()).isBlank()) {
			sb.append(" | ").append(d.getNotasCocina());
		}
		return sb.toString();
	}

	// ==================== MODULO DEVOLUCIONES ====================

	private void inicializarModuloDevoluciones() {
		vista.getColDevVenFolio().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getFolio())));
		vista.getColDevVenFecha().setCellValueFactory(c -> new SimpleStringProperty(textoCortoFecha(c.getValue().getFechaVenta())));
		vista.getColDevVenCliente().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getNombreClientePedido())));
		vista.getColDevVenCanal().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getCanalVenta())));
		vista.getColDevVenTotal().setCellValueFactory(c -> new SimpleStringProperty(formatearMoneda(c.getValue().getTotal())));
		vista.getColDevVenEstado().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getEstado())));
		vista.getTblDevVentas().setItems(listaDevVentas);

		vista.getColDevLinProducto().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getNombreProducto())));
		vista.getColDevLinComprado().setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCantidadComprada()));
		vista.getColDevLinYaDev().setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCantidadYaDevuelta()));
		vista.getColDevLinDevolver().setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCantidadADevolver()));
		vista.getColDevLinMonto().setCellValueFactory(c -> new SimpleStringProperty(formatearMoneda(c.getValue().getMontoDevuelto())));
		vista.getTblDevLineas().setItems(listaDevLineas);

		vista.getColDevHistFolio().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getFolioDevolucion())));
		vista.getColDevHistFecha().setCellValueFactory(c -> new SimpleStringProperty(textoCortoFecha(c.getValue().getFechaDevolucion())));
		vista.getColDevHistVenta().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getFolioVenta())));
		vista.getColDevHistCliente().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getClienteVenta())));
		vista.getColDevHistTipo().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getTipoDevolucion())));
		vista.getColDevHistTotal().setCellValueFactory(c -> new SimpleStringProperty(formatearMoneda(c.getValue().getTotalDevuelto())));
		vista.getColDevHistMotivo().setCellValueFactory(c -> new SimpleStringProperty(textoSeguro(c.getValue().getMotivo())));
		vista.getTblDevolucionesHist().setItems(listaDevolucionesHist);

		vista.getTblDevVentas().getSelectionModel().selectedItemProperty().addListener((obs, oldV, nueva) -> {
			ventaParaDevolucion = nueva;
			cargarLineasVentaParaDevolucion(nueva);
		});

		vista.getTblDevLineas().getSelectionModel().selectedItemProperty().addListener((obs, oldV, nueva) -> {
			lineaDevSeleccionada = nueva;
			if (nueva != null) {
				vista.getTxtDevCantParcial().setText(String.valueOf(nueva.getCantidadADevolver()));
			}
		});

		vista.getTblDevolucionesHist().getSelectionModel().selectedItemProperty().addListener((obs, oldV, nueva) -> {
			devolucionSeleccionada = nueva;
			if (nueva != null) {
				vista.getTxtAreaDevComprobante().setText(construirComprobanteDevolucion(nueva));
			} else {
				vista.getTxtAreaDevComprobante().clear();
			}
		});

		vista.getChkDevTotal().selectedProperty().addListener((obs, oldV, esTotal) -> {
			actualizarModoDevolucion(esTotal);
		});

		vista.getBtnDevHoy().setOnAction(e -> {
			vista.getDpDevFecha().setValue(LocalDate.now());
			cargarVentasParaDevolucion();
		});
		vista.getBtnDevBuscar().setOnAction(e -> cargarVentasParaDevolucion());
		vista.getBtnDevVerTodas().setOnAction(e -> {
			vista.getDpDevFecha().setValue(null);
			vista.getTxtDevBuscarVenta().clear();
			cargarVentasParaDevolucion();
		});
		vista.getTxtDevBuscarVenta().setOnAction(e -> cargarVentasParaDevolucion());

		vista.getBtnDevAplicarCant().setOnAction(e -> aplicarCantidadParcialDevolucion());
		vista.getBtnDevTodaLinea().setOnAction(e -> {
			if (lineaDevSeleccionada != null) {
				vista.getChkDevTotal().setSelected(false);
				lineaDevSeleccionada.setCantidadADevolver(lineaDevSeleccionada.getDisponibleParaDevolver());
				vista.getTblDevLineas().refresh();
				recalcularTotalDevolucion();
			}
		});
		vista.getBtnDevCeroLinea().setOnAction(e -> {
			if (lineaDevSeleccionada != null) {
				vista.getChkDevTotal().setSelected(false);
				lineaDevSeleccionada.setCantidadADevolver(0);
				vista.getTblDevLineas().refresh();
				recalcularTotalDevolucion();
			}
		});

		vista.getBtnDevConfirmar().setOnAction(e -> confirmarDevolucion());

		vista.getBtnDevHistFiltrar().setOnAction(e -> cargarHistorialDevoluciones());
		vista.getBtnDevHistVerTodas().setOnAction(e -> {
			vista.getDpDevHistFecha().setValue(null);
			vista.getTxtDevHistBuscar().clear();
			cargarHistorialDevoluciones();
		});
		vista.getBtnDevReimprimirComprobante().setOnAction(e -> {
			if (devolucionSeleccionada == null) {
				mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Selecciona una devolución del historial.");
				return;
			}
			mostrarComprobanteDevolucionDialogo(devolucionSeleccionada);
		});

		actualizarModoDevolucion(true);
		cargarVentasParaDevolucion();
		cargarHistorialDevoluciones();
	}

	private void cargarVentasParaDevolucion() {
		LocalDate fecha = vista.getDpDevFecha().getValue();
		String filtro = vista.getTxtDevBuscarVenta().getText();
		listaDevVentas.setAll(datos.listarVentasElegiblesDevolucion(fecha, filtro));
		if (listaDevVentas.isEmpty()) {
			ventaParaDevolucion = null;
			listaDevLineas.clear();
			vista.getLblDevVentaSeleccionada().setText("No hay ventas elegibles con ese filtro.");
			recalcularTotalDevolucion();
		}
	}

	private void cargarLineasVentaParaDevolucion(Venta v) {
		if (v == null) {
			listaDevLineas.clear();
			vista.getLblDevVentaSeleccionada().setText("Selecciona una venta de la tabla");
			recalcularTotalDevolucion();
			return;
		}
		vista.getLblDevVentaSeleccionada().setText(String.format("Venta %s | Cliente: %s | Total: %s | Estado: %s",
				v.getFolio(), textoSeguro(v.getNombreClientePedido()), formatearMoneda(v.getTotal()),
				textoSeguro(v.getEstado())));
		listaDevLineas.setAll(datos.listarLineasParaDevolucion(v));
		actualizarModoDevolucion(vista.getChkDevTotal().isSelected());
	}

	private void actualizarModoDevolucion(boolean esTotal) {
		vista.getBoxDevParcialControles().setDisable(esTotal);
		for (DetalleDevolucion l : listaDevLineas) {
			l.setCantidadADevolver(esTotal ? l.getDisponibleParaDevolver() : l.getCantidadADevolver());
		}
		vista.getTblDevLineas().refresh();
		recalcularTotalDevolucion();
	}

	private void aplicarCantidadParcialDevolucion() {
		if (lineaDevSeleccionada == null) {
			mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Selecciona un producto de la venta para editar la cantidad.");
			return;
		}
		int cant = parseInt(vista.getTxtDevCantParcial().getText(), -1);
		if (cant < 0 || cant > lineaDevSeleccionada.getDisponibleParaDevolver()) {
			mostrarAlerta(Alert.AlertType.WARNING, "Cantidad inválida",
					"Ingresa un valor entre 0 y " + lineaDevSeleccionada.getDisponibleParaDevolver() + ".");
			return;
		}
		vista.getChkDevTotal().setSelected(false);
		lineaDevSeleccionada.setCantidadADevolver(cant);
		vista.getTblDevLineas().refresh();
		recalcularTotalDevolucion();
	}

	private void recalcularTotalDevolucion() {
		double total = 0.0;
		for (DetalleDevolucion l : listaDevLineas) {
			total += l.getMontoDevuelto();
		}
		vista.getLblDevTotalAReembolsar().setText(formatearMoneda(total));
	}

	private void confirmarDevolucion() {
		if (ventaParaDevolucion == null) {
			mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Selecciona primero la venta a devolver.");
			return;
		}
		if ("DEVUELTA_TOTAL".equalsIgnoreCase(ventaParaDevolucion.getEstado())) {
			mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Esta venta ya fue devuelta en su totalidad.");
			return;
		}
		String motivo = vista.getTxtDevMotivo().getText().trim();
		if (motivo.isEmpty()) {
			mostrarAlerta(Alert.AlertType.WARNING, "Campo requerido", "Escribe el motivo de la devolución.");
			return;
		}
		int unidades = 0;
		boolean esTotalReal = true;
		for (DetalleDevolucion l : listaDevLineas) {
			unidades += l.getCantidadADevolver();
			if (l.getCantidadADevolver() < l.getDisponibleParaDevolver()) {
				esTotalReal = false;
			}
		}
		if (unidades <= 0) {
			mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Debes indicar al menos 1 unidad a devolver.");
			return;
		}

		String tipo = (vista.getChkDevTotal().isSelected() || esTotalReal) ? "TOTAL" : "PARCIAL";
		Devolucion dev = datos.registrarDevolucion(ventaParaDevolucion, tipo, motivo, listaDevLineas);
		if (dev == null) {
			mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo registrar la devolución en Access.");
			return;
		}

		vista.getTxtDevMotivo().clear();
		sincronizarEstadoTurno();
		cargarInsumos();
		cargarInventario();
		cargarMovimientosInventario();
		cargarCatalogoPos();
		aplicarFiltroProductos();
		cargarVentasParaDevolucion();
		cargarLineasVentaParaDevolucion(ventaParaDevolucion);
		cargarHistorialDevoluciones();
		mostrarComprobanteDevolucionDialogo(dev);
	}

	private void cargarHistorialDevoluciones() {
		LocalDate fecha = vista.getDpDevHistFecha().getValue();
		String filtro = vista.getTxtDevHistBuscar().getText();
		listaDevolucionesHist.setAll(datos.listarDevoluciones(fecha, filtro));
		if (!listaDevolucionesHist.isEmpty()) {
			vista.getTblDevolucionesHist().getSelectionModel().select(0);
		} else {
			vista.getTxtAreaDevComprobante().setText("No hay devoluciones registradas con ese filtro.");
		}
	}

	private void mostrarComprobanteDevolucionDialogo(Devolucion dev) {
		Alert dlg = new Alert(Alert.AlertType.INFORMATION);
		dlg.setTitle("Comprobante de Devolución");
		dlg.setHeaderText("Ferny's Pizza — Comprobante " + textoSeguro(dev.getFolioDevolucion()));
		TextArea area = new TextArea(construirComprobanteDevolucion(dev));
		area.setEditable(false);
		area.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 12px;");
		area.setPrefSize(440, 380);
		dlg.getDialogPane().setContent(area);
		dlg.showAndWait();
	}

	private String construirComprobanteDevolucion(Devolucion dev) {
		List<DetalleDevolucion> detalles = datos.listarDetallesDeDevolucion(dev.getId());
		StringBuilder sb = new StringBuilder();
		sb.append("========================================\n");
		sb.append("          FERNY'S PIZZA POS\n");
		sb.append("      COMPROBANTE DE DEVOLUCIÓN\n");
		sb.append("========================================\n");
		sb.append("Folio Dev.:    ").append(textoSeguro(dev.getFolioDevolucion())).append("\n");
		sb.append("Venta origen:  ").append(textoSeguro(dev.getFolioVenta())).append("\n");
		sb.append("Cliente:       ").append(textoSeguro(dev.getClienteVenta())).append("\n");
		sb.append("Fecha:         ").append(textoCortoFecha(dev.getFechaDevolucion())).append("\n");
		sb.append("Tipo:          ").append(textoSeguro(dev.getTipoDevolucion())).append("\n");
		sb.append("Motivo:        ").append(textoSeguro(dev.getMotivo())).append("\n");
		sb.append("----------------------------------------\n");
		sb.append("Productos devueltos (stock repuesto):\n");
		for (DetalleDevolucion dd : detalles) {
			sb.append(String.format("  %dx %-22s %s\n", dd.getCantidadADevolver(),
					textoSeguro(dd.getNombreProducto()), formatearMoneda(dd.getMontoDevuelto())));
		}
		sb.append("----------------------------------------\n");
		sb.append("TOTAL DEVUELTO: ").append(formatearMoneda(dev.getTotalDevuelto())).append("\n");
		sb.append("========================================");
		return sb.toString();
	}

	// ==================== MODULO REPORTES (JASPERREPORTS) ====================

	private void inicializarModuloReportes() {
		catalogoReportes.setAll(generadorReportes.crearCatalogoReportes());
		vista.getCmbRepTipo().setItems(catalogoReportes);
		if (!catalogoReportes.isEmpty()) {
			vista.getCmbRepTipo().setValue(catalogoReportes.get(0));
		}

		LocalDate hoy = LocalDate.now();
		vista.getDpRepInicio().setValue(hoy);
		vista.getDpRepFin().setValue(hoy);
		vista.getTxtRepAnio().setText(String.valueOf(hoy.getYear()));

		vista.getCmbRepVenta().setConverter(new StringConverter<Venta>() {
			@Override
			public String toString(Venta v) {
				if (v == null) {
					return "";
				}
				return v.getFolio() + " — " + textoSeguro(v.getNombreClientePedido()) + " ("
						+ formatearMoneda(v.getTotal()) + ")";
			}

			@Override
			public Venta fromString(String s) {
				return null;
			}
		});

		vista.getCmbRepDevolucion().setConverter(new StringConverter<Devolucion>() {
			@Override
			public String toString(Devolucion d) {
				if (d == null) {
					return "";
				}
				return d.getFolioDevolucion() + " — " + textoSeguro(d.getFolioVenta()) + " ("
						+ formatearMoneda(d.getTotalDevuelto()) + ")";
			}

			@Override
			public Devolucion fromString(String s) {
				return null;
			}
		});

		vista.getCmbRepTipo().setOnAction(e -> actualizarControlesFiltroReporte());
		vista.getCmbRepCategoria().setOnAction(e -> actualizarSubcategoriasReporte());
		vista.getBtnRepVistaPrevia().setOnAction(e -> generarVistaPreviaReporte());
		vista.getBtnRepExportarPdf().setOnAction(e -> exportarReportePdf());
		vista.getBtnRepJasperViewer().setOnAction(e -> abrirJasperViewerExterno());
		vista.getBtnRepPagAnt().setOnAction(e -> navegarPaginaReporte(-1));
		vista.getBtnRepPagSig().setOnAction(e -> navegarPaginaReporte(1));
		vista.getBtnRepZoomMenos().setOnAction(e -> ajustarZoomReporte(-0.20f));
		vista.getBtnRepZoomMas().setOnAction(e -> ajustarZoomReporte(0.20f));

		cargarFiltrosReportes();
		actualizarControlesFiltroReporte();
		actualizarBotonesPaginacionReporte();
	}

	private void cargarFiltrosReportes() {
		Categoria catSel = vista.getCmbRepCategoria().getValue();
		int idCatSel = catSel != null ? catSel.getId() : 0;
		ObservableList<Categoria> cats = FXCollections.observableArrayList();
		cats.add(new Categoria(0, "Todas las categorías", "", true));
		cats.addAll(datos.listarCategorias(true));
		vista.getCmbRepCategoria().setItems(cats);
		Categoria catRestaurar = cats.get(0);
		for (Categoria c : cats) {
			if (c.getId() == idCatSel) {
				catRestaurar = c;
				break;
			}
		}
		vista.getCmbRepCategoria().setValue(catRestaurar);
		actualizarSubcategoriasReporte();

		List<Venta> ventas = datos.listarVentas(null, null);
		vista.getCmbRepVenta().setItems(FXCollections.observableArrayList(ventas));
		if (!ventas.isEmpty() && vista.getCmbRepVenta().getValue() == null) {
			vista.getCmbRepVenta().setValue(ventas.get(0));
		}

		List<Devolucion> devs = datos.listarDevoluciones(null, null);
		vista.getCmbRepDevolucion().setItems(FXCollections.observableArrayList(devs));
		if (!devs.isEmpty() && vista.getCmbRepDevolucion().getValue() == null) {
			vista.getCmbRepDevolucion().setValue(devs.get(0));
		}
	}

	private void actualizarSubcategoriasReporte() {
		Categoria cat = vista.getCmbRepCategoria().getValue();
		Integer idCat = (cat != null && cat.getId() > 0) ? cat.getId() : null;
		ObservableList<Subcategoria> subs = FXCollections.observableArrayList();
		subs.add(new Subcategoria(0, 0, "Todas las subcategorías", "", true));
		subs.addAll(datos.listarSubcategorias(idCat, true));
		vista.getCmbRepSubcategoria().setItems(subs);
		vista.getCmbRepSubcategoria().setValue(subs.get(0));
	}

	private void actualizarControlesFiltroReporte() {
		ReporteBase rep = vista.getCmbRepTipo().getValue();
		if (rep == null) {
			return;
		}
		vista.getLblRepFiltroInfo().setText(rep.getDescripcion());
		vista.getChkRepSoloActivos().setDisable(!rep.usaSoloActivos());
		vista.getCmbRepCategoria().setDisable(!rep.usaCategoria() && !rep.usaSubcategoria());
		vista.getCmbRepSubcategoria().setDisable(!rep.usaSubcategoria());
		vista.getTxtRepAnio().setDisable(!rep.usaAnio());
		vista.getDpRepInicio().setDisable(!rep.usaFechas());
		vista.getDpRepFin().setDisable(!rep.usaFechas());
		vista.getCmbRepVenta().setDisable(!rep.usaVenta());
		vista.getCmbRepDevolucion().setDisable(!rep.usaDevolucion());
	}

	private ReporteBase construirReporteConfigurado() {
		ReporteBase rep = vista.getCmbRepTipo().getValue();
		if (rep == null) {
			return null;
		}
		LocalDate inicio = vista.getDpRepInicio().getValue() != null ? vista.getDpRepInicio().getValue()
				: LocalDate.now();
		LocalDate fin = vista.getDpRepFin().getValue() != null ? vista.getDpRepFin().getValue() : inicio;
		if (fin.isBefore(inicio)) {
			fin = inicio;
		}
		Timestamp tsInicio = Timestamp.valueOf(inicio.atStartOfDay());
		Timestamp tsFin = Timestamp.valueOf(fin.atTime(23, 59, 59));

		Categoria cat = vista.getCmbRepCategoria().getValue();
		int idCat = cat != null ? cat.getId() : 0;
		Subcategoria sub = vista.getCmbRepSubcategoria().getValue();
		int idSub = sub != null ? sub.getId() : 0;

		if (rep instanceof ReporteInventario ri) {
			ri.setSoloActivos(vista.getChkRepSoloActivos().isSelected());
			ri.setIdCategoria(idCat);
			ri.setIdSubcategoria(idSub);
		} else if (rep instanceof ReporteVentas rv) {
			rv.setFechaInicio(tsInicio);
			rv.setFechaFin(tsFin);
			rv.setIdCategoria(idCat);
			rv.setAnio(parseInt(vista.getTxtRepAnio().getText(), 0));
		} else if (rep instanceof ReporteDevoluciones rd) {
			rd.setFechaInicio(tsInicio);
			rd.setFechaFin(tsFin);
			Venta v = vista.getCmbRepVenta().getValue();
			rd.setIdVenta(v != null ? v.getId() : 0);
			Devolucion d = vista.getCmbRepDevolucion().getValue();
			rd.setIdDevolucion(d != null ? d.getId() : 0);
		}
		return rep;
	}

	private void generarVistaPreviaReporte() {
		ReporteBase rep = construirReporteConfigurado();
		if (rep == null) {
			mostrarAlerta(Alert.AlertType.WARNING, "Selecciona un reporte", "Elige un reporte de la lista.");
			return;
		}
		if (rep.usaVenta() && vista.getCmbRepVenta().getValue() == null) {
			mostrarAlerta(Alert.AlertType.WARNING, "Sin ventas registradas",
					"No hay ventas disponibles para generar el ticket en JasperReports.");
			return;
		}
		if (rep.usaDevolucion() && vista.getCmbRepDevolucion().getValue() == null) {
			mostrarAlerta(Alert.AlertType.WARNING, "Sin devoluciones registradas",
					"No hay devoluciones disponibles para generar el comprobante en JasperReports.");
			return;
		}

		setBotonesReporteDeshabilitados(true);
		vista.getLblRepEstado().setText("Generando vista previa de " + rep.getTitulo() + "...");

		Thread hilo = new Thread(() -> {
			try {
				JasperPrint jp = generadorReportes.generarJasperPrint(rep, datos);
				List<BufferedImage> imgs = generadorReportes.renderizarPaginas(jp, zoomReporte);
				List<Image> fxImgs = new ArrayList<>();
				for (BufferedImage bi : imgs) {
					fxImgs.add(SwingFXUtils.toFXImage(bi, null));
				}
				Platform.runLater(() -> {
					jasperPrintActual = jp;
					paginasReporteActual.clear();
					paginasReporteActual.addAll(fxImgs);
					indicePaginaReporte = 0;
					mostrarPaginaReporteActual();
					vista.getLblRepEstado().setText("Reporte listo: " + rep.getTitulo() + " ("
							+ paginasReporteActual.size() + " página(s))");
					setBotonesReporteDeshabilitados(false);
				});
			} catch (Exception ex) {
				Platform.runLater(() -> {
					setBotonesReporteDeshabilitados(false);
					vista.getLblRepEstado().setText("Error al generar reporte");
					mostrarAlerta(Alert.AlertType.ERROR, "Error JasperReports", ex.getMessage());
				});
			}
		});
		hilo.setDaemon(true);
		hilo.start();
	}

	private void setBotonesReporteDeshabilitados(boolean off) {
		vista.getBtnRepVistaPrevia().setDisable(off);
		vista.getBtnRepExportarPdf().setDisable(off);
		vista.getBtnRepJasperViewer().setDisable(off);
	}

	private void mostrarPaginaReporteActual() {
		if (paginasReporteActual.isEmpty()) {
			vista.getImgRepPreview().setImage(null);
			vista.getLblRepPagina().setText("Pág. 0 / 0");
		} else {
			if (indicePaginaReporte < 0) {
				indicePaginaReporte = 0;
			}
			if (indicePaginaReporte >= paginasReporteActual.size()) {
				indicePaginaReporte = paginasReporteActual.size() - 1;
			}
			vista.getImgRepPreview().setImage(paginasReporteActual.get(indicePaginaReporte));
			vista.getLblRepPagina()
					.setText("Pág. " + (indicePaginaReporte + 1) + " / " + paginasReporteActual.size());
			vista.getScrollRepPreview().setVvalue(0.0);
		}
		vista.getLblRepZoom().setText(Math.round(zoomReporte * 100) + "%");
		actualizarBotonesPaginacionReporte();
	}

	private void actualizarBotonesPaginacionReporte() {
		int total = paginasReporteActual.size();
		vista.getBtnRepPagAnt().setDisable(total <= 1 || indicePaginaReporte <= 0);
		vista.getBtnRepPagSig().setDisable(total <= 1 || indicePaginaReporte >= total - 1);
	}

	private void navegarPaginaReporte(int delta) {
		if (paginasReporteActual.isEmpty()) {
			return;
		}
		indicePaginaReporte += delta;
		mostrarPaginaReporteActual();
	}

	private void ajustarZoomReporte(float delta) {
		float nuevo = Math.max(0.6f, Math.min(2.0f, zoomReporte + delta));
		if (Math.abs(nuevo - zoomReporte) < 0.01f) {
			return;
		}
		zoomReporte = nuevo;
		vista.getLblRepZoom().setText(Math.round(zoomReporte * 100) + "%");
		if (jasperPrintActual != null) {
			try {
				List<BufferedImage> imgs = generadorReportes.renderizarPaginas(jasperPrintActual, zoomReporte);
				paginasReporteActual.clear();
				for (BufferedImage bi : imgs) {
					paginasReporteActual.add(SwingFXUtils.toFXImage(bi, null));
				}
				mostrarPaginaReporteActual();
			} catch (Exception ex) {
				mostrarAlerta(Alert.AlertType.ERROR, "Error de zoom", ex.getMessage());
			}
		}
	}

	private void exportarReportePdf() {
		ReporteBase rep = construirReporteConfigurado();
		if (rep == null) {
			return;
		}
		FileChooser chooser = new FileChooser();
		chooser.setTitle("Exportar reporte a PDF");
		String nombreSugerido = rep.getCodigo() + "_"
				+ rep.getTitulo().toLowerCase().replaceAll("[^a-z0-9]+", "_") + ".pdf";
		chooser.setInitialFileName(nombreSugerido);
		chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Documento PDF (*.pdf)", "*.pdf"));
		Window owner = vista.getPaneReportes().getScene() != null ? vista.getPaneReportes().getScene().getWindow()
				: null;
		File destino = chooser.showSaveDialog(owner);
		if (destino == null) {
			return;
		}

		setBotonesReporteDeshabilitados(true);
		vista.getLblRepEstado().setText("Exportando PDF de " + rep.getTitulo() + "...");

		Thread hilo = new Thread(() -> {
			try {
				JasperPrint jp = generadorReportes.generarJasperPrint(rep, datos);
				generadorReportes.exportarPdf(jp, destino);
				Platform.runLater(() -> {
					jasperPrintActual = jp;
					setBotonesReporteDeshabilitados(false);
					vista.getLblRepEstado().setText("PDF guardado: " + destino.getName());
					mostrarAlerta(Alert.AlertType.INFORMATION, "PDF exportado",
							"Reporte exportado correctamente en:\n" + destino.getAbsolutePath());
				});
			} catch (Exception ex) {
				Platform.runLater(() -> {
					setBotonesReporteDeshabilitados(false);
					vista.getLblRepEstado().setText("Error al exportar PDF");
					mostrarAlerta(Alert.AlertType.ERROR, "Error al exportar PDF", ex.getMessage());
				});
			}
		});
		hilo.setDaemon(true);
		hilo.start();
	}

	private void abrirJasperViewerExterno() {
		ReporteBase rep = construirReporteConfigurado();
		if (rep == null) {
			return;
		}
		setBotonesReporteDeshabilitados(true);
		vista.getLblRepEstado().setText("Abriendo JasperViewer...");

		Thread hilo = new Thread(() -> {
			try {
				JasperPrint jp = generadorReportes.generarJasperPrint(rep, datos);
				Platform.runLater(() -> {
					jasperPrintActual = jp;
					setBotonesReporteDeshabilitados(false);
					vista.getLblRepEstado().setText("JasperViewer abierto para: " + rep.getTitulo());
					SwingUtilities.invokeLater(() -> JasperViewer.viewReport(jp, false));
				});
			} catch (Exception ex) {
				Platform.runLater(() -> {
					setBotonesReporteDeshabilitados(false);
					vista.getLblRepEstado().setText("Error al abrir JasperViewer");
					mostrarAlerta(Alert.AlertType.ERROR, "Error JasperViewer", ex.getMessage());
				});
			}
		});
		hilo.setDaemon(true);
		hilo.start();
	}

	// ==================== ASISTENTE IA Y DETECCION OLLAMA ====================

	private void inicializarModuloIA() {
		vista.getBtnIaVerificarConfig().setOnAction(e -> verificarOllamaInteractivo());
		vista.getBtnIaResumenVentas().setOnAction(e -> ejecutarConsultaIA("RESUMEN", ""));
		vista.getBtnIaReabastecimiento().setOnAction(e -> ejecutarConsultaIA("REABASTECIMIENTO", ""));
		vista.getBtnIaCombos().setOnAction(e -> ejecutarConsultaIA("COMBOS", ""));
		vista.getBtnIaLimpiarChat().setOnAction(e -> reiniciarChatIA());
		vista.getBtnIaEnviar().setOnAction(e -> {
			String pregunta = vista.getTxtIaPregunta().getText().trim();
			if (!pregunta.isEmpty()) {
				vista.getTxtIaPregunta().clear();
				ejecutarConsultaIA("LIBRE", pregunta);
			}
		});
		vista.getTxtIaPregunta().setOnAction(e -> vista.getBtnIaEnviar().fire());
		reiniciarChatIA();
		actualizarBadgeEstadoIA();
	}

	private void reiniciarChatIA() {
		vista.getBoxIaMensajes().getChildren().clear();
		vista.getLblIaEstadoConsulta().setText("Listo para consultar");
		agregarBurbujaChat(false, "Asistente Ferny´s dice:",
				"Hola. Puedes usar los botones rápidos de arriba o escribirme cualquier duda sobre ventas, inventario, devoluciones o combos de Ferny's Pizza.");
	}

	private void verificarOllamaAlIniciar() {
		Thread hilo = new Thread(() -> {
			ServicioIA.EstadoOllama estado = servicioIA.verificarEntorno();
			Platform.runLater(() -> {
				aplicarBadgeEstadoIA(estado);
				if (!estado.isListo()) {
					mostrarDialogoUnificadoInstalacionIA(estado);
				}
			});
		});
		hilo.setDaemon(true);
		hilo.start();
	}

	private void verificarOllamaInteractivo() {
		vista.getLblIaEstadoModelo().setText("Verificando entorno IA...");
		Thread hilo = new Thread(() -> {
			ServicioIA.EstadoOllama estado = servicioIA.verificarEntorno();
			Platform.runLater(() -> {
				aplicarBadgeEstadoIA(estado);
				if (estado.isListo()) {
					mostrarAlerta(Alert.AlertType.INFORMATION, "Asistente de IA listo",
							"Ollama y el modelo local " + ServicioIA.MODELO_PRINCIPAL
									+ " están instalados y listos para usarse.");
				} else {
					mostrarDialogoUnificadoInstalacionIA(estado);
				}
			});
		});
		hilo.setDaemon(true);
		hilo.start();
	}

	private void actualizarBadgeEstadoIA() {
		Thread hilo = new Thread(() -> {
			ServicioIA.EstadoOllama estado = servicioIA.verificarEntorno();
			Platform.runLater(() -> aplicarBadgeEstadoIA(estado));
		});
		hilo.setDaemon(true);
		hilo.start();
	}

	private void aplicarBadgeEstadoIA(ServicioIA.EstadoOllama estado) {
		vista.getLblIaEstadoModelo().getStyleClass().removeAll("ok-banner", "warning-banner");
		if (estado != null && estado.isListo() && estado.isServicioActivo()) {
			vista.getLblIaEstadoModelo().setText("Ollama Local Activo (" + ServicioIA.MODELO_PRINCIPAL + ")");
			vista.getLblIaEstadoModelo().getStyleClass().add("ok-banner");
		} else if (estado != null && estado.isOllamaInstalado() && !estado.isModeloInstalado()) {
			vista.getLblIaEstadoModelo().setText("Falta modelo " + ServicioIA.MODELO_PRINCIPAL + " (Modo Respaldo Java)");
			vista.getLblIaEstadoModelo().getStyleClass().add("warning-banner");
		} else {
			vista.getLblIaEstadoModelo().setText("Sin Ollama local (Modo Respaldo Java)");
			vista.getLblIaEstadoModelo().getStyleClass().add("warning-banner");
		}
	}

	private void mostrarDialogoUnificadoInstalacionIA(ServicioIA.EstadoOllama estado) {
		String faltante;
		if (!estado.isOllamaInstalado()) {
			faltante = "No se encontró Ollama ni el modelo local " + ServicioIA.MODELO_PRINCIPAL + " en este equipo.";
		} else {
			faltante = "Ollama está instalado, pero falta descargar el modelo local " + ServicioIA.MODELO_PRINCIPAL + ".";
		}

		Alert dialogo = new Alert(Alert.AlertType.CONFIRMATION);
		dialogo.setTitle("Asistente de Inteligencia Artificial — Configuración");
		dialogo.setHeaderText("Se requiere Ollama y el modelo local " + ServicioIA.MODELO_PRINCIPAL);
		dialogo.setContentText(faltante
				+ "\n\n¿Deseas instalarlos ahora para aprovechar todas las funciones del Asistente de IA del Punto de Venta?\n\n"
				+ "Si decides continuar sin instalarlo, el sistema funcionará con normalidad usando el modo de análisis local integrado.");

		ButtonType btnInstalar = new ButtonType("Sí, instalar ahora", ButtonBar.ButtonData.YES);
		ButtonType btnContinuar = new ButtonType("Continuar sin IA local", ButtonBar.ButtonData.NO);
		dialogo.getButtonTypes().setAll(btnInstalar, btnContinuar);

		Optional<ButtonType> respuesta = dialogo.showAndWait();
		if (respuesta.isPresent() && respuesta.get() == btnInstalar) {
			servicioIA.lanzarInstalacionAsistida(estado);
		}
	}

	private void ejecutarConsultaIA(String tipo, String pregunta) {
		String mensajeUsuario;
		if ("RESUMEN".equals(tipo)) {
			mensajeUsuario = "Genera un resumen ejecutivo de ventas";
		} else if ("REABASTECIMIENTO".equals(tipo)) {
			mensajeUsuario = "Analiza inventario y sugiere reabastecimiento";
		} else if ("COMBOS".equals(tipo)) {
			mensajeUsuario = "Recomienda combos y promociones";
		} else {
			mensajeUsuario = pregunta;
		}
		agregarBurbujaChat(true, "Tú", mensajeUsuario);

		HBox filaPensando = crearIndicadorPensandoIA();
		vista.getBoxIaMensajes().getChildren().add(filaPensando);
		desplazarChatAlFinal();

		Timeline animacionPensando = iniciarAnimacionPensando(filaPensando);

		vista.getBtnIaResumenVentas().setDisable(true);
		vista.getBtnIaReabastecimiento().setDisable(true);
		vista.getBtnIaCombos().setDisable(true);
		vista.getBtnIaEnviar().setDisable(true);
		vista.getBtnIaLimpiarChat().setDisable(true);
		vista.getTxtIaPregunta().setDisable(true);
		vista.getLblIaEstadoConsulta().setText("Mensaje enviado — Pensando respuesta...");

		Thread hilo = new Thread(() -> {
			ServicioIA.RespuestaIA resp;
			if ("RESUMEN".equals(tipo)) {
				resp = servicioIA.generarResumenEjecutivo(datos);
			} else if ("REABASTECIMIENTO".equals(tipo)) {
				resp = servicioIA.generarSugerenciaReabastecimiento(datos);
			} else if ("COMBOS".equals(tipo)) {
				resp = servicioIA.generarRecomendacionCombos(datos);
			} else {
				resp = servicioIA.responderConsultaLibre(pregunta, datos);
			}

			Platform.runLater(() -> {
				animacionPensando.stop();
				vista.getBoxIaMensajes().getChildren().remove(filaPensando);
				vista.getBtnIaResumenVentas().setDisable(false);
				vista.getBtnIaReabastecimiento().setDisable(false);
				vista.getBtnIaCombos().setDisable(false);
				vista.getBtnIaEnviar().setDisable(false);
				vista.getBtnIaLimpiarChat().setDisable(false);
				vista.getTxtIaPregunta().setDisable(false);
				vista.getLblIaEstadoConsulta().setText("Respondido por: " + resp.getOrigen());
				agregarBurbujaChat(false, "Asistente Ferny´s dice:", resp.getContenido());
				vista.getTxtIaPregunta().requestFocus();
			});
		});
		hilo.setDaemon(true);
		hilo.start();
	}

	private StackPane crearAvatarAsistente() {
		if (avatarAsistenteIA == null) {
			try (InputStream is = getClass().getResourceAsStream("/application/Vista/avatar_asistente.png")) {
				if (is != null) {
					avatarAsistenteIA = new Image(is, 28, 28, true, true);
				}
			} catch (Exception e) {
			}
		}
		StackPane circulo = new StackPane();
		circulo.getStyleClass().add("chat-avatar-circle");
		if (avatarAsistenteIA != null) {
			ImageView iv = new ImageView(avatarAsistenteIA);
			iv.setFitWidth(24.0);
			iv.setFitHeight(24.0);
			iv.setPreserveRatio(true);
			circulo.getChildren().add(iv);
		}
		return circulo;
	}

	private HBox crearIndicadorPensandoIA() {
		Label lblAutor = new Label("Asistente Ferny´s dice:");
		lblAutor.getStyleClass().add("chat-author-bot");

		ProgressIndicator spinner = new ProgressIndicator();
		spinner.setPrefSize(18, 18);
		spinner.setMaxSize(18, 18);
		spinner.getStyleClass().add("chat-thinking-spinner");

		Label lblPensando = new Label("Pensando respuesta...");
		lblPensando.getStyleClass().add("chat-thinking-text");

		HBox contenido = new HBox(8.0, spinner, lblPensando);
		contenido.setAlignment(Pos.CENTER_LEFT);

		VBox burbuja = new VBox(4.0, lblAutor, contenido);
		burbuja.setMaxWidth(360);
		burbuja.getStyleClass().add("chat-bubble-bot");

		HBox fila = new HBox(8.0, crearAvatarAsistente(), burbuja);
		fila.setFillHeight(false);
		fila.setAlignment(Pos.BOTTOM_LEFT);
		HBox.setMargin(burbuja, new Insets(2, 0, 2, 0));
		fila.setUserData(lblPensando);
		return fila;
	}

	private Timeline iniciarAnimacionPensando(HBox filaPensando) {
		Label lblPensando = (Label) filaPensando.getUserData();
		final int[] paso = { 0 };
		Timeline timeline = new Timeline(new KeyFrame(Duration.millis(420), e -> {
			paso[0] = (paso[0] + 1) % 4;
			String puntos = ".".repeat(paso[0]);
			lblPensando.setText("Pensando respuesta" + puntos);
		}));
		timeline.setCycleCount(Animation.INDEFINITE);
		timeline.play();
		return timeline;
	}

	private void desplazarChatAlFinal() {
		Platform.runLater(() -> {
			vista.getBoxIaMensajes().applyCss();
			vista.getBoxIaMensajes().layout();
			vista.getScrollIaChat().setVvalue(1.0);
		});
	}

	private void agregarBurbujaChat(boolean esUsuario, String autor, String texto) {
		Label lblAutor = new Label(autor);
		lblAutor.getStyleClass().add(esUsuario ? "chat-author-user" : "chat-author-bot");

		Label lblTexto = new Label(texto);
		lblTexto.setWrapText(true);
		lblTexto.setMaxWidth(580);
		lblTexto.getStyleClass().add(esUsuario ? "chat-text-user" : "chat-text-bot");

		VBox burbuja = new VBox(4.0, lblAutor, lblTexto);
		burbuja.setMaxWidth(608);
		burbuja.getStyleClass().add(esUsuario ? "chat-bubble-user" : "chat-bubble-bot");

		HBox fila = esUsuario ? new HBox(burbuja) : new HBox(8.0, crearAvatarAsistente(), burbuja);
		fila.setFillHeight(false);
		fila.setAlignment(esUsuario ? Pos.CENTER_RIGHT : Pos.BOTTOM_LEFT);
		HBox.setMargin(burbuja, new Insets(2, 0, 2, 0));

		vista.getBoxIaMensajes().getChildren().add(fila);
		desplazarChatAlFinal();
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
