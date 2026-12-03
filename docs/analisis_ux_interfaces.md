# Análisis de Experiencia de Usuario (UX) e Interfaces — Ferny's Pizza POS

Material base para el **Capítulo 5 (Diseño de Interfaces)** del Documento de Requerimientos.  
Los documentos completos con las capturas de pantalla integradas se encuentran en:
- `docs/ux/Evidencia_Pruebas_UX_FernysPizza.docx`
- `docs/ux/Evidencia_Pruebas_UX_FernysPizza.pdf`

---

## 1. Pruebas de Usabilidad con 3 Usuarios Reales de Ferny's Pizza

Se aplicaron pruebas directas con tres integrantes reales de la operación de Ferny's Pizza asignando una tarea operativa a cada uno sin indicar previamente la ubicación de los controles:

| Usuario | Tarea evaluada | Resultado | Conclusión principal |
|---|---|---|---|
| **Usuario 1 (Trabajador de tienda)** | Apertura de turno (\$500.00) y registro/cobro de pedido en Local (Mesa 3, ticket `FP-0001`) | Completado sin ayuda, sin errores ni preguntas | Localizó de inmediato los controles de turno y cobro; calificó el flujo como intuitivo y rápido. |
| **Usuario 2 (Encargado)** | Consulta de alertas de stock bajo (`Solo stock bajo`) y entrada de 25 unidades a *Aderezo Chipotle* | Completado sin ayuda | Ubicó rápido Inventario y destacó el control de stock de aderezos que antes no tenían. |
| **Usuario 3 (Encargada)** | Vista previa de `[05] Ventas Diarias` y exportación a PDF (`05_ventas_diarias.pdf`) | Completado sin ayuda | Destacó la rapidez y facilidad frente al punto de venta actual donde acceder a historiales y reportes es más complejo. |

---

## 2. Análisis UX por Pantalla (8 Puntos por Sección)

### Pantalla 1: Menú Inicial y Turno (`paneInicio`)
1. **Objetivo de la pantalla:** Mostrar el estado operativo general del sistema, permitir abrir o cerrar turno en caja y presentar indicadores rápidos del catálogo y ventas.
2. **Usuario objetivo:** Cajero y encargado de turno.
3. **Flujo de navegación:** Pantalla de inicio al abrir la aplicación; enlaza con Cortes para apertura/cierre y habilita Pedidos Domicilio y Pedidos Local al abrir turno.
4. **Distribución de controles:** Barra superior fija (logo, título, insignia de turno y estado Access), barra lateral izquierda agrupada en 3 secciones y panel central con control de turno + 4 tarjetas KPI.
5. **Colores utilizados:** Fondo claro neutro con encabezados diferenciados por módulo, insignias de contraste alto para estado del turno y conexión Access, y tipografía oscura legible.
6. **Retroalimentación visual:** Cambio inmediato de insignia en barra superior, alternancia entre Abrir Turno e Ir a Cerrar Turno y bloqueo visual en los botones de venta cuando no hay turno abierto.
7. **Facilidad de aprendizaje:** Alta: la tarjeta principal indica explícitamente qué acción realizar primero.
8. **Mejoras detectadas / hallazgos:** Validado en Prueba 1: el trabajador localizó de inmediato el control para abrir turno con fondo de \$500.00 sin requerir ayuda.

