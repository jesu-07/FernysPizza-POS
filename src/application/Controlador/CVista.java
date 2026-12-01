package application.Controlador;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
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
}
