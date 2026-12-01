package application;

import application.Controlador.CPrincipal;
import application.Controlador.CVista;
import application.Modelo.MDatos;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Principal {

	public static class AppFX extends Application {
		private MDatos datos;

		@Override
		public void start(Stage stage) throws Exception {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/Vista/Vista.fxml"));
			Parent root = loader.load();

			CVista vista = loader.getController();
			datos = new MDatos();
			new CPrincipal(vista, datos);

			stage.setTitle("Ferny's Pizza POS — Sistema de Punto de Venta");
			stage.setScene(new Scene(root, 1260, 780));
			stage.setMinWidth(1080);
			stage.setMinHeight(700);
			stage.show();
		}

		@Override
		public void stop() {
			if (datos != null) {
				datos.cerrar();
			}
		}
	}

	public static void main(String[] args) {
		Application.launch(AppFX.class, args);
	}
}