### Pantalla 2: Pedidos a Domicilio (`paneDomicilio`)
1. **Objetivo de la pantalla:** Capturar datos del cliente, armar el pedido con catálogo visual, calcular subtotal/descuento/IVA/total, cobrar con pagos divididos y consultar historial.
2. **Usuario objetivo:** Cajero y tomador de pedidos telefónicos.
3. **Flujo de navegación:** Accesible con turno abierto; alterna entre pestañas Nuevo Pedido e Historial de Ventas y abre modales de personalización y ticket.
4. **Distribución de controles:** Checkbox de ticket impreso en encabezado, formulario superior del cliente/repartidor y vista dividida con catálogo buscable a la izquierda y carrito/cobro a la derecha. El diálogo incluye tamaños, extras y chips rápidos (`Sin queso`, `Sin salsa`, `Sin cebolla`, `Sin piña` en pizzas; niveles de salsa en boneless).
5. **Colores utilizados:** Paleta cálida de alto contraste para distinguir botones de cobro, acciones secundarias y eliminación de líneas del carrito.
6. **Retroalimentación visual:** Autocompletado por teléfono, cálculo en tiempo real de subtotal, IVA 16 %, total y cambio, disponibilidad dinámica desde ingredientes compartidos (`Disp: X`) y bloqueo automático si algún insumo se agota.
7. **Facilidad de aprendizaje:** Media-alta: la secuencia vertical sigue el orden natural de toma de pedido telefónico y los chips evitan escribir notas largas.
8. **Mejoras detectadas / hallazgos:** Se incorporaron chips explícitos `Sin queso` y `Sin salsa` en pizzas y niveles de salsa en boneless para no descontar del inventario ingredientes excluidos por el cliente.

### Pantalla 3: Pedidos en Local (`paneLocal`)
1. **Objetivo de la pantalla:** Registrar pedidos presenciales en mesa o para llevar reutilizando el mismo catálogo visual, carrito, control de ingredientes en vivo y cobro dividido.
2. **Usuario objetivo:** Cajero de mostrador.
3. **Flujo de navegación:** Accesible con turno abierto; comparte el componente de pestañas Nuevo Pedido e Historial de Ventas.
4. **Distribución de controles:** Encabezado compacto, barra horizontal con Cliente o Mesa y selector Modalidad (`Comiendo aquí` / `Para llevar`), y área inferior de catálogo + carrito con chips de exclusiones y salsa.
5. **Colores utilizados:** Misma línea visual y jerarquía de botones que Pedidos a Domicilio para mantener consistencia operativa entre canales.
6. **Retroalimentación visual:** Actualización instantánea de importes, disponibilidad en vivo (`Disp: X`) basada en ingredientes compartidos y emisión de ticket al finalizar.
7. **Facilidad de aprendizaje:** Muy alta: al compartir el mismo flujo que Domicilio, reduce la curva de aprendizaje.
8. **Mejoras detectadas / hallazgos:** Validado en Prueba 1: el trabajador completó el pedido de Mesa 3 y el cobro sin preguntas ni errores. Se añadió además el recálculo en vivo de ingredientes compartidos al ajustar el carrito.

### Pantalla 4: Cotejo de Tarjetas y Transferencias (`paneCotejo`)
1. **Objetivo de la pantalla:** Conciliar los pagos con tarjeta y transferencia registrados en Access contra los comprobantes físicos del turno.
2. **Usuario objetivo:** Cajero al cierre y encargado administrativo.
3. **Flujo de navegación:** Acceso directo desde el menú lateral; permite filtrar por fecha, botón Hoy, turno y método de pago.
4. **Distribución de controles:** Barra de filtros superior, tres tarjetas KPI resumen (Tarjeta, Transferencia y Total Electrónico), campos de conteo manual y tablas paralelas de detalle.
5. **Colores utilizados:** Encabezado en tono sobrio diferenciado para conciliación financiera, tarjetas claras de resumen y tablas limpias.
6. **Retroalimentación visual:** Recálculo inmediato de totales y conteo de operaciones al cambiar filtros de fecha o turno.
7. **Facilidad de aprendizaje:** Alta: presenta resumen acumulado arriba y desglose paralelo por método de pago debajo.
8. **Mejoras detectadas / hallazgos:** Mantener visibilidad directa desde el menú lateral para agilizar cierres de turno con pagos mixtos.

