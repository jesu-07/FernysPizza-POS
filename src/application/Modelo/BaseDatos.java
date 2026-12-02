package application.Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;

public class BaseDatos {
	private Connection conexion;

	public BaseDatos(Connection conexion) {
		this.conexion = conexion;
	}

	public Connection getConexion() {
		return conexion;
	}

	public ArrayList<String[]> consultar(String tabla, String campos, String condicion) {
		ArrayList<String[]> resultados = new ArrayList<>();
		if (conexion == null) {
			return resultados;
		}
		String consulta = (campos == null || campos.trim().isEmpty()) ? "SELECT * FROM " + tabla
				: "SELECT " + campos + " FROM " + tabla;
		if (condicion != null && !condicion.trim().isEmpty()) {
			consulta += " WHERE " + condicion;
		}

		try (PreparedStatement stmt = conexion.prepareStatement(consulta); ResultSet rs = stmt.executeQuery()) {
			ResultSetMetaData rsmd = rs.getMetaData();
			int numColumnas = rsmd.getColumnCount();

			while (rs.next()) {
				String[] fila = new String[numColumnas];
				for (int i = 1; i <= numColumnas; i++) {
					fila[i - 1] = rs.getString(i);
				}
				resultados.add(fila);
			}
		} catch (Exception e) {
			System.err.println("Error al consultar registros: " + e.getMessage());
		}
		return resultados;
	}

	public ArrayList<String[]> consultarPorParametro(String tabla, String campoFiltro, String valor) {
		ArrayList<String[]> resultados = new ArrayList<>();
		if (conexion == null || valor == null) {
			return resultados;
		}
		String consulta = "SELECT * FROM " + tabla + " WHERE " + campoFiltro + " = ?";
		try (PreparedStatement ps = conexion.prepareStatement(consulta)) {
			ps.setString(1, valor);
			try (ResultSet rs = ps.executeQuery()) {
				int numColumnas = rs.getMetaData().getColumnCount();
				while (rs.next()) {
					String[] fila = new String[numColumnas];
					for (int i = 1; i <= numColumnas; i++) {
						fila[i - 1] = rs.getString(i);
					}
					resultados.add(fila);
				}
			}
		} catch (Exception e) {
			System.err.println("Error al consultar por parametro: " + e.getMessage());
		}
		return resultados;
	}

	public void insertar(String tabla, String campos, String[] valores) {
		if (conexion == null || valores == null || valores.length == 0) {
			return;
		}
		StringBuilder marcadores = new StringBuilder("?");
		for (int i = 1; i < valores.length; i++) {
			marcadores.append(",?");
		}
		String instruccion = "INSERT INTO " + tabla + " (" + campos + ") VALUES (" + marcadores.toString() + ")";
		try (PreparedStatement ps = conexion.prepareStatement(instruccion)) {
			for (int i = 0; i < valores.length; i++) {
				ps.setString(i + 1, valores[i]);
			}
			ps.executeUpdate();
		} catch (Exception e) {
			System.err.println("Error al insertar registro: " + e.getMessage());
		}
	}

	public int insertarYObtenerId(String tabla, String campos, Object[] valores) {
		if (conexion == null || valores == null || valores.length == 0) {
			return -1;
		}
		StringBuilder marcadores = new StringBuilder("?");
		for (int i = 1; i < valores.length; i++) {
			marcadores.append(",?");
		}
		String instruccion = "INSERT INTO " + tabla + " (" + campos + ") VALUES (" + marcadores.toString() + ")";
		try (PreparedStatement ps = conexion.prepareStatement(instruccion, Statement.RETURN_GENERATED_KEYS)) {
			asignarParametros(ps, valores);
			ps.executeUpdate();
			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next()) {
					return rs.getInt(1);
				}
			}
		} catch (Exception e) {
			System.err.println("Error al insertar y obtener ID: " + e.getMessage());
		}
		return -1;
	}

	public boolean ejecutarActualizacion(String instruccion, Object... parametros) {
		if (conexion == null) {
			return false;
		}
		try (PreparedStatement ps = conexion.prepareStatement(instruccion)) {
			asignarParametros(ps, parametros);
			ps.executeUpdate();
			return true;
		} catch (Exception e) {
			System.err.println("Error al ejecutar actualizacion: " + e.getMessage());
			return false;
		}
	}

	public ArrayList<String[]> consultarSql(String instruccion, Object... parametros) {
		ArrayList<String[]> resultados = new ArrayList<>();
		if (conexion == null) {
			return resultados;
		}
		try (PreparedStatement ps = conexion.prepareStatement(instruccion)) {
			asignarParametros(ps, parametros);
			try (ResultSet rs = ps.executeQuery()) {
				int numColumnas = rs.getMetaData().getColumnCount();
				while (rs.next()) {
					String[] fila = new String[numColumnas];
					for (int i = 1; i <= numColumnas; i++) {
						fila[i - 1] = rs.getString(i);
					}
					resultados.add(fila);
				}
			}
		} catch (Exception e) {
			System.err.println("Error al consultar SQL: " + e.getMessage());
		}
		return resultados;
	}

	private void asignarParametros(PreparedStatement ps, Object[] parametros) throws SQLException {
		if (parametros == null) {
			return;
		}
		for (int i = 0; i < parametros.length; i++) {
			if (parametros[i] == null) {
				ps.setNull(i + 1, Types.NULL);
			} else {
				ps.setObject(i + 1, parametros[i]);
			}
		}
	}

	public void eliminar(String tabla, String campo, String valor) {
		if (conexion == null) {
			return;
		}
		String comando = "DELETE FROM " + tabla + " WHERE " + campo + " = ?";
		try (PreparedStatement ps = conexion.prepareStatement(comando)) {
			ps.setString(1, valor);
			ps.executeUpdate();
		} catch (Exception e) {
			System.err.println("Error al eliminar registro: " + e.getMessage());
		}
	}
}
