package application.Modelo;

import java.awt.Desktop;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Locale;

public class ServicioIA {
	public static final String MODELO_PRINCIPAL = "qwen3:4b-instruct";
	private static final String OLLAMA_BASE_URL = "http://localhost:11434";
	private static final String URL_DESCARGA_OLLAMA = "https://ollama.com/download";

	private final HttpClient httpClient;

	public static class EstadoOllama {
		private final boolean ollamaInstalado;
		private final boolean servicioActivo;
		private final boolean modeloInstalado;
		private final String modeloDetectado;

		public EstadoOllama(boolean ollamaInstalado, boolean servicioActivo, boolean modeloInstalado,
				String modeloDetectado) {
			this.ollamaInstalado = ollamaInstalado;
			this.servicioActivo = servicioActivo;
			this.modeloInstalado = modeloInstalado;
			this.modeloDetectado = modeloDetectado;
		}

		public boolean isOllamaInstalado() {
			return ollamaInstalado;
		}

		public boolean isServicioActivo() {
			return servicioActivo;
		}

		public boolean isModeloInstalado() {
			return modeloInstalado;
		}

		public String getModeloDetectado() {
			return modeloDetectado;
		}

		public boolean isListo() {
			return ollamaInstalado && modeloInstalado;
		}
	}

	public static class RespuestaIA {
		private final boolean usoModeloLocal;
		private final String origen;
		private final String contenido;

		public RespuestaIA(boolean usoModeloLocal, String origen, String contenido) {
			this.usoModeloLocal = usoModeloLocal;
			this.origen = origen;
			this.contenido = contenido;
		}

		public boolean isUsoModeloLocal() {
			return usoModeloLocal;
		}

		public String getOrigen() {
			return origen;
		}

		public String getContenido() {
			return contenido;
		}
	}

	public ServicioIA() {
		this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
	}

	public EstadoOllama verificarEntorno() {
		boolean servicioActivo = false;
		boolean modeloInstalado = false;
		String modeloDetectado = "";
		String tagsJson = consultarTagsHttp();

		if (tagsJson != null) {
			servicioActivo = true;
			if (contieneModelo(tagsJson, MODELO_PRINCIPAL)) {
				modeloInstalado = true;
				modeloDetectado = MODELO_PRINCIPAL;
			}
		}

		boolean ollamaInstalado = servicioActivo || detectarEjecutableOllama();
		if (ollamaInstalado && !modeloInstalado) {
			String salidaLista = ejecutarOllamaList();
			if (contieneModelo(salidaLista, MODELO_PRINCIPAL)) {
				modeloInstalado = true;
				modeloDetectado = MODELO_PRINCIPAL;
			}
		}

		if (ollamaInstalado && modeloInstalado && !servicioActivo) {
			iniciarServicioOllamaEnSegundoPlano();
			tagsJson = consultarTagsHttp();
			servicioActivo = tagsJson != null;
		}

		return new EstadoOllama(ollamaInstalado, servicioActivo, modeloInstalado, modeloDetectado);
	}

	public boolean lanzarInstalacionAsistida(EstadoOllama estado) {
		try {
			if (estado != null && estado.isOllamaInstalado()) {
				new ProcessBuilder("cmd.exe", "/c", "start", "\"Descargando modelo qwen3:4b - Ferny's Pizza POS\"",
						"cmd.exe", "/k", "ollama pull " + MODELO_PRINCIPAL).start();
				return true;
			}
			abrirNavegadorDescarga();
			new ProcessBuilder("cmd.exe", "/c", "start", "\"Instalando Ollama y qwen3:4b - Ferny's Pizza POS\"",
					"cmd.exe", "/k",
					"winget install --id Ollama.Ollama -e --accept-package-agreements --accept-source-agreements && ollama pull "
							+ MODELO_PRINCIPAL).start();
			return true;
		} catch (Exception e) {
			abrirNavegadorDescarga();
			return false;
		}
	}

	private void abrirNavegadorDescarga() {
		try {
			if (Desktop.isDesktopSupported()) {
				Desktop.getDesktop().browse(new URI(URL_DESCARGA_OLLAMA));
			}
		} catch (Exception ignored) {
		}
	}