### Pantalla 5: Gestión de Devoluciones (`paneDevoluciones`)
1. **Objetivo de la pantalla:** Consultar ventas elegibles, registrar devoluciones totales o parciales con reposición automática de stock e insumos y emitir comprobante.
2. **Usuario objetivo:** Encargado de turno o administrador autorizado.
3. **Flujo de navegación:** Acceso directo en Operación diaria; dividido en pestañas Registrar Devolución e Historial de Devoluciones.
4. **Distribución de controles:** Buscador de ventas por fecha/folio/cliente, tabla de ventas elegibles a la izquierda, detalle de líneas devolvibles con cantidad/motivo y botón de confirmación a la derecha.
5. **Colores utilizados:** Encabezado y botón principal en tono de advertencia para remarcar el impacto en caja e inventario.
6. **Retroalimentación visual:** Validación de cantidades elegibles, actualización del monto a devolver y registro inmediato en historial.
7. **Facilidad de aprendizaje:** Media: separa claramente la venta origen y sus líneas devolvibles.
8. **Mejoras detectadas / hallazgos:** Se integró la reposición automática de ingredientes/salsas en Access cuando se devuelve una pizza o una orden de boneless.

### Pantalla 6: Productos, Categorías, Subcategorías e Imágenes (`paneProductos`)
1. **Objetivo de la pantalla:** Administrar el catálogo completo del menú: productos, tamaños/precios, categorías, subcategorías, extras, repartidores, imágenes y baja lógica.
2. **Usuario objetivo:** Administrador del negocio.
3. **Flujo de navegación:** Ubicado en Catálogo y control; organizado en 4 pestañas temáticas.
4. **Distribución de controles:** Buscador y tabla a la izquierda; ficha de edición con previsualización de imagen y subtabla de tamaños a la derecha.
5. **Colores utilizados:** Encabezado distintivo de catálogo con separación clara entre botones de guardado y baja lógica.
6. **Retroalimentación visual:** Vista previa inmediata de la imagen seleccionada, fila resaltada al seleccionar y alertas de validación (mínimo 2 subcategorías por categoría).
7. **Facilidad de aprendizaje:** Media: agrupa múltiples catálogos en pestañas claramente etiquetadas.
8. **Mejoras detectadas / hallazgos:** Las tarjetas con fotografía y nombres claros facilitaron la identificación de productos en las pruebas de venta.

### Pantalla 7: Gestión de Inventario (`paneInventario`)
1. **Objetivo de la pantalla:** Controlar ingredientes compartidos de pizzas (`kg`/`g`), base de boneless por órdenes y salsas (`L`/`ml`), además de productos directos (bebidas, papas, aderezos), visualizar alertas de stock bajo y editar gramajes por receta.
2. **Usuario objetivo:** Encargado de inventario y administrador.
3. **Flujo de navegación:** Ubicado en Catálogo y control; organizado en 4 pestañas: *Ingredientes e Insumos (Pizzas / Boneless)*, *Productos Directos (Bebidas, Papas, Aderezos)*, *Historial de Movimientos* y *Recetas por Producto (g / ml)*.
4. **Distribución de controles:** 3 tarjetas KPI superiores, banner de alerta combinado y área central con filtros, tabla de existencias, panel de movimientos (con selector de unidad `g/ml/orden` o `kg/L`) y tabla editable de recetas por tamaño.
5. **Colores utilizados:** Encabezado sobrio de control de existencias, banner de estado (advertencia o saludable) y resaltado suave en filas con stock bajo o agotado.
6. **Retroalimentación visual:** Codificación inmediata por estado, conversión visual automática (`5.00 kg / 5000 g`, `5.00 L / 5000 ml`), bitácora unificada de insumos/productos y actualización instantánea de disponibilidad tras editar medidas de receta.
7. **Facilidad de aprendizaje:** Alta: separa con claridad los ingredientes preparados por receta de los productos de venta directa y permite capturar movimientos tanto en `kg`/`L` como en `g`/`ml`.
8. **Mejoras detectadas / hallazgos:** Validado en Prueba 2: el encargado destacó `Solo stock bajo` para aderezos. Tras las pruebas y revisión operativa se ajustó el ancho de columnas para evitar el recorte horizontal de `Estado`, se separó el inventario por ingredientes (`kg`/`g`) y salsas (`L`/`ml`), y se incorporó la pestaña visible `Recetas por Producto (g / ml)`.

