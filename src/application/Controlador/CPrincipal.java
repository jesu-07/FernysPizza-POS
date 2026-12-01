package application.Controlador;

import application.Modelo.MDatos;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

public class CPrincipal {
	private CVista vista;
	private MDatos datos;
	private Button[] botonesNav;
	private VBox[] paneles;

	public CPrincipal(CVista vista, MDatos datos) {
		this.vista = vista;
		this.datos = datos;
		inicializarNavegacion();
		actualizarEstadoInicial();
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
			vista.getLblTotalCategorias().setText(String.valueOf(datos.contarRegistros("categorias")));
			vista.getLblTotalSubcategorias().setText(String.valueOf(datos.contarRegistros("subcategorias")));
			vista.getLblTotalProductos().setText(String.valueOf(datos.contarRegistros("productos")));
		} else {
			vista.getLblEstadoConexion().setText("Access: Sin conexion");
			vista.getLblEstadoConexion().getStyleClass().removeAll("badge-conexion", "badge-conexion-error");
			vista.getLblEstadoConexion().getStyleClass().add("badge-conexion-error");
		}
	}
}