	public RespuestaIA generarResumenEjecutivo(MDatos datos) {
		String contexto = construirContextoNegocio(datos);
		String prompt = "/no_think\nEres el asistente analitico de Ferny's Pizza POS. Con los datos reales adjuntos, genera un Resumen Ejecutivo claro en espanol (maximo 10 puntos cortos): estado de ventas, canal dominante, top productos vendidos, impacto de devoluciones y una recomendacion practica inmediata.\n\n"
				+ contexto;
		RespuestaIA ollama = consultarOllama(prompt);
		if (ollama != null) {
			return ollama;
		}
		return new RespuestaIA(false, "Motor Analitico Local (Java)", construirResumenJava(datos));
	}

	public RespuestaIA generarSugerenciaReabastecimiento(MDatos datos) {
		String contexto = construirContextoNegocio(datos);
		String prompt = "/no_think\nEres el asistente de inventario de Ferny's Pizza POS. Analiza stock actual, stock minimo y rotacion en ventas reales para proponer que productos e insumos deben reabastecerse con prioridad y en que orden.\n\n"
				+ contexto;
		RespuestaIA ollama = consultarOllama(prompt);
		if (ollama != null) {
			return ollama;
		}
		return new RespuestaIA(false, "Motor Analitico Local (Java)", construirReabastecimientoJava(datos));
	}

	public RespuestaIA generarRecomendacionCombos(MDatos datos) {
		String contexto = construirContextoNegocio(datos);
		String prompt = "/no_think\nEres el asesor comercial de Ferny's Pizza. Con el menu real, precios y ventas actuales, recomienda 3 combos o promociones atractivas (pizza + complemento/aderezo/extra) explicando por que aumentarian el ticket promedio.\n\n"
				+ contexto;
		RespuestaIA ollama = consultarOllama(prompt);
		if (ollama != null) {
			return ollama;
		}
		return new RespuestaIA(false, "Motor Analitico Local (Java)", construirCombosJava(datos));
	}

	public RespuestaIA responderConsultaLibre(String pregunta, MDatos datos) {
		String preguntaLimpia = pregunta == null ? "" : pregunta.trim();
		if (preguntaLimpia.isEmpty()) {
			return new RespuestaIA(false, "Sistema", "Escribe una pregunta sobre ventas, inventario, combos o devoluciones.");
		}
		String contexto = construirContextoNegocio(datos);
		String prompt = "/no_think\nEres el asistente inteligente de Ferny's Pizza POS. Responde en espanol de forma directa, precisa y basada exclusivamente en los datos reales del negocio.\n\n"
				+ contexto + "\nPREGUNTA DEL USUARIO: " + preguntaLimpia;
		RespuestaIA ollama = consultarOllama(prompt);
		if (ollama != null) {
			return ollama;
		}
		return new RespuestaIA(false, "Motor Analitico Local (Java)", responderJavaPorIntencion(preguntaLimpia, datos));
	}

	private RespuestaIA consultarOllama(String prompt) {
		try {
			EstadoOllama estado = verificarEntorno();
			if (!estado.isServicioActivo() || !estado.isModeloInstalado()) {
				return null;
			}
			String sistema = "Eres el asistente inteligente de Ferny's Pizza POS. Responde siempre en espanol, de forma clara, directa y concisa (maximo 8 lineas) usando solo los datos reales proporcionados.";
			String jsonBody = "{"
					+ "\"model\":\"" + escaparJson(MODELO_PRINCIPAL) + "\","
					+ "\"messages\":["
					+ "{\"role\":\"system\",\"content\":\"" + escaparJson(sistema) + "\"},"
					+ "{\"role\":\"user\",\"content\":\"" + escaparJson(prompt) + "\"}"
					+ "],"
					+ "\"stream\":false,"
					+ "\"keep_alive\":\"15m\","
					+ "\"options\":{\"temperature\":0.3,\"num_predict\":450}"
					+ "}";

			HttpRequest req = HttpRequest.newBuilder()
					.uri(URI.create(OLLAMA_BASE_URL + "/api/chat"))
					.timeout(Duration.ofSeconds(150))
					.header("Content-Type", "application/json; charset=UTF-8")
					.POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
					.build();

			HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
			if (resp.statusCode() == 200) {
				String texto = extraerCampoJson(resp.body(), "content");
				if (texto.isEmpty()) {
					texto = extraerCampoJson(resp.body(), "response");
				}
				texto = limpiarEtiquetasThink(texto);
				if (!texto.isEmpty()) {
					return new RespuestaIA(true, "Ollama Local (" + MODELO_PRINCIPAL + ")", texto);
				}
			}
		} catch (Exception ignored) {
		}
		return null;
	}