### Pantalla 8: Turnos, Corte de Caja e Historial (`paneCortes`)
1. **Objetivo de la pantalla:** Abrir turno, consultar el arqueo en vivo por método de pago, capturar gastos y fondo siguiente día, comparar contra cuaderno y revisar historial.
2. **Usuario objetivo:** Cajero y administrador.
3. **Flujo de navegación:** Accesible desde el menú lateral o desde Menú Inicial; dividido en Turno Actual y Arqueo e Historial de Cortes.
4. **Distribución de controles:** Panel izquierdo de resumen de ventas por método, panel derecho con campos de gastos/fondo/contado en cuaderno y botón de cierre.
5. **Colores utilizados:** Encabezado diferenciado de cortes con contraste claro entre confirmación de efectivo en caja y botón de cierre de turno.
6. **Retroalimentación visual:** Indicador automático de diferencia (cuadra exacto, sobra o falta) y emisión de ticket de corte.
7. **Facilidad de aprendizaje:** Media-alta: guía los campos del arqueo en orden secuencial.
8. **Mejoras detectadas / hallazgos:** La apertura de turno con fondo inicial resultó directa desde el inicio de operación según la Prueba 1.

### Pantalla 9: Reportes y Comprobantes (`paneReportes`)
1. **Objetivo de la pantalla:** Configurar filtros, generar vista previa paginada de los 13 reportes y 2 comprobantes y exportarlos a PDF.
2. **Usuario objetivo:** Administrador y encargado de auditoría.
3. **Flujo de navegación:** Ubicado en Análisis y reportes; flujo lineal de arriba hacia abajo (parámetros -> acciones -> visor).
4. **Distribución de controles:** Panel superior con selector de reporte y filtros, botones `Vista previa` / `Exportar PDF` / `JasperViewer`, barra de paginación/zoom y visor central.
5. **Colores utilizados:** Encabezado sobrio de análisis con botones diferenciados para vista previa y exportación PDF, sobre fondo neutro en el visor para resaltar la hoja.
6. **Retroalimentación visual:** Habilitación contextual de filtros, indicador de página (`Pág. X / Y`), zoom (`%`) y confirmación de ruta al exportar.
7. **Facilidad de aprendizaje:** Alta: basta seleccionar el reporte, presionar `Vista previa` y luego `Exportar PDF`.
8. **Mejoras detectadas / hallazgos:** Validado en Prueba 3: la encargada destacó que acceder a reportes y exportarlos a PDF es mucho más rápido e intuitivo que en su POS actual.

### Pantalla 10: Asistente Inteligente (`paneIA`)
1. **Objetivo de la pantalla:** Ofrecer resúmenes ejecutivos de ventas, sugerencias de reabastecimiento (incluyendo ingredientes/insumos en `kg`/`L` y productos directos), combos recomendados y consultas en lenguaje natural sobre Access.
2. **Usuario objetivo:** Administrador y encargado de compras/ventas.
3. **Flujo de navegación:** Ubicado en Análisis y reportes; vista única de chat con 3 botones rápidos y barra de envío inferior.
4. **Distribución de controles:** Encabezado con estado del modelo local, 3 botones de análisis rápido, área de conversación con burbujas y campo de consulta libre.
5. **Colores utilizados:** Área de chat clara que distingue visualmente los mensajes del usuario respecto a las respuestas del asistente con avatar circular.
6. **Retroalimentación visual:** Insignia de estado del servicio (Ollama o respaldo analítico local), spinner de carga e historial desplazable.
7. **Facilidad de aprendizaje:** Muy alta: el formato de chat y los botones predefinidos permiten obtener análisis con un solo clic.
8. **Mejoras detectadas / hallazgos:** Los botones de acceso rápido evitan redactar consultas largas durante horas pico y ahora integran alertas prioritarias sobre ingredientes (pepperoni, queso, salsas) además de productos directos.
