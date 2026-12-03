package application.Controlador;

import application.Modelo.Categoria;
import application.Modelo.DetalleDevolucion;
import application.Modelo.DetalleVenta;
import application.Modelo.Devolucion;
import application.Modelo.ExtraCatalogo;
import application.Modelo.Insumo;
import application.Modelo.MovimientoInventario;
import application.Modelo.PagoCotejo;
import application.Modelo.Producto;
import application.Modelo.ProductoTamano;
import application.Modelo.RecetaInsumo;
import application.Modelo.Repartidor;
import application.Modelo.ReporteBase;
import application.Modelo.Subcategoria;
import application.Modelo.TurnoCorte;
import application.Modelo.Venta;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class CVista {
	@FXML
	private Label lblEstadoTurno;
	@FXML
	private Label lblEstadoConexion;
	@FXML
	private Label lblTotalCategorias;
	@FXML
	private Label lblTotalSubcategorias;
	@FXML
	private Label lblTotalProductos;
	@FXML
	private Label lblInicioTurnoDetalle;
	@FXML
	private Label lblInicioVentasTurno;
	@FXML
	private Button btnInicioAbrirTurno;
	@FXML
	private Button btnInicioIrCorte;

	@FXML
	private Button btnNavInicio;
	@FXML
	private Button btnNavDomicilio;
	@FXML
	private Button btnNavLocal;
	@FXML
	private Button btnNavCotejo;
	@FXML
	private Button btnNavDevoluciones;
	@FXML
	private Button btnNavProductos;
	@FXML
	private Button btnNavInventario;
	@FXML
	private Button btnNavCortes;
	@FXML
	private Button btnNavReportes;
	@FXML
	private Button btnNavIA;

	@FXML
	private VBox paneInicio;
	@FXML
	private VBox paneDomicilio;
	@FXML
	private VBox paneLocal;
	@FXML
	private VBox paneCotejo;
	@FXML
	private VBox paneDevoluciones;
	@FXML
	private VBox paneProductos;
	@FXML
	private VBox paneInventario;
	@FXML
	private VBox paneCortes;
	@FXML
	private VBox paneReportes;
	@FXML
	private VBox paneIA;

	// --- Tab Productos y Tamanos ---
	@FXML
	private TextField txtBuscarProducto;
	@FXML
	private ComboBox<Categoria> cmbFiltroCategoria;
	@FXML
	private ComboBox<Subcategoria> cmbFiltroSubcategoria;
	@FXML
	private CheckBox chkMostrarInactivosProd;
	@FXML
	private Button btnRefrescarProductos;

	@FXML
	private TableView<Producto> tblProductos;
	@FXML
	private TableColumn<Producto, Number> colProdId;
	@FXML
	private TableColumn<Producto, String> colProdSku;
	@FXML
	private TableColumn<Producto, String> colProdNombre;
	@FXML
	private TableColumn<Producto, String> colProdSubcat;
	@FXML
	private TableColumn<Producto, String> colProdPrecio;
	@FXML
	private TableColumn<Producto, Number> colProdStock;
	@FXML
	private TableColumn<Producto, String> colProdEstado;

	@FXML
	private ImageView imgPreviewProducto;
	@FXML
	private TextField txtProdImagen;
	@FXML
	private Button btnSeleccionarImagen;
	@FXML
	private TextField txtProdSku;
	@FXML
	private TextField txtProdNombre;
	@FXML
	private TextArea txtProdDescripcion;
	@FXML
	private ComboBox<Categoria> cmbProdCategoria;
	@FXML
	private ComboBox<Subcategoria> cmbProdSubcategoria;
	@FXML
	private TextField txtProdPrecioCompra;
	@FXML
	private TextField txtProdPrecioVenta;
	@FXML
	private TextField txtProdUnidad;
	@FXML
	private TextField txtProdStockActual;
	@FXML
	private TextField txtProdStockMinimo;
	@FXML
	private Button btnProdNuevo;
	@FXML
	private Button btnProdGuardar;
	@FXML
	private Button btnProdBajaLogica;

	@FXML
	private TableView<ProductoTamano> tblTamanos;
	@FXML
	private TableColumn<ProductoTamano, String> colTamNombre;
	@FXML
	private TableColumn<ProductoTamano, String> colTamPrecio;
	@FXML
	private TableColumn<ProductoTamano, String> colTamEstado;
	@FXML
	private ComboBox<String> cmbTamanoNombre;
	@FXML
	private TextField txtTamanoPrecio;
	@FXML
	private Button btnTamanoGuardar;
	@FXML
	private Button btnTamanoBaja;

	// --- Tab Categorias y Subcategorias ---
	@FXML
	private CheckBox chkMostrarInactivasCat;
	@FXML
	private TableView<Categoria> tblCategorias;
	@FXML
	private TableColumn<Categoria, Number> colCatId;
	@FXML
	private TableColumn<Categoria, String> colCatNombre;
	@FXML
	private TableColumn<Categoria, Number> colCatSubCount;
	@FXML
	private TableColumn<Categoria, String> colCatEstado;
	@FXML
	private Label lblAvisoSubcategorias;
	@FXML
	private TextField txtCatNombre;
	@FXML
	private TextField txtCatDescripcion;
	@FXML
	private Button btnCatNuevo;
	@FXML
	private Button btnCatGuardar;
	@FXML
	private Button btnCatBajaLogica;

	@FXML
	private CheckBox chkMostrarInactivasSub;
	@FXML
	private TableView<Subcategoria> tblSubcategorias;
	@FXML
	private TableColumn<Subcategoria, Number> colSubId;
	@FXML
	private TableColumn<Subcategoria, String> colSubCategoria;
	@FXML
	private TableColumn<Subcategoria, String> colSubNombre;
	@FXML
	private TableColumn<Subcategoria, String> colSubEstado;
	@FXML
	private ComboBox<Categoria> cmbSubCategoriaPadre;
	@FXML
	private TextField txtSubNombre;
	@FXML
	private TextField txtSubDescripcion;
	@FXML
	private Button btnSubNuevo;
	@FXML
	private Button btnSubGuardar;
	@FXML
	private Button btnSubBajaLogica;

	// --- Tab Extras de Pizza ---
	@FXML
	private CheckBox chkMostrarInactivosExt;
	@FXML
	private TableView<ExtraCatalogo> tblExtras;
	@FXML
	private TableColumn<ExtraCatalogo, Number> colExtId;
	@FXML
	private TableColumn<ExtraCatalogo, String> colExtNombre;
	@FXML
	private TableColumn<ExtraCatalogo, String> colExtTipo;
	@FXML
	private TableColumn<ExtraCatalogo, String> colExtGrande;
	@FXML
	private TableColumn<ExtraCatalogo, String> colExtFamiliar;
	@FXML
	private TableColumn<ExtraCatalogo, String> colExtJumbo;
	@FXML
	private TableColumn<ExtraCatalogo, String> colExtEstado;
	@FXML
	private TextField txtExtNombre;
	@FXML
	private TextField txtExtTipo;
	@FXML
	private TextField txtExtGrande;
	@FXML
	private TextField txtExtFamiliar;
	@FXML
	private TextField txtExtJumbo;
	@FXML
	private Button btnExtNuevo;
	@FXML
	private Button btnExtGuardar;
	@FXML
	private Button btnExtBajaLogica;

	// --- Tab Repartidores ---
	@FXML
	private CheckBox chkMostrarInactivosRep;
	@FXML
	private TableView<Repartidor> tblRepartidores;
	@FXML
	private TableColumn<Repartidor, Number> colRepId;
	@FXML
	private TableColumn<Repartidor, String> colRepNombre;
	@FXML
	private TableColumn<Repartidor, String> colRepTelefono;
	@FXML
	private TableColumn<Repartidor, String> colRepEstado;
	@FXML
	private TextField txtRepNombre;
	@FXML
	private TextField txtRepTelefono;
	@FXML
	private Button btnRepNuevo;
	@FXML
	private Button btnRepGuardar;
	@FXML
	private Button btnRepBajaLogica;

	// --- Getters generales y navegacion ---
	public Label getLblEstadoTurno() {
		return lblEstadoTurno;
	}

	public Label getLblEstadoConexion() {
		return lblEstadoConexion;
	}

	public Label getLblTotalCategorias() {
		return lblTotalCategorias;
	}

	public Label getLblTotalSubcategorias() {
		return lblTotalSubcategorias;
	}

	public Label getLblTotalProductos() {
		return lblTotalProductos;
	}

	public Button getBtnNavInicio() {
		return btnNavInicio;
	}

	public Button getBtnNavDomicilio() {
		return btnNavDomicilio;
	}

	public Button getBtnNavLocal() {
		return btnNavLocal;
	}

	public Button getBtnNavCotejo() {
		return btnNavCotejo;
	}

	public Button getBtnNavDevoluciones() {
		return btnNavDevoluciones;
	}

	public Button getBtnNavProductos() {
		return btnNavProductos;
	}

	public Button getBtnNavInventario() {
		return btnNavInventario;
	}

	public Button getBtnNavCortes() {
		return btnNavCortes;
	}

	public Button getBtnNavReportes() {
		return btnNavReportes;
	}

	public Button getBtnNavIA() {
		return btnNavIA;
	}

	public VBox getPaneInicio() {
		return paneInicio;
	}

	public VBox getPaneDomicilio() {
		return paneDomicilio;
	}

	public VBox getPaneLocal() {
		return paneLocal;
	}

	public VBox getPaneCotejo() {
		return paneCotejo;
	}

	public VBox getPaneDevoluciones() {
		return paneDevoluciones;
	}

	public VBox getPaneProductos() {
		return paneProductos;
	}

	public VBox getPaneInventario() {
		return paneInventario;
	}

	public VBox getPaneCortes() {
		return paneCortes;
	}

	public VBox getPaneReportes() {
		return paneReportes;
	}

	public VBox getPaneIA() {
		return paneIA;
	}

	// --- Getters Productos ---
	public TextField getTxtBuscarProducto() {
		return txtBuscarProducto;
	}

	public ComboBox<Categoria> getCmbFiltroCategoria() {
		return cmbFiltroCategoria;
	}

	public ComboBox<Subcategoria> getCmbFiltroSubcategoria() {
		return cmbFiltroSubcategoria;
	}

	public CheckBox getChkMostrarInactivosProd() {
		return chkMostrarInactivosProd;
	}

	public Button getBtnRefrescarProductos() {
		return btnRefrescarProductos;
	}

	public TableView<Producto> getTblProductos() {
		return tblProductos;
	}

	public TableColumn<Producto, Number> getColProdId() {
		return colProdId;
	}

	public TableColumn<Producto, String> getColProdSku() {
		return colProdSku;
	}

	public TableColumn<Producto, String> getColProdNombre() {
		return colProdNombre;
	}

	public TableColumn<Producto, String> getColProdSubcat() {
		return colProdSubcat;
	}

	public TableColumn<Producto, String> getColProdPrecio() {
		return colProdPrecio;
	}

	public TableColumn<Producto, Number> getColProdStock() {
		return colProdStock;
	}

	public TableColumn<Producto, String> getColProdEstado() {
		return colProdEstado;
	}

	public ImageView getImgPreviewProducto() {
		return imgPreviewProducto;
	}

	public TextField getTxtProdImagen() {
		return txtProdImagen;
	}

	public Button getBtnSeleccionarImagen() {
		return btnSeleccionarImagen;
	}

	public TextField getTxtProdSku() {
		return txtProdSku;
	}

	public TextField getTxtProdNombre() {
		return txtProdNombre;
	}

	public TextArea getTxtProdDescripcion() {
		return txtProdDescripcion;
	}

	public ComboBox<Categoria> getCmbProdCategoria() {
		return cmbProdCategoria;
	}

	public ComboBox<Subcategoria> getCmbProdSubcategoria() {
		return cmbProdSubcategoria;
	}

	public TextField getTxtProdPrecioCompra() {
		return txtProdPrecioCompra;
	}

	public TextField getTxtProdPrecioVenta() {
		return txtProdPrecioVenta;
	}

	public TextField getTxtProdUnidad() {
		return txtProdUnidad;
	}

	public TextField getTxtProdStockActual() {
		return txtProdStockActual;
	}

	public TextField getTxtProdStockMinimo() {
		return txtProdStockMinimo;
	}

	public Button getBtnProdNuevo() {
		return btnProdNuevo;
	}

	public Button getBtnProdGuardar() {
		return btnProdGuardar;
	}

	public Button getBtnProdBajaLogica() {
		return btnProdBajaLogica;
	}

	public TableView<ProductoTamano> getTblTamanos() {
		return tblTamanos;
	}

	public TableColumn<ProductoTamano, String> getColTamNombre() {
		return colTamNombre;
	}

	public TableColumn<ProductoTamano, String> getColTamPrecio() {
		return colTamPrecio;
	}

	public TableColumn<ProductoTamano, String> getColTamEstado() {
		return colTamEstado;
	}

	public ComboBox<String> getCmbTamanoNombre() {
		return cmbTamanoNombre;
	}

	public TextField getTxtTamanoPrecio() {
		return txtTamanoPrecio;
	}

	public Button getBtnTamanoGuardar() {
		return btnTamanoGuardar;
	}

	public Button getBtnTamanoBaja() {
		return btnTamanoBaja;
	}

	// --- Getters Categorias y Subcategorias ---
	public CheckBox getChkMostrarInactivasCat() {
		return chkMostrarInactivasCat;
	}

	public TableView<Categoria> getTblCategorias() {
		return tblCategorias;
	}

	public TableColumn<Categoria, Number> getColCatId() {
		return colCatId;
	}

	public TableColumn<Categoria, String> getColCatNombre() {
		return colCatNombre;
	}

	public TableColumn<Categoria, Number> getColCatSubCount() {
		return colCatSubCount;
	}

	public TableColumn<Categoria, String> getColCatEstado() {
		return colCatEstado;
	}

	public Label getLblAvisoSubcategorias() {
		return lblAvisoSubcategorias;
	}

	public TextField getTxtCatNombre() {
		return txtCatNombre;
	}

	public TextField getTxtCatDescripcion() {
		return txtCatDescripcion;
	}

	public Button getBtnCatNuevo() {
		return btnCatNuevo;
	}

	public Button getBtnCatGuardar() {
		return btnCatGuardar;
	}

	public Button getBtnCatBajaLogica() {
		return btnCatBajaLogica;
	}

	public CheckBox getChkMostrarInactivasSub() {
		return chkMostrarInactivasSub;
	}

	public TableView<Subcategoria> getTblSubcategorias() {
		return tblSubcategorias;
	}

	public TableColumn<Subcategoria, Number> getColSubId() {
		return colSubId;
	}

	public TableColumn<Subcategoria, String> getColSubCategoria() {
		return colSubCategoria;
	}

	public TableColumn<Subcategoria, String> getColSubNombre() {
		return colSubNombre;
	}

	public TableColumn<Subcategoria, String> getColSubEstado() {
		return colSubEstado;
	}

	public ComboBox<Categoria> getCmbSubCategoriaPadre() {
		return cmbSubCategoriaPadre;
	}

	public TextField getTxtSubNombre() {
		return txtSubNombre;
	}

	public TextField getTxtSubDescripcion() {
		return txtSubDescripcion;
	}

	public Button getBtnSubNuevo() {
		return btnSubNuevo;
	}

	public Button getBtnSubGuardar() {
		return btnSubGuardar;
	}

	public Button getBtnSubBajaLogica() {
		return btnSubBajaLogica;
	}

	// --- Getters Extras ---
	public CheckBox getChkMostrarInactivosExt() {
		return chkMostrarInactivosExt;
	}

	public TableView<ExtraCatalogo> getTblExtras() {
		return tblExtras;
	}

	public TableColumn<ExtraCatalogo, Number> getColExtId() {
		return colExtId;
	}

	public TableColumn<ExtraCatalogo, String> getColExtNombre() {
		return colExtNombre;
	}

	public TableColumn<ExtraCatalogo, String> getColExtTipo() {
		return colExtTipo;
	}

	public TableColumn<ExtraCatalogo, String> getColExtGrande() {
		return colExtGrande;
	}

	public TableColumn<ExtraCatalogo, String> getColExtFamiliar() {
		return colExtFamiliar;
	}

	public TableColumn<ExtraCatalogo, String> getColExtJumbo() {
		return colExtJumbo;
	}

	public TableColumn<ExtraCatalogo, String> getColExtEstado() {
		return colExtEstado;
	}

	public TextField getTxtExtNombre() {
		return txtExtNombre;
	}

	public TextField getTxtExtTipo() {
		return txtExtTipo;
	}

	public TextField getTxtExtGrande() {
		return txtExtGrande;
	}

	public TextField getTxtExtFamiliar() {
		return txtExtFamiliar;
	}

	public TextField getTxtExtJumbo() {
		return txtExtJumbo;
	}

	public Button getBtnExtNuevo() {
		return btnExtNuevo;
	}

	public Button getBtnExtGuardar() {
		return btnExtGuardar;
	}

	public Button getBtnExtBajaLogica() {
		return btnExtBajaLogica;
	}

	// --- Getters Repartidores ---
	public CheckBox getChkMostrarInactivosRep() {
		return chkMostrarInactivosRep;
	}

	public TableView<Repartidor> getTblRepartidores() {
		return tblRepartidores;
	}

	public TableColumn<Repartidor, Number> getColRepId() {
		return colRepId;
	}

	public TableColumn<Repartidor, String> getColRepNombre() {
		return colRepNombre;
	}

	public TableColumn<Repartidor, String> getColRepTelefono() {
		return colRepTelefono;
	}

	public TableColumn<Repartidor, String> getColRepEstado() {
		return colRepEstado;
	}

	public TextField getTxtRepNombre() {
		return txtRepNombre;
	}

	public TextField getTxtRepTelefono() {
		return txtRepTelefono;
	}

	public Button getBtnRepNuevo() {
		return btnRepNuevo;
	}

	public Button getBtnRepGuardar() {
		return btnRepGuardar;
	}

	public Button getBtnRepBajaLogica() {
		return btnRepBajaLogica;
	}

	@FXML
	private DatePicker dpFechaCotejo;
	@FXML
	private Button btnCotejoHoy;
	@FXML
	private ComboBox<TurnoCorte> cmbTurnoCotejo;
	@FXML
	private Button btnRefrescarCotejo;
	@FXML
	private Label lblCotejoTotalTarjeta;
	@FXML
	private Label lblCotejoTotalTransfer;
	@FXML
	private Label lblCotejoTotalElectronico;
	@FXML
	private TextField txtTicketsFisicosTarjeta;
	@FXML
	private Label lblCotejoMatchTarjeta;
	@FXML
	private TextField txtTicketsFisicosTransfer;
	@FXML
	private Label lblCotejoMatchTransfer;
	@FXML
	private TableView<PagoCotejo> tblCotejoTarjeta;
	@FXML
	private TableColumn<PagoCotejo, String> colTarFolio;
	@FXML
	private TableColumn<PagoCotejo, String> colTarHora;
	@FXML
	private TableColumn<PagoCotejo, String> colTarCliente;
	@FXML
	private TableColumn<PagoCotejo, String> colTarCanal;
	@FXML
	private TableColumn<PagoCotejo, String> colTarMonto;
	@FXML
	private TableView<PagoCotejo> tblCotejoTransfer;
	@FXML
	private TableColumn<PagoCotejo, String> colTraFolio;
	@FXML
	private TableColumn<PagoCotejo, String> colTraHora;
	@FXML
	private TableColumn<PagoCotejo, String> colTraCliente;
	@FXML
	private TableColumn<PagoCotejo, String> colTraCanal;
	@FXML
	private TableColumn<PagoCotejo, String> colTraMonto;

	@FXML
	private TabPane tabPaneCortes;
	@FXML
	private VBox boxAbrirTurno;
	@FXML
	private TextField txtTurnoCajero;
	@FXML
	private TextField txtTurnoFondoInicial;
	@FXML
	private Button btnAbrirTurno;
	@FXML
	private HBox boxCerrarTurno;
	@FXML
	private Label lblTurnoInfoApertura;
	@FXML
	private Label lblTurnoPedidos;
	@FXML
	private Label lblTurnoFondoInicial;
	@FXML
	private Label lblTurnoVentasEfec;
	@FXML
	private Label lblTurnoVentasTarj;
	@FXML
	private Label lblTurnoVentasTransf;
	@FXML
	private Label lblTurnoDescuentos;
	@FXML
	private Label lblTurnoTotalVendido;
	@FXML
	private Label lblTurnoEfectivoAntesGastos;
	@FXML
	private Button btnRefrescarTurno;
	@FXML
	private TextField txtCorteFondoSiguiente;
	@FXML
	private TextField txtCorteGastos;
	@FXML
	private TextField txtCorteDetalleGastos;
	@FXML
	private TextField txtCorteEfectivoContado;
	@FXML
	private TextField txtCorteTarjetaCuaderno;
	@FXML
	private TextField txtCorteTransferCuaderno;
	@FXML
	private Label lblCorteEsperadoNeto;
	@FXML
	private Label lblCorteDiffEfectivo;
	@FXML
	private Label lblCorteDiffTarjeta;
	@FXML
	private Label lblCorteDiffTransfer;
	@FXML
	private Button btnCerrarTurno;
	@FXML
	private DatePicker dpFiltroCortes;
	@FXML
	private Button btnFiltrarCortes;
	@FXML
	private Button btnVerTodosCortes;
	@FXML
	private Button btnVerTicketCorte;
	@FXML
	private TableView<TurnoCorte> tblCortes;
	@FXML
	private TableColumn<TurnoCorte, Number> colCorteId;
	@FXML
	private TableColumn<TurnoCorte, String> colCorteFecha;
	@FXML
	private TableColumn<TurnoCorte, String> colCorteCajero;
	@FXML
	private TableColumn<TurnoCorte, String> colCorteFondo;
	@FXML
	private TableColumn<TurnoCorte, String> colCorteVendido;
	@FXML
	private TableColumn<TurnoCorte, String> colCorteGastos;
	@FXML
	private TableColumn<TurnoCorte, String> colCorteDiferencia;
	@FXML
	private TableColumn<TurnoCorte, String> colCorteEstado;
	@FXML
	private TextArea txtAreaCorteDetalle;

	@FXML
	private Label lblInvAlertaStockBajo;
	@FXML
	private Label lblInvTotalProductos;
	@FXML
	private Label lblInvTotalStockBajo;
	@FXML
	private Label lblInvTotalUnidades;
	@FXML
	private TabPane tabPaneInventario;
	@FXML
	private TextField txtInsBuscar;
	@FXML
	private ComboBox<String> cmbInsCategoria;
	@FXML
	private CheckBox chkInsSoloStockBajo;
	@FXML
	private Button btnInsRefrescar;
	@FXML
	private TableView<Insumo> tblInsExistencias;
	@FXML
	private TableColumn<Insumo, String> colInsSku;
	@FXML
	private TableColumn<Insumo, String> colInsNombre;
	@FXML
	private TableColumn<Insumo, String> colInsCategoria;
	@FXML
	private TableColumn<Insumo, String> colInsStock;
	@FXML
	private TableColumn<Insumo, String> colInsMinimo;
	@FXML
	private TableColumn<Insumo, String> colInsEstado;
	@FXML
	private Label lblInsSeleccionado;
	@FXML
	private Label lblInsStockInfo;
	@FXML
	private ComboBox<String> cmbInsTipoMovimiento;
	@FXML
	private Label lblInsTipoAyuda;
	@FXML
	private TextField txtInsCantidad;
	@FXML
	private ComboBox<String> cmbInsUnidadEntrada;
	@FXML
	private TextField txtInsMotivo;
	@FXML
	private Button btnInsAplicarMovimiento;
	@FXML
	private TextField txtInsNuevoStockMinimo;
	@FXML
	private Button btnInsActualizarMinimo;
	@FXML
	private TextField txtInvBuscar;
	@FXML
	private ComboBox<Categoria> cmbInvCategoria;
	@FXML
	private CheckBox chkInvSoloStockBajo;
	@FXML
	private Button btnInvRefrescar;
	@FXML
	private TableView<Producto> tblInvExistencias;
	@FXML
	private TableColumn<Producto, String> colInvSku;
	@FXML
	private TableColumn<Producto, String> colInvNombre;
	@FXML
	private TableColumn<Producto, String> colInvSubcategoria;
	@FXML
	private TableColumn<Producto, Number> colInvStockActual;
	@FXML
	private TableColumn<Producto, Number> colInvStockMinimo;
	@FXML
	private TableColumn<Producto, String> colInvUnidad;
	@FXML
	private TableColumn<Producto, String> colInvEstado;
	@FXML
	private Label lblInvProdSeleccionado;
	@FXML
	private Label lblInvStockInfo;
	@FXML
	private ComboBox<String> cmbInvTipoMovimiento;
	@FXML
	private Label lblInvTipoAyuda;
	@FXML
	private TextField txtInvCantidad;
	@FXML
	private TextField txtInvMotivo;
	@FXML
	private Button btnInvAplicarMovimiento;
	@FXML
	private TextField txtInvNuevoStockMinimo;
	@FXML
	private Button btnInvActualizarMinimo;
	@FXML
	private DatePicker dpInvFechaMov;
	@FXML
	private ComboBox<String> cmbInvFiltroTipo;
	@FXML
	private TextField txtInvFiltroProdMov;
	@FXML
	private Button btnInvFiltrarMov;
	@FXML
	private Button btnInvTodosMov;
	@FXML
	private TableView<MovimientoInventario> tblInvMovimientos;
	@FXML
	private TableColumn<MovimientoInventario, Number> colMovId;
	@FXML
	private TableColumn<MovimientoInventario, String> colMovFecha;
	@FXML
	private TableColumn<MovimientoInventario, String> colMovProducto;
	@FXML
	private TableColumn<MovimientoInventario, String> colMovTipo;
	@FXML
	private TableColumn<MovimientoInventario, Number> colMovCantidad;
	@FXML
	private TableColumn<MovimientoInventario, Number> colMovStockAnt;
	@FXML
	private TableColumn<MovimientoInventario, Number> colMovStockNuevo;
	@FXML
	private TableColumn<MovimientoInventario, String> colMovMotivo;

	@FXML
	private ComboBox<Producto> cmbRecProducto;
	@FXML
	private Label lblRecResumen;
	@FXML
	private Button btnRecRefrescar;
	@FXML
	private TableView<RecetaInsumo> tblRecetas;
	@FXML
	private TableColumn<RecetaInsumo, String> colRecInsumo;
	@FXML
	private TableColumn<RecetaInsumo, String> colRecUnidad;
	@FXML
	private TableColumn<RecetaInsumo, Number> colRecGrande;
	@FXML
	private TableColumn<RecetaInsumo, Number> colRecFamiliar;
	@FXML
	private TableColumn<RecetaInsumo, Number> colRecJumbo;
	@FXML
	private TableColumn<RecetaInsumo, Number> colRecUnica;
	@FXML
	private TableColumn<RecetaInsumo, String> colRecRol;
	@FXML
	private Label lblRecInsumoSel;
	@FXML
	private TextField txtRecGrande;
	@FXML
	private TextField txtRecFamiliar;
	@FXML
	private TextField txtRecJumbo;
	@FXML
	private TextField txtRecUnica;
	@FXML
	private Button btnRecGuardar;

	@FXML
	private CheckBox chkDomTicketImpreso;
	@FXML
	private TextField txtDomTelefono;
	@FXML
	private Button btnDomBuscarCliente;
	@FXML
	private TextField txtDomNombre;
	@FXML
	private TextField txtDomDireccion;
	@FXML
	private ComboBox<Repartidor> cmbDomRepartidor;
	@FXML
	private Label lblDomClienteSugerencia;
	@FXML
	private VBox boxDomicilioWorkspace;
	@FXML
	private TextField txtLocNombreMesa;
	@FXML
	private ComboBox<String> cmbLocModalidad;
	@FXML
	private VBox boxLocalWorkspace;
	@FXML
	private TabPane tabPaneVentas;
	@FXML
	private TextField txtPosBuscar;
	@FXML
	private ComboBox<Categoria> cmbPosCategoria;
	@FXML
	private Button btnPosLimpiarFiltro;
	@FXML
	private FlowPane flowPosCatalogo;
	@FXML
	private Button btnCarMas;
	@FXML
	private Button btnCarMenos;
	@FXML
	private Button btnCarQuitar;
	@FXML
	private Button btnCarVaciar;
	@FXML
	private TableView<DetalleVenta> tblPosCarrito;
	@FXML
	private TableColumn<DetalleVenta, String> colCarProducto;
	@FXML
	private TableColumn<DetalleVenta, String> colCarTamano;
	@FXML
	private TableColumn<DetalleVenta, Number> colCarCant;
	@FXML
	private TableColumn<DetalleVenta, String> colCarSubtotal;
	@FXML
	private TextField txtPosDescuento;
	@FXML
	private CheckBox chkPosAplicarIva;
	@FXML
	private Label lblPosSubtotal;
	@FXML
	private Label lblPosIva;
	@FXML
	private Label lblPosTotal;
	@FXML
	private TextField txtPosPagoEfectivo;
	@FXML
	private TextField txtPosPagoTarjeta;
	@FXML
	private TextField txtPosPagoTransfer;
	@FXML
	private Label lblPosCambio;
	@FXML
	private Button btnPosConfirmarVenta;
	@FXML
	private DatePicker dpVenFecha;
	@FXML
	private Button btnVenHoy;
	@FXML
	private TextField txtVenBuscar;
	@FXML
	private Button btnVenFiltrar;
	@FXML
	private Button btnVenVerTicket;
	@FXML
	private Button btnVenCancelar;
	@FXML
	private TableView<Venta> tblVentasHistorial;
	@FXML
	private TableColumn<Venta, String> colVenFolio;
	@FXML
	private TableColumn<Venta, String> colVenFecha;
	@FXML
	private TableColumn<Venta, String> colVenCanal;
	@FXML
	private TableColumn<Venta, String> colVenCliente;
	@FXML
	private TableColumn<Venta, String> colVenMetodo;
	@FXML
	private TableColumn<Venta, String> colVenTotal;
	@FXML
	private TableColumn<Venta, String> colVenEstado;

	public Label getLblInicioTurnoDetalle() {
		return lblInicioTurnoDetalle;
	}

	public Label getLblInicioVentasTurno() {
		return lblInicioVentasTurno;
	}

	public Button getBtnInicioAbrirTurno() {
		return btnInicioAbrirTurno;
	}

	public Button getBtnInicioIrCorte() {
		return btnInicioIrCorte;
	}

	public DatePicker getDpFechaCotejo() {
		return dpFechaCotejo;
	}

	public Button getBtnCotejoHoy() {
		return btnCotejoHoy;
	}

	public ComboBox<TurnoCorte> getCmbTurnoCotejo() {
		return cmbTurnoCotejo;
	}

	public Button getBtnRefrescarCotejo() {
		return btnRefrescarCotejo;
	}

	public Label getLblCotejoTotalTarjeta() {
		return lblCotejoTotalTarjeta;
	}

	public Label getLblCotejoTotalTransfer() {
		return lblCotejoTotalTransfer;
	}

	public Label getLblCotejoTotalElectronico() {
		return lblCotejoTotalElectronico;
	}

	public TextField getTxtTicketsFisicosTarjeta() {
		return txtTicketsFisicosTarjeta;
	}

	public Label getLblCotejoMatchTarjeta() {
		return lblCotejoMatchTarjeta;
	}

	public TextField getTxtTicketsFisicosTransfer() {
		return txtTicketsFisicosTransfer;
	}

	public Label getLblCotejoMatchTransfer() {
		return lblCotejoMatchTransfer;
	}

	public TableView<PagoCotejo> getTblCotejoTarjeta() {
		return tblCotejoTarjeta;
	}

	public TableColumn<PagoCotejo, String> getColTarFolio() {
		return colTarFolio;
	}

	public TableColumn<PagoCotejo, String> getColTarHora() {
		return colTarHora;
	}

	public TableColumn<PagoCotejo, String> getColTarCliente() {
		return colTarCliente;
	}

	public TableColumn<PagoCotejo, String> getColTarCanal() {
		return colTarCanal;
	}

	public TableColumn<PagoCotejo, String> getColTarMonto() {
		return colTarMonto;
	}

	public TableView<PagoCotejo> getTblCotejoTransfer() {
		return tblCotejoTransfer;
	}

	public TableColumn<PagoCotejo, String> getColTraFolio() {
		return colTraFolio;
	}

	public TableColumn<PagoCotejo, String> getColTraHora() {
		return colTraHora;
	}

	public TableColumn<PagoCotejo, String> getColTraCliente() {
		return colTraCliente;
	}

	public TableColumn<PagoCotejo, String> getColTraCanal() {
		return colTraCanal;
	}

	public TableColumn<PagoCotejo, String> getColTraMonto() {
		return colTraMonto;
	}

	public TabPane getTabPaneCortes() {
		return tabPaneCortes;
	}

	public VBox getBoxAbrirTurno() {
		return boxAbrirTurno;
	}

	public TextField getTxtTurnoCajero() {
		return txtTurnoCajero;
	}

	public TextField getTxtTurnoFondoInicial() {
		return txtTurnoFondoInicial;
	}

	public Button getBtnAbrirTurno() {
		return btnAbrirTurno;
	}

	public HBox getBoxCerrarTurno() {
		return boxCerrarTurno;
	}

	public Label getLblTurnoInfoApertura() {
		return lblTurnoInfoApertura;
	}

	public Label getLblTurnoPedidos() {
		return lblTurnoPedidos;
	}

	public Label getLblTurnoFondoInicial() {
		return lblTurnoFondoInicial;
	}

	public Label getLblTurnoVentasEfec() {
		return lblTurnoVentasEfec;
	}

	public Label getLblTurnoVentasTarj() {
		return lblTurnoVentasTarj;
	}

	public Label getLblTurnoVentasTransf() {
		return lblTurnoVentasTransf;
	}

	public Label getLblTurnoDescuentos() {
		return lblTurnoDescuentos;
	}

	public Label getLblTurnoTotalVendido() {
		return lblTurnoTotalVendido;
	}

	public Label getLblTurnoEfectivoAntesGastos() {
		return lblTurnoEfectivoAntesGastos;
	}

	public Button getBtnRefrescarTurno() {
		return btnRefrescarTurno;
	}

	public TextField getTxtCorteFondoSiguiente() {
		return txtCorteFondoSiguiente;
	}

	public TextField getTxtCorteGastos() {
		return txtCorteGastos;
	}

	public TextField getTxtCorteDetalleGastos() {
		return txtCorteDetalleGastos;
	}

	public TextField getTxtCorteEfectivoContado() {
		return txtCorteEfectivoContado;
	}

	public TextField getTxtCorteTarjetaCuaderno() {
		return txtCorteTarjetaCuaderno;
	}

	public TextField getTxtCorteTransferCuaderno() {
		return txtCorteTransferCuaderno;
	}

	public Label getLblCorteEsperadoNeto() {
		return lblCorteEsperadoNeto;
	}

	public Label getLblCorteDiffEfectivo() {
		return lblCorteDiffEfectivo;
	}

	public Label getLblCorteDiffTarjeta() {
		return lblCorteDiffTarjeta;
	}

	public Label getLblCorteDiffTransfer() {
		return lblCorteDiffTransfer;
	}

	public Button getBtnCerrarTurno() {
		return btnCerrarTurno;
	}

	public DatePicker getDpFiltroCortes() {
		return dpFiltroCortes;
	}

	public Button getBtnFiltrarCortes() {
		return btnFiltrarCortes;
	}

	public Button getBtnVerTodosCortes() {
		return btnVerTodosCortes;
	}

	public Button getBtnVerTicketCorte() {
		return btnVerTicketCorte;
	}

	public TableView<TurnoCorte> getTblCortes() {
		return tblCortes;
	}

	public TableColumn<TurnoCorte, Number> getColCorteId() {
		return colCorteId;
	}

	public TableColumn<TurnoCorte, String> getColCorteFecha() {
		return colCorteFecha;
	}

	public TableColumn<TurnoCorte, String> getColCorteCajero() {
		return colCorteCajero;
	}

	public TableColumn<TurnoCorte, String> getColCorteFondo() {
		return colCorteFondo;
	}

	public TableColumn<TurnoCorte, String> getColCorteVendido() {
		return colCorteVendido;
	}

	public TableColumn<TurnoCorte, String> getColCorteGastos() {
		return colCorteGastos;
	}

	public TableColumn<TurnoCorte, String> getColCorteDiferencia() {
		return colCorteDiferencia;
	}

	public TableColumn<TurnoCorte, String> getColCorteEstado() {
		return colCorteEstado;
	}

	public TextArea getTxtAreaCorteDetalle() {
		return txtAreaCorteDetalle;
	}

	public Label getLblInvAlertaStockBajo() {
		return lblInvAlertaStockBajo;
	}

	public Label getLblInvTotalProductos() {
		return lblInvTotalProductos;
	}

	public Label getLblInvTotalStockBajo() {
		return lblInvTotalStockBajo;
	}

	public Label getLblInvTotalUnidades() {
		return lblInvTotalUnidades;
	}

	public TabPane getTabPaneInventario() {
		return tabPaneInventario;
	}

	public TextField getTxtInsBuscar() {
		return txtInsBuscar;
	}

	public ComboBox<String> getCmbInsCategoria() {
		return cmbInsCategoria;
	}

	public CheckBox getChkInsSoloStockBajo() {
		return chkInsSoloStockBajo;
	}

	public Button getBtnInsRefrescar() {
		return btnInsRefrescar;
	}

	public TableView<Insumo> getTblInsExistencias() {
		return tblInsExistencias;
	}

	public TableColumn<Insumo, String> getColInsSku() {
		return colInsSku;
	}

	public TableColumn<Insumo, String> getColInsNombre() {
		return colInsNombre;
	}

	public TableColumn<Insumo, String> getColInsCategoria() {
		return colInsCategoria;
	}

	public TableColumn<Insumo, String> getColInsStock() {
		return colInsStock;
	}

	public TableColumn<Insumo, String> getColInsMinimo() {
		return colInsMinimo;
	}

	public TableColumn<Insumo, String> getColInsEstado() {
		return colInsEstado;
	}

	public Label getLblInsSeleccionado() {
		return lblInsSeleccionado;
	}

	public Label getLblInsStockInfo() {
		return lblInsStockInfo;
	}

	public ComboBox<String> getCmbInsTipoMovimiento() {
		return cmbInsTipoMovimiento;
	}

	public Label getLblInsTipoAyuda() {
		return lblInsTipoAyuda;
	}

	public TextField getTxtInsCantidad() {
		return txtInsCantidad;
	}

	public ComboBox<String> getCmbInsUnidadEntrada() {
		return cmbInsUnidadEntrada;
	}

	public TextField getTxtInsMotivo() {
		return txtInsMotivo;
	}

	public Button getBtnInsAplicarMovimiento() {
		return btnInsAplicarMovimiento;
	}

	public TextField getTxtInsNuevoStockMinimo() {
		return txtInsNuevoStockMinimo;
	}

	public Button getBtnInsActualizarMinimo() {
		return btnInsActualizarMinimo;
	}

	public TextField getTxtInvBuscar() {
		return txtInvBuscar;
	}

	public ComboBox<Categoria> getCmbInvCategoria() {
		return cmbInvCategoria;
	}

	public CheckBox getChkInvSoloStockBajo() {
		return chkInvSoloStockBajo;
	}

	public Button getBtnInvRefrescar() {
		return btnInvRefrescar;
	}

	public TableView<Producto> getTblInvExistencias() {
		return tblInvExistencias;
	}

	public TableColumn<Producto, String> getColInvSku() {
		return colInvSku;
	}

	public TableColumn<Producto, String> getColInvNombre() {
		return colInvNombre;
	}

	public TableColumn<Producto, String> getColInvSubcategoria() {
		return colInvSubcategoria;
	}

	public TableColumn<Producto, Number> getColInvStockActual() {
		return colInvStockActual;
	}

	public TableColumn<Producto, Number> getColInvStockMinimo() {
		return colInvStockMinimo;
	}

	public TableColumn<Producto, String> getColInvUnidad() {
		return colInvUnidad;
	}

	public TableColumn<Producto, String> getColInvEstado() {
		return colInvEstado;
	}

	public Label getLblInvProdSeleccionado() {
		return lblInvProdSeleccionado;
	}

	public Label getLblInvStockInfo() {
		return lblInvStockInfo;
	}

	public ComboBox<String> getCmbInvTipoMovimiento() {
		return cmbInvTipoMovimiento;
	}

	public Label getLblInvTipoAyuda() {
		return lblInvTipoAyuda;
	}

	public TextField getTxtInvCantidad() {
		return txtInvCantidad;
	}

	public TextField getTxtInvMotivo() {
		return txtInvMotivo;
	}

	public Button getBtnInvAplicarMovimiento() {
		return btnInvAplicarMovimiento;
	}

	public TextField getTxtInvNuevoStockMinimo() {
		return txtInvNuevoStockMinimo;
	}

	public Button getBtnInvActualizarMinimo() {
		return btnInvActualizarMinimo;
	}

	public DatePicker getDpInvFechaMov() {
		return dpInvFechaMov;
	}

	public ComboBox<String> getCmbInvFiltroTipo() {
		return cmbInvFiltroTipo;
	}

	public TextField getTxtInvFiltroProdMov() {
		return txtInvFiltroProdMov;
	}

	public Button getBtnInvFiltrarMov() {
		return btnInvFiltrarMov;
	}

	public Button getBtnInvTodosMov() {
		return btnInvTodosMov;
	}

	public TableView<MovimientoInventario> getTblInvMovimientos() {
		return tblInvMovimientos;
	}

	public TableColumn<MovimientoInventario, Number> getColMovId() {
		return colMovId;
	}

	public TableColumn<MovimientoInventario, String> getColMovFecha() {
		return colMovFecha;
	}

	public TableColumn<MovimientoInventario, String> getColMovProducto() {
		return colMovProducto;
	}

	public TableColumn<MovimientoInventario, String> getColMovTipo() {
		return colMovTipo;
	}

	public TableColumn<MovimientoInventario, Number> getColMovCantidad() {
		return colMovCantidad;
	}

	public TableColumn<MovimientoInventario, Number> getColMovStockAnt() {
		return colMovStockAnt;
	}

	public TableColumn<MovimientoInventario, Number> getColMovStockNuevo() {
		return colMovStockNuevo;
	}

	public TableColumn<MovimientoInventario, String> getColMovMotivo() {
		return colMovMotivo;
	}

	public ComboBox<Producto> getCmbRecProducto() {
		return cmbRecProducto;
	}

	public Label getLblRecResumen() {
		return lblRecResumen;
	}

	public Button getBtnRecRefrescar() {
		return btnRecRefrescar;
	}

	public TableView<RecetaInsumo> getTblRecetas() {
		return tblRecetas;
	}

	public TableColumn<RecetaInsumo, String> getColRecInsumo() {
		return colRecInsumo;
	}

	public TableColumn<RecetaInsumo, String> getColRecUnidad() {
		return colRecUnidad;
	}

	public TableColumn<RecetaInsumo, Number> getColRecGrande() {
		return colRecGrande;
	}

	public TableColumn<RecetaInsumo, Number> getColRecFamiliar() {
		return colRecFamiliar;
	}

	public TableColumn<RecetaInsumo, Number> getColRecJumbo() {
		return colRecJumbo;
	}

	public TableColumn<RecetaInsumo, Number> getColRecUnica() {
		return colRecUnica;
	}

	public TableColumn<RecetaInsumo, String> getColRecRol() {
		return colRecRol;
	}

	public Label getLblRecInsumoSel() {
		return lblRecInsumoSel;
	}

	public TextField getTxtRecGrande() {
		return txtRecGrande;
	}

	public TextField getTxtRecFamiliar() {
		return txtRecFamiliar;
	}

	public TextField getTxtRecJumbo() {
		return txtRecJumbo;
	}

	public TextField getTxtRecUnica() {
		return txtRecUnica;
	}

	public Button getBtnRecGuardar() {
		return btnRecGuardar;
	}

	public CheckBox getChkDomTicketImpreso() {
		return chkDomTicketImpreso;
	}

	public TextField getTxtDomTelefono() {
		return txtDomTelefono;
	}

	public Button getBtnDomBuscarCliente() {
		return btnDomBuscarCliente;
	}

	public TextField getTxtDomNombre() {
		return txtDomNombre;
	}

	public TextField getTxtDomDireccion() {
		return txtDomDireccion;
	}

	public ComboBox<Repartidor> getCmbDomRepartidor() {
		return cmbDomRepartidor;
	}

	public Label getLblDomClienteSugerencia() {
		return lblDomClienteSugerencia;
	}

	public VBox getBoxDomicilioWorkspace() {
		return boxDomicilioWorkspace;
	}

	public TextField getTxtLocNombreMesa() {
		return txtLocNombreMesa;
	}

	public ComboBox<String> getCmbLocModalidad() {
		return cmbLocModalidad;
	}

	public VBox getBoxLocalWorkspace() {
		return boxLocalWorkspace;
	}

	public TabPane getTabPaneVentas() {
		return tabPaneVentas;
	}

	public TextField getTxtPosBuscar() {
		return txtPosBuscar;
	}

	public ComboBox<Categoria> getCmbPosCategoria() {
		return cmbPosCategoria;
	}

	public Button getBtnPosLimpiarFiltro() {
		return btnPosLimpiarFiltro;
	}

	public FlowPane getFlowPosCatalogo() {
		return flowPosCatalogo;
	}

	public Button getBtnCarMas() {
		return btnCarMas;
	}

	public Button getBtnCarMenos() {
		return btnCarMenos;
	}

	public Button getBtnCarQuitar() {
		return btnCarQuitar;
	}

	public Button getBtnCarVaciar() {
		return btnCarVaciar;
	}

	public TableView<DetalleVenta> getTblPosCarrito() {
		return tblPosCarrito;
	}

	public TableColumn<DetalleVenta, String> getColCarProducto() {
		return colCarProducto;
	}

	public TableColumn<DetalleVenta, String> getColCarTamano() {
		return colCarTamano;
	}

	public TableColumn<DetalleVenta, Number> getColCarCant() {
		return colCarCant;
	}

	public TableColumn<DetalleVenta, String> getColCarSubtotal() {
		return colCarSubtotal;
	}

	public TextField getTxtPosDescuento() {
		return txtPosDescuento;
	}

	public CheckBox getChkPosAplicarIva() {
		return chkPosAplicarIva;
	}

	public Label getLblPosSubtotal() {
		return lblPosSubtotal;
	}

	public Label getLblPosIva() {
		return lblPosIva;
	}

	public Label getLblPosTotal() {
		return lblPosTotal;
	}

	public TextField getTxtPosPagoEfectivo() {
		return txtPosPagoEfectivo;
	}

	public TextField getTxtPosPagoTarjeta() {
		return txtPosPagoTarjeta;
	}

	public TextField getTxtPosPagoTransfer() {
		return txtPosPagoTransfer;
	}

	public Label getLblPosCambio() {
		return lblPosCambio;
	}

	public Button getBtnPosConfirmarVenta() {
		return btnPosConfirmarVenta;
	}

	public DatePicker getDpVenFecha() {
		return dpVenFecha;
	}

	public Button getBtnVenHoy() {
		return btnVenHoy;
	}

	public TextField getTxtVenBuscar() {
		return txtVenBuscar;
	}

	public Button getBtnVenFiltrar() {
		return btnVenFiltrar;
	}

	public Button getBtnVenVerTicket() {
		return btnVenVerTicket;
	}

	public Button getBtnVenCancelar() {
		return btnVenCancelar;
	}

	public TableView<Venta> getTblVentasHistorial() {
		return tblVentasHistorial;
	}

	public TableColumn<Venta, String> getColVenFolio() {
		return colVenFolio;
	}

	public TableColumn<Venta, String> getColVenFecha() {
		return colVenFecha;
	}

	public TableColumn<Venta, String> getColVenCanal() {
		return colVenCanal;
	}

	public TableColumn<Venta, String> getColVenCliente() {
		return colVenCliente;
	}

	public TableColumn<Venta, String> getColVenMetodo() {
		return colVenMetodo;
	}

	public TableColumn<Venta, String> getColVenTotal() {
		return colVenTotal;
	}

	public TableColumn<Venta, String> getColVenEstado() {
		return colVenEstado;
	}

	@FXML
	private TabPane tabPaneDevoluciones;
	@FXML
	private DatePicker dpDevFecha;
	@FXML
	private Button btnDevHoy;
	@FXML
	private TextField txtDevBuscarVenta;
	@FXML
	private Button btnDevBuscar;
	@FXML
	private Button btnDevVerTodas;
	@FXML
	private TableView<Venta> tblDevVentas;
	@FXML
	private TableColumn<Venta, String> colDevVenFolio;
	@FXML
	private TableColumn<Venta, String> colDevVenFecha;
	@FXML
	private TableColumn<Venta, String> colDevVenCliente;
	@FXML
	private TableColumn<Venta, String> colDevVenCanal;
	@FXML
	private TableColumn<Venta, String> colDevVenTotal;
	@FXML
	private TableColumn<Venta, String> colDevVenEstado;
	@FXML
	private Label lblDevVentaSeleccionada;
	@FXML
	private CheckBox chkDevTotal;
	@FXML
	private TableView<DetalleDevolucion> tblDevLineas;
	@FXML
	private TableColumn<DetalleDevolucion, String> colDevLinProducto;
	@FXML
	private TableColumn<DetalleDevolucion, Number> colDevLinComprado;
	@FXML
	private TableColumn<DetalleDevolucion, Number> colDevLinYaDev;
	@FXML
	private TableColumn<DetalleDevolucion, Number> colDevLinDevolver;
	@FXML
	private TableColumn<DetalleDevolucion, String> colDevLinMonto;
	@FXML
	private HBox boxDevParcialControles;
	@FXML
	private TextField txtDevCantParcial;
	@FXML
	private Button btnDevAplicarCant;
	@FXML
	private Button btnDevTodaLinea;
	@FXML
	private Button btnDevCeroLinea;
	@FXML
	private TextField txtDevMotivo;
	@FXML
	private Label lblDevTotalAReembolsar;
	@FXML
	private Button btnDevConfirmar;
	@FXML
	private DatePicker dpDevHistFecha;
	@FXML
	private TextField txtDevHistBuscar;
	@FXML
	private Button btnDevHistFiltrar;
	@FXML
	private Button btnDevHistVerTodas;
	@FXML
	private Button btnDevReimprimirComprobante;
	@FXML
	private TableView<Devolucion> tblDevolucionesHist;
	@FXML
	private TableColumn<Devolucion, String> colDevHistFolio;
	@FXML
	private TableColumn<Devolucion, String> colDevHistFecha;
	@FXML
	private TableColumn<Devolucion, String> colDevHistVenta;
	@FXML
	private TableColumn<Devolucion, String> colDevHistCliente;
	@FXML
	private TableColumn<Devolucion, String> colDevHistTipo;
	@FXML
	private TableColumn<Devolucion, String> colDevHistTotal;
	@FXML
	private TableColumn<Devolucion, String> colDevHistMotivo;
	@FXML
	private TextArea txtAreaDevComprobante;

	@FXML
	private Label lblIaEstadoModelo;
	@FXML
	private Button btnIaVerificarConfig;
	@FXML
	private Button btnIaResumenVentas;
	@FXML
	private Button btnIaReabastecimiento;
	@FXML
	private Button btnIaCombos;
	@FXML
	private Label lblIaEstadoConsulta;
	@FXML
	private Button btnIaLimpiarChat;
	@FXML
	private ScrollPane scrollIaChat;
	@FXML
	private VBox boxIaMensajes;
	@FXML
	private TextField txtIaPregunta;
	@FXML
	private Button btnIaEnviar;

	@FXML
	private Label lblRepFiltroInfo;
	@FXML
	private ComboBox<ReporteBase> cmbRepTipo;
	@FXML
	private CheckBox chkRepSoloActivos;
	@FXML
	private ComboBox<Categoria> cmbRepCategoria;
	@FXML
	private ComboBox<Subcategoria> cmbRepSubcategoria;
	@FXML
	private TextField txtRepAnio;
	@FXML
	private DatePicker dpRepInicio;
	@FXML
	private DatePicker dpRepFin;
	@FXML
	private ComboBox<Venta> cmbRepVenta;
	@FXML
	private ComboBox<Devolucion> cmbRepDevolucion;
	@FXML
	private Button btnRepVistaPrevia;
	@FXML
	private Button btnRepExportarPdf;
	@FXML
	private Button btnRepJasperViewer;
	@FXML
	private Label lblRepEstado;
	@FXML
	private Button btnRepPagAnt;
	@FXML
	private Label lblRepPagina;
	@FXML
	private Button btnRepPagSig;
	@FXML
	private Button btnRepZoomMenos;
	@FXML
	private Label lblRepZoom;
	@FXML
	private Button btnRepZoomMas;
	@FXML
	private ScrollPane scrollRepPreview;
	@FXML
	private ImageView imgRepPreview;

	public TabPane getTabPaneDevoluciones() {
		return tabPaneDevoluciones;
	}

	public DatePicker getDpDevFecha() {
		return dpDevFecha;
	}

	public Button getBtnDevHoy() {
		return btnDevHoy;
	}

	public TextField getTxtDevBuscarVenta() {
		return txtDevBuscarVenta;
	}

	public Button getBtnDevBuscar() {
		return btnDevBuscar;
	}

	public Button getBtnDevVerTodas() {
		return btnDevVerTodas;
	}

	public TableView<Venta> getTblDevVentas() {
		return tblDevVentas;
	}

	public TableColumn<Venta, String> getColDevVenFolio() {
		return colDevVenFolio;
	}

	public TableColumn<Venta, String> getColDevVenFecha() {
		return colDevVenFecha;
	}

	public TableColumn<Venta, String> getColDevVenCliente() {
		return colDevVenCliente;
	}

	public TableColumn<Venta, String> getColDevVenCanal() {
		return colDevVenCanal;
	}

	public TableColumn<Venta, String> getColDevVenTotal() {
		return colDevVenTotal;
	}

	public TableColumn<Venta, String> getColDevVenEstado() {
		return colDevVenEstado;
	}

	public Label getLblDevVentaSeleccionada() {
		return lblDevVentaSeleccionada;
	}

	public CheckBox getChkDevTotal() {
		return chkDevTotal;
	}

	public TableView<DetalleDevolucion> getTblDevLineas() {
		return tblDevLineas;
	}

	public TableColumn<DetalleDevolucion, String> getColDevLinProducto() {
		return colDevLinProducto;
	}

	public TableColumn<DetalleDevolucion, Number> getColDevLinComprado() {
		return colDevLinComprado;
	}

	public TableColumn<DetalleDevolucion, Number> getColDevLinYaDev() {
		return colDevLinYaDev;
	}

	public TableColumn<DetalleDevolucion, Number> getColDevLinDevolver() {
		return colDevLinDevolver;
	}

	public TableColumn<DetalleDevolucion, String> getColDevLinMonto() {
		return colDevLinMonto;
	}

	public HBox getBoxDevParcialControles() {
		return boxDevParcialControles;
	}

	public TextField getTxtDevCantParcial() {
		return txtDevCantParcial;
	}

	public Button getBtnDevAplicarCant() {
		return btnDevAplicarCant;
	}

	public Button getBtnDevTodaLinea() {
		return btnDevTodaLinea;
	}

	public Button getBtnDevCeroLinea() {
		return btnDevCeroLinea;
	}

	public TextField getTxtDevMotivo() {
		return txtDevMotivo;
	}

	public Label getLblDevTotalAReembolsar() {
		return lblDevTotalAReembolsar;
	}

	public Button getBtnDevConfirmar() {
		return btnDevConfirmar;
	}

	public DatePicker getDpDevHistFecha() {
		return dpDevHistFecha;
	}

	public TextField getTxtDevHistBuscar() {
		return txtDevHistBuscar;
	}

	public Button getBtnDevHistFiltrar() {
		return btnDevHistFiltrar;
	}

	public Button getBtnDevHistVerTodas() {
		return btnDevHistVerTodas;
	}

	public Button getBtnDevReimprimirComprobante() {
		return btnDevReimprimirComprobante;
	}

	public TableView<Devolucion> getTblDevolucionesHist() {
		return tblDevolucionesHist;
	}

	public TableColumn<Devolucion, String> getColDevHistFolio() {
		return colDevHistFolio;
	}

	public TableColumn<Devolucion, String> getColDevHistFecha() {
		return colDevHistFecha;
	}

	public TableColumn<Devolucion, String> getColDevHistVenta() {
		return colDevHistVenta;
	}

	public TableColumn<Devolucion, String> getColDevHistCliente() {
		return colDevHistCliente;
	}

	public TableColumn<Devolucion, String> getColDevHistTipo() {
		return colDevHistTipo;
	}

	public TableColumn<Devolucion, String> getColDevHistTotal() {
		return colDevHistTotal;
	}

	public TableColumn<Devolucion, String> getColDevHistMotivo() {
		return colDevHistMotivo;
	}

	public TextArea getTxtAreaDevComprobante() {
		return txtAreaDevComprobante;
	}

	public Label getLblIaEstadoModelo() {
		return lblIaEstadoModelo;
	}

	public Button getBtnIaVerificarConfig() {
		return btnIaVerificarConfig;
	}

	public Button getBtnIaResumenVentas() {
		return btnIaResumenVentas;
	}

	public Button getBtnIaReabastecimiento() {
		return btnIaReabastecimiento;
	}

	public Button getBtnIaCombos() {
		return btnIaCombos;
	}

	public Label getLblIaEstadoConsulta() {
		return lblIaEstadoConsulta;
	}

	public Button getBtnIaLimpiarChat() {
		return btnIaLimpiarChat;
	}

	public ScrollPane getScrollIaChat() {
		return scrollIaChat;
	}

	public VBox getBoxIaMensajes() {
		return boxIaMensajes;
	}

	public TextField getTxtIaPregunta() {
		return txtIaPregunta;
	}

	public Button getBtnIaEnviar() {
		return btnIaEnviar;
	}

	public Label getLblRepFiltroInfo() {
		return lblRepFiltroInfo;
	}

	public ComboBox<ReporteBase> getCmbRepTipo() {
		return cmbRepTipo;
	}

	public CheckBox getChkRepSoloActivos() {
		return chkRepSoloActivos;
	}

	public ComboBox<Categoria> getCmbRepCategoria() {
		return cmbRepCategoria;
	}

	public ComboBox<Subcategoria> getCmbRepSubcategoria() {
		return cmbRepSubcategoria;
	}

	public TextField getTxtRepAnio() {
		return txtRepAnio;
	}

	public DatePicker getDpRepInicio() {
		return dpRepInicio;
	}

	public DatePicker getDpRepFin() {
		return dpRepFin;
	}

	public ComboBox<Venta> getCmbRepVenta() {
		return cmbRepVenta;
	}

	public ComboBox<Devolucion> getCmbRepDevolucion() {
		return cmbRepDevolucion;
	}

	public Button getBtnRepVistaPrevia() {
		return btnRepVistaPrevia;
	}

	public Button getBtnRepExportarPdf() {
		return btnRepExportarPdf;
	}

	public Button getBtnRepJasperViewer() {
		return btnRepJasperViewer;
	}

	public Label getLblRepEstado() {
		return lblRepEstado;
	}

	public Button getBtnRepPagAnt() {
		return btnRepPagAnt;
	}

	public Label getLblRepPagina() {
		return lblRepPagina;
	}

	public Button getBtnRepPagSig() {
		return btnRepPagSig;
	}

	public Button getBtnRepZoomMenos() {
		return btnRepZoomMenos;
	}

	public Label getLblRepZoom() {
		return lblRepZoom;
	}

	public Button getBtnRepZoomMas() {
		return btnRepZoomMas;
	}

	public ScrollPane getScrollRepPreview() {
		return scrollRepPreview;
	}

	public ImageView getImgRepPreview() {
		return imgRepPreview;
	}
}