	private String construirContextoNegocio(MDatos datos) {
		List<Producto> activos = datos.listarProductosActivos();
		List<Producto> stockBajo = datos.listarProductosStockBajo();
		List<Insumo> insumosBajos = datos.listarInsumosStockBajo();
		List<Venta> ventas = datos.listarVentas(null, null);
		List<Devolucion> devoluciones = datos.listarDevoluciones(null, null);
		List<String[]> topProductos = datos.obtenerTopProductosVendidos(5);
		TurnoCorte turno = datos.obtenerTurnoAbierto();

		int totalVentas = 0;
		int dom = 0;
		int loc = 0;
		double ingresosBrutos = 0.0;
		double descuentos = 0.0;
		for (Venta v : ventas) {
			if (!"CANCELADA".equalsIgnoreCase(v.getEstado())) {
				totalVentas++;
				ingresosBrutos += v.getTotal();
				descuentos += v.getDescuento();
				if ("Domicilio".equalsIgnoreCase(v.getCanalVenta())) {
					dom++;
				} else {
					loc++;
				}
			}
		}

		double totalDevuelto = 0.0;
		for (Devolucion d : devoluciones) {
			totalDevuelto += d.getTotalDevuelto();
		}

		StringBuilder sb = new StringBuilder();
		sb.append("DATOS REALES DE FERNY'S PIZZA:\n");
		sb.append(String.format(Locale.US,
				"- Productos activos: %d | Productos con stock bajo o agotado: %d\n", activos.size(), stockBajo.size()));
		sb.append(String.format(Locale.US,
				"- Ventas validas: %d (Domicilio: %d, Local: %d) | Ingresos brutos: $%.2f | Descuentos: $%.2f\n",
				totalVentas, dom, loc, ingresosBrutos, descuentos));
		sb.append(String.format(Locale.US,
				"- Devoluciones registradas: %d | Total devuelto: $%.2f | Ingresos netos aprox.: $%.2f\n",
				devoluciones.size(), totalDevuelto, Math.max(0.0, ingresosBrutos - totalDevuelto)));
		sb.append("- Turno actual: ").append(turno != null ? "ABIERTO (" + turno.getCajero() + ")" : "CERRADO").append("\n");

		sb.append("- Insumos/ingredientes en alerta de inventario bajo:\n");
		if (insumosBajos.isEmpty()) {
			sb.append("  Ninguno (todos arriba del minimo).\n");
		} else {
			for (Insumo ins : insumosBajos) {
				sb.append(String.format(Locale.US, "  * %s: actual %s / minimo %s\n", ins.getNombre(),
						ins.formatearStockPresentacion(), ins.formatearMinimoPresentacion()));
			}
		}

		sb.append("- Productos en alerta de inventario bajo:\n");
		if (stockBajo.isEmpty()) {
			sb.append("  Ninguno (todos arriba del minimo).\n");
		} else {
			int limite = Math.min(8, stockBajo.size());
			for (int i = 0; i < limite; i++) {
				Producto p = stockBajo.get(i);
				sb.append(String.format(Locale.US, "  * %s: stock %d / minimo %d\n",
						p.getNombre(), p.getStockActual(), p.getStockMinimo()));
			}
		}

		sb.append("- Top productos vendidos:\n");
		if (topProductos.isEmpty()) {
			sb.append("  Sin ventas registradas aun.\n");
		} else {
			for (String[] fila : topProductos) {
				sb.append(String.format("  * %s (%s unidades, $%s)\n", fila[0], fila[1], fila[2]));
			}
		}

		sb.append("- Muestra de productos del menu:\n");
		int maxP = Math.min(14, activos.size());
		for (int i = 0; i < maxP; i++) {
			Producto p = activos.get(i);
			sb.append(String.format(Locale.US, "  * %s ($%.2f, stock %d)\n",
					p.getNombre(), p.getPrecioVenta(), p.getStockActual()));
		}
		return sb.toString();
	}

