package application.Modelo;

import java.sql.Connection;
import java.sql.DriverManager;

public abstract class ConexionBD {
	private Connection conexion;
	private String url;
	private String usuario;
	private String password;

	public ConexionBD(String servidor, String baseDatos, String usuario, String password) {
		this.usuario = usuario;
		this.password = password;
		this.url = this.construirURL(servidor, baseDatos);
		conectar();
	}

	protected abstract String construirURL(String servidor, String baseDatos);

	private void conectar() {
		try {
			conexion = DriverManager.getConnection(url, usuario, password);
		} catch (Exception e) {
			System.err.println("Error al conectar a la BD: " + e.getMessage());
		}
	}

	public Connection getConexion() {
		return conexion;
	}

	public void cerrarConexion() {
		try {
			if (conexion != null && !conexion.isClosed()) {
				conexion.close();
			}
		} catch (Exception e) {
			System.err.println("Error al cerrar conexion: " + e.getMessage());
		}
	}
}
