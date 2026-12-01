package application.Modelo;

import java.util.List;

public interface GestionDatos<T> {
	List<T> listarTodos();
	T buscarPorId(int id);
	boolean desactivar(int id);
}