	private String construirResumenJava(MDatos datos) {
		List<Venta> ventas = datos.listarVentas(null, null);
		List<Devolucion> devoluciones = datos.listarDevoluciones(null, null);
		List<Producto> stockBajo = datos.listarProductosStockBajo();
		List<Insumo> insumosBajos = datos.listarInsumosStockBajo();
		List<String[]> top = datos.obtenerTopProductosVendidos(3);

		int validas = 0;
		int dom = 0;
		int loc = 0;
		double suma = 0.0;
		for (Venta v : ventas) {
			if (!"CANCELADA".equalsIgnoreCase(v.getEstado())) {
				validas++;
				suma += v.getTotal();
				if ("Domicilio".equalsIgnoreCase(v.getCanalVenta())) {
					dom++;
				} else {
					loc++;
				}
			}
		}
		double dev = devoluciones.stream().mapToDouble(Devolucion::getTotalDevuelto).sum();
		double ticketProm = validas > 0 ? (suma / validas) : 0.0;

		StringBuilder sb = new StringBuilder();
		sb.append("RESUMEN EJECUTIVO — FERNY'S PIZZA\n");
		sb.append("----------------------------------------\n");
		sb.append(String.format("Ventas acumuladas: %d (%d Domicilio / %d Local)\n", validas, dom, loc));
		sb.append(String.format("Ingresos brutos:   $%.2f (Ticket promedio: $%.2f)\n", suma, ticketProm));
		sb.append(String.format("Devoluciones:      %d ($%.2f)\n", devoluciones.size(), dev));
		sb.append(String.format("Ingreso neto:      $%.2f\n\n", Math.max(0.0, suma - dev)));
		sb.append("Productos lideres en demanda:\n");
		if (top.isEmpty()) {
			sb.append("- Aun no hay ventas suficientes para calcular ranking.\n");
		} else {
			for (String[] f : top) {
				sb.append(String.format("- %s: %s uds ($%s)\n", f[0], f[1], f[2]));
			}
		}
		sb.append("\nAlertas operativas: ");
		sb.append((stockBajo.isEmpty() && insumosBajos.isEmpty()) ? "Inventario saludable."
				: insumosBajos.size() + " insumo(s) y " + stockBajo.size() + " producto(s) requieren reabastecimiento.");
		return sb.toString();
	}

	private String construirReabastecimientoJava(MDatos datos) {
		List<Insumo> insumosBajos = datos.listarInsumosStockBajo();
		List<Producto> bajos = datos.listarProductosDirectosActivos().stream().filter(Producto::isStockBajo).toList();
		List<Insumo> insumosActivos = datos.listarInsumos(true);
		List<Producto> directosActivos = datos.listarProductosDirectosActivos();
		StringBuilder sb = new StringBuilder();
		sb.append("REABASTECIMIENTO SUGERIDO E INVENTARIO\n");
		sb.append("----------------------------------------\n");
		if (insumosBajos.isEmpty() && bajos.isEmpty()) {
			sb.append("Todos los insumos (" + insumosActivos.size() + ") y productos directos (" + directosActivos.size()
					+ ") estan arriba de su stock minimo.\n");
			sb.append("Sugerencia preventiva: revisar existencias antes del fin de semana en pepperoni, queso, boneless y aderezos.");
			return sb.toString();
		}
		if (!insumosBajos.isEmpty()) {
			sb.append("Ingredientes e insumos en prioridad alta:\n");
			for (Insumo ins : insumosBajos) {
				int meta = Math.max(ins.getStockMinimo() * 2, ins.getStockMinimo() + ins.getFactorConversion());
				int pedir = Math.max(1, meta - ins.getStockActual());
				sb.append(String.format("- %s: actual %s / min %s -> Sugerido pedir %s\n", ins.getNombre(),
						ins.formatearStockPresentacion(), ins.formatearMinimoPresentacion(),
						ins.formatearCantidad(pedir)));
			}
			sb.append("\n");
		}
		if (!bajos.isEmpty()) {
			sb.append("Productos directos en prioridad alta:\n");
			for (Producto p : bajos) {
				int meta = Math.max(p.getStockMinimo() * 2, p.getStockMinimo() + 15);
				int pedir = Math.max(1, meta - p.getStockActual());
				sb.append(String.format("- %s: actual %d / min %d -> Sugerido pedir %d %s\n", p.getNombre(),
						p.getStockActual(), p.getStockMinimo(), pedir,
						p.getUnidadMedida() == null ? "pza" : p.getUnidadMedida()));
			}
		}
		return sb.toString();
	}

	private String construirCombosJava(MDatos datos) {
		List<String[]> top = datos.obtenerTopProductosVendidos(3);
		String favorita = top.isEmpty() ? "Pepperoni o Hawaiana" : top.get(0)[0];
		return "RECOMENDACION DE COMBOS Y VENTA SUGERIDA\n"
				+ "----------------------------------------\n"
				+ "1. Combo Familiar Nocturno: Pizza Familiar (" + favorita + ") + Orden de Papas ($40) + 2 Aderezos Ranch/Chipotle ($30).\n"
				+ "   -> Aumenta el ticket promedio entre $55 y $70 con complementos de alto margen.\n\n"
				+ "2. Combo Antojo / Boneless: Boneless BBQ o Bufalo ($120) + Orden de Papas ($40) + Extra Queso en pizza Grande (+$40).\n"
				+ "   -> Ideal para pedidos a domicilio de fin de semana.\n\n"
				+ "3. Up-selling en caja: ofrecer Orilla Rellena de Queso (+$70 Grande / +$80 Familiar) en pizzas clasicas.";
	}

