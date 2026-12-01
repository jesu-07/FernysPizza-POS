package application.Librerias;

import java.util.ArrayList;

public class ListCrud<T> {
	private ArrayList<T> elementos = new ArrayList<>();

	public void agregar(T item) {
		elementos.add(item);
	}

	public ArrayList<T> obtenerTodos() {
		return elementos;
	}

	public void limpiar() {
		elementos.clear();
	}

	public int tamano() {
		return elementos.size();
	}
}