	private String responderJavaPorIntencion(String pregunta, MDatos datos) {
		String q = pregunta.toLowerCase(Locale.ROOT);
		if (q.contains("stock") || q.contains("invent") || q.contains("reabast") || q.contains("falta")) {
			return construirReabastecimientoJava(datos);
		}
		if (q.contains("combo") || q.contains("promo") || q.contains("recom")) {
			return construirCombosJava(datos);
		}
		return construirResumenJava(datos);
	}

	private String consultarTagsHttp() {
		try {
			HttpRequest req = HttpRequest.newBuilder()
					.uri(URI.create(OLLAMA_BASE_URL + "/api/tags"))
					.timeout(Duration.ofSeconds(2))
					.GET()
					.build();
			HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
			return resp.statusCode() == 200 ? resp.body() : null;
		} catch (Exception e) {
			return null;
		}
	}

	private boolean detectarEjecutableOllama() {
		String localApp = System.getenv("LOCALAPPDATA");
		if (localApp != null && new File(localApp + "\\Programs\\Ollama\\ollama.exe").exists()) {
			return true;
		}
		try {
			Process p = new ProcessBuilder("cmd.exe", "/c", "where ollama").start();
			int code = p.waitFor();
			return code == 0;
		} catch (Exception e) {
			return false;
		}
	}

	private String ejecutarOllamaList() {
		StringBuilder sb = new StringBuilder();
		try {
			Process p = new ProcessBuilder("cmd.exe", "/c", "ollama list").start();
			try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
				String linea;
				while ((linea = br.readLine()) != null) {
					sb.append(linea).append("\n");
				}
			}
			p.waitFor();
		} catch (Exception ignored) {
		}
		return sb.toString();
	}

	private void iniciarServicioOllamaEnSegundoPlano() {
		try {
			new ProcessBuilder("cmd.exe", "/c", "start", "/b", "ollama", "serve").start();
			Thread.sleep(1500);
		} catch (Exception ignored) {
		}
	}

	private boolean contieneModelo(String texto, String modelo) {
		if (texto == null || modelo == null) {
			return false;
		}
		return texto.toLowerCase(Locale.ROOT).contains(modelo.toLowerCase(Locale.ROOT));
	}

	private String escaparJson(String texto) {
		if (texto == null) {
			return "";
		}
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < texto.length(); i++) {
			char c = texto.charAt(i);
			if (c == '\\') {
				sb.append("\\\\");
			} else if (c == '"') {
				sb.append("\\\"");
			} else if (c == '\n') {
				sb.append("\\n");
			} else if (c == '\r') {
				sb.append("\\r");
			} else if (c == '\t') {
				sb.append("\\t");
			} else {
				sb.append(c);
			}
		}
		return sb.toString();
	}

	private String extraerCampoJson(String json, String campo) {
		String clave = "\"" + campo + "\":\"";
		int inicio = json.indexOf(clave);
		if (inicio < 0) {
			return "";
		}
		inicio += clave.length();
		StringBuilder sb = new StringBuilder();
		boolean escape = false;
		for (int i = inicio; i < json.length(); i++) {
			char c = json.charAt(i);
			if (escape) {
				if (c == 'n') {
					sb.append('\n');
				} else if (c == 'r') {
					sb.append('\r');
				} else if (c == 't') {
					sb.append('\t');
				} else if (c == '"' || c == '\\' || c == '/') {
					sb.append(c);
				} else if (c == 'u' && i + 4 < json.length()) {
					String hex = json.substring(i + 1, i + 5);
					try {
						sb.append((char) Integer.parseInt(hex, 16));
						i += 4;
					} catch (Exception ex) {
						sb.append("\\u");
					}
				} else {
					sb.append(c);
				}
				escape = false;
			} else if (c == '\\') {
				escape = true;
			} else if (c == '"') {
				break;
			} else {
				sb.append(c);
			}
		}
		return sb.toString().trim();
	}

	private String limpiarEtiquetasThink(String texto) {
		if (texto == null) {
			return "";
		}
		return texto.replaceAll("(?s)<think>.*?</think>", "").trim();
	}
}
