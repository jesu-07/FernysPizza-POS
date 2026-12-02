# Conversión del Módulo de Inventario de Java a Rust — Ferny's Pizza POS

Documento técnico de referencia para el **Capítulo 8 (Evidencia de Conversión a Rust)** del Documento de Requerimientos del sistema **Ferny's Pizza POS**.

---

## 1. Selección del Módulo y Equivalencia Funcional

Se seleccionó el **Módulo de Gestión de Inventario** por concentrar reglas de negocio críticas de integridad de existencias, trazabilidad de movimientos, clasificación de alertas y consultas filtradas, lo cual permite comparar de forma directa el modelo orientado a objetos en **Java 21** con el enfoque basado en *ownership*, `struct`, `enum`, `trait` y `Result` en **Rust**.

| Capacidad del módulo | Implementación Java (`FernysPizza-POS`) | Implementación Rust (`rust-module`) |
|---|---|---|
| Contrato común de entidad | Clase abstracta `EntidadBase` (`id`, `activo`, `getResumen()`) | Trait `ResumenEntidad` (`id()`, `activo()`, `resumen()`) |
| Contrato de repositorio | Interfaz `GestionDatos<T>` | Trait `GestionCatalogo<T>` |
| Entidades del dominio | `Producto`, `Categoria`, `Subcategoria`, `MovimientoInventario` | `Producto`, `Categoria`, `Subcategoria`, `MovimientoInventario` |
| Tipos de movimiento | Cadenas normalizadas (`"ENTRADA"`, `"SALIDA"`, `"AJUSTE"`, `"VENTA"`, `"DEVOLUCION"`) | Enum `TipoMovimiento` con `FromStr` y `Display` |
| Clasificación de stock | Método `obtenerEstadoStock(Producto)` (`"AGOTADO"`, `"STOCK BAJO"`, `"OK"`) | Enum `EstadoStock` (`Agotado`, `StockBajo`, `Ok`) |
| Validación y errores | Retorno `boolean` / `null` en `MDatos` + alertas en `CPrincipal` | `Result<T, ErrorInventario>` con errores tipados explícitos |
| Cálculo de KPIs y banner | `CPrincipal.cargarInventario()` | `ServicioInventario::calcular_resumen()` |
| Filtros de existencias/bitácora | Consultas y filtros en `MDatos` + `CPrincipal` | `filtrar_inventario()` y `filtrar_movimientos()` |

---

## 2. Código Java de Referencia

La implementación original en Java se apoya en la jerarquía POO de `application.Modelo` (`EntidadBase`, `GestionDatos`, `Producto`, `MovimientoInventario`), la lógica de negocio y persistencia en `MDatos.java`, y el cálculo de alertas e indicadores en `CPrincipal.java`.

### 2.1 Abstracción base y modelos (`EntidadBase.java`, `GestionDatos.java`, `Producto.java`, `MovimientoInventario.java`)

```java
// EntidadBase.java
public abstract class EntidadBase {
    private int id;
    private boolean activo;

    public EntidadBase() { this.activo = true; }
    public EntidadBase(int id, boolean activo) {
        this.id = id;
        this.activo = activo;
    }

    public abstract String getResumen();
}

// GestionDatos.java
public interface GestionDatos<T> {
    List<T> listarTodos();
    T buscarPorId(int id);
    boolean desactivar(int id);
}
```

```java
// Producto.java (fragmento relevante a inventario)
public boolean isStockBajo() {
    return stockActual <= stockMinimo;
}

@Override
public String getResumen() {
    return String.format("%s | $%.2f | Stock: %d", nombre, precioVenta, stockActual);
}
```

### 2.2 Lógica de movimientos y control de existencias (`MDatos.java`)

```java
public boolean registrarMovimientoInventario(int idProducto, String tipoMovimiento, int cantidad, String motivo) {
    Producto producto = buscarPorId(idProducto);
    if (producto == null || tipoMovimiento == null) {
        return false;
    }
    String tipo = tipoMovimiento.trim().toUpperCase();
    int stockAnterior = producto.getStockActual();
    int stockNuevo;
    int cantidadMovimiento;

    if ("ENTRADA".equals(tipo) || "DEVOLUCION".equals(tipo)) {
        if (cantidad <= 0) {
            return false;
        }
        stockNuevo = stockAnterior + cantidad;
        cantidadMovimiento = cantidad;
    } else if ("SALIDA".equals(tipo) || "VENTA".equals(tipo)) {
        if (cantidad <= 0 || cantidad > stockAnterior) {
            return false;
        }
        stockNuevo = stockAnterior - cantidad;
        cantidadMovimiento = cantidad;
    } else if ("AJUSTE".equals(tipo)) {
        if (cantidad < 0) {
            return false;
        }
        stockNuevo = cantidad;
        cantidadMovimiento = Math.abs(stockNuevo - stockAnterior);
    } else {
        return false;
    }

    boolean actualizado = baseDatos.ejecutarActualizacion(
            "UPDATE productos SET stock_actual = ? WHERE id_producto = ?", stockNuevo, idProducto);
    if (!actualizado) {
        return false;
    }

    String motivoFinal = (motivo == null || motivo.trim().isEmpty()) ? tipo : motivo.trim();
    int idUsuario = obtenerIdUsuarioPorDefecto();
    Timestamp ahora = Timestamp.valueOf(LocalDateTime.now());
    int idMovimiento = baseDatos.insertarYObtenerId("movimientos_inventario",
            "id_producto, id_usuario, tipo_movimiento, cantidad, stock_anterior, stock_nuevo, motivo, fecha_movimiento",
            new Object[] { idProducto, idUsuario, tipo, cantidadMovimiento, stockAnterior, stockNuevo, motivoFinal,
                    ahora });
    return idMovimiento > 0;
}
```

### 2.3 Clasificación de estado e indicadores (`CPrincipal.java`)

```java
private String obtenerEstadoStock(Producto p) {
    if (p == null) {
        return "";
    }
    if (p.getStockActual() <= 0) {
        return "AGOTADO";
    }
    return p.isStockBajo() ? "STOCK BAJO" : "OK";
}
```

---

## 3. Código Rust Implementado (`rust-module/`)

El módulo convertido se estructuró como un paquete Cargo (`fernys_inventario`, edición Rust 2021) sin dependencias externas, organizado en:

- `rust-module/Cargo.toml`: manifiesto del paquete con librería (`src/lib.rs`) y binario demostrativo (`src/main.rs`).
- `rust-module/src/errores.rs`: definición de `ErrorInventario` implementando `fmt::Display` y `std::error::Error`.
- `rust-module/src/modelos.rs`: traits `ResumenEntidad` y `GestionCatalogo<T>`, enums `EstadoStock` y `TipoMovimiento`, y structs `Categoria`, `Subcategoria`, `Producto` y `MovimientoInventario`.
- `rust-module/src/servicio.rs`: `ServicioInventario`, lógica de movimientos, actualización de stock mínimo, filtrado combinado, cálculo de KPIs (`ResumenInventario`), catálogo demostrativo de Ferny's Pizza (`datos_demo_fernys`) y pruebas unitarias.
- `rust-module/src/main.rs`: programa de consola que demuestra el flujo completo de inventario.

### 3.1 Manejo de errores y tipos algebraicos (`src/errores.rs` y `src/modelos.rs`)

```rust
#[derive(Debug, Clone, PartialEq, Eq)]
pub enum ErrorInventario {
    ProductoNoEncontrado(u32),
    ProductoInactivo(u32),
    CantidadInvalida { operacion: String, cantidad: i32 },
    StockInsuficiente { producto: String, disponible: i32, solicitado: i32 },
    StockMinimoInvalido(i32),
    TipoMovimientoNoSoportado(String),
}
```

```rust
pub trait ResumenEntidad {
    fn id(&self) -> u32;
    fn activo(&self) -> bool;
    fn resumen(&self) -> String;
}

pub trait GestionCatalogo<T> {
    fn listar_todos(&self) -> Vec<&T>;
    fn buscar_por_id(&self, id: u32) -> Option<&T>;
    fn desactivar(&mut self, id: u32) -> Result<(), ErrorInventario>;
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum EstadoStock {
    Agotado,
    StockBajo,
    Ok,
}
```

### 3.2 Reglas de negocio de movimientos (`src/servicio.rs`)

```rust
pub fn registrar_movimiento(
    &mut self,
    id_producto: u32,
    tipo: TipoMovimiento,
    cantidad: i32,
    motivo: &str,
    fecha_movimiento: &str,
    id_usuario: u32,
) -> Result<&MovimientoInventario, ErrorInventario> {
    let producto = self
        .productos
        .get_mut(&id_producto)
        .ok_or(ErrorInventario::ProductoNoEncontrado(id_producto))?;

    if !producto.activo {
        return Err(ErrorInventario::ProductoInactivo(id_producto));
    }

    let stock_anterior = producto.stock_actual;
    let (stock_nuevo, cantidad_movimiento) = match tipo {
        TipoMovimiento::Entrada | TipoMovimiento::Devolucion => {
            if cantidad <= 0 {
                return Err(ErrorInventario::CantidadInvalida {
                    operacion: tipo.etiqueta().to_string(),
                    cantidad,
                });
            }
            (stock_anterior + cantidad, cantidad)
        }
        TipoMovimiento::Salida | TipoMovimiento::Venta => {
            if cantidad <= 0 {
                return Err(ErrorInventario::CantidadInvalida {
                    operacion: tipo.etiqueta().to_string(),
                    cantidad,
                });
            }
            if cantidad > stock_anterior {
                return Err(ErrorInventario::StockInsuficiente {
                    producto: producto.nombre.clone(),
                    disponible: stock_anterior,
                    solicitado: cantidad,
                });
            }
            (stock_anterior - cantidad, cantidad)
        }
        TipoMovimiento::Ajuste => {
            if cantidad < 0 {
                return Err(ErrorInventario::CantidadInvalida {
                    operacion: tipo.etiqueta().to_string(),
                    cantidad,
                });
            }
            let diferencia = stock_anterior.abs_diff(cantidad) as i32;
            (cantidad, diferencia)
        }
    };

    producto.stock_actual = stock_nuevo;
    let nombre_producto = producto.nombre.clone();
    let motivo_final = if motivo.trim().is_empty() {
        tipo.etiqueta().to_string()
    } else {
        motivo.trim().to_string()
    };

    let id_movimiento = self.siguiente_id_movimiento;
    self.siguiente_id_movimiento += 1;

    self.movimientos.push(MovimientoInventario {
        id: id_movimiento,
        id_producto,
        nombre_producto,
        id_usuario,
        tipo_movimiento: tipo,
        cantidad: cantidad_movimiento,
        stock_anterior,
        stock_nuevo,
        motivo: motivo_final,
        fecha_movimiento: fecha_movimiento.to_string(),
    });

    Ok(self.movimientos.last().expect("movimiento recién insertado"))
}
```

---

## 4. Comparación Técnica: Java vs. Rust

| Dimensión técnica | Java 21 (`FernysPizza-POS`) | Rust (`fernys_inventario`) |
|---|---|---|
| **Sistema de tipos y nulabilidad** | Los tipos de referencia permiten `null` (`Producto p = buscarPorId(id)` requiere validación defensiva `if (p == null)` en cada punto de uso). | No existe `null`; la ausencia se modela explícitamente con `Option<&Producto>` y las variantes válidas de negocio con `enum` (`TipoMovimiento`, `EstadoStock`). El compilador exige exhaustividad en `match`. |
| **Gestión de memoria** | Memoria gestionada automáticamente en tiempo de ejecución por el *Garbage Collector* (GC) de la JVM; múltiples referencias pueden apuntar al mismo objeto mutable. | Modelo de *Ownership* y *Borrowing* verificado en tiempo de compilación: un único dueño por valor, múltiples préstamos inmutables (`&T`) o exactamente un préstamo mutable exclusivo (`&mut T`), sin GC. |
| **Manejo de errores** | Combina valores booleanos de falla (`return false;` en `MDatos`), valores centinela (`-1`) y excepciones JDBC/SQL (`try/catch`). Es posible ignorar un retorno booleano sin advertencia del compilador. | Usa `Result<T, ErrorInventario>` con variantes con contexto (`StockInsuficiente { producto, disponible, solicitado }`). El atributo `#[must_use]` de `Result` obliga a inspeccionar o propagar cada error. |
| **Modelado (POO vs. Traits)** | Herencia de implementación (`Producto extends EntidadBase`), encapsulamiento mediante *getters/setters* e interfaces (`GestionDatos<T>`). | Composición de `struct` sin herencia de clases, polimorfismo estático o dinámico mediante `trait`s (`ResumenEntidad`, `GestionCatalogo<T>`) e implementación explícita de comportamiento (`impl`). |
| **Rendimiento y despliegue** | Ejecución sobre JVM con arranque en caliente (*JIT*) y mayor consumo base de RAM; ideal para ecosistemas empresariales con JDBC, JavaFX y JasperReports. | Compilación directa a binario nativo (`x86_64-pc-windows-gnu`), arranque instantáneo, ejecución determinista sin pausas de GC y consumo mínimo de memoria. |

---

## 5. Reflexión Técnica y Aprendizajes

1. **Eliminación de ambigüedades en tiempo de compilación:** En Java, el tipo de movimiento se recibe como `String` (`"ENTRADA"`, `"SALIDA"`, `"AJUSTE"`), lo que obliga a normalizar con `.trim().toUpperCase()` y validar cadenas en tiempo de ejecución en varios puntos (`MDatos` y `CPrincipal`). En Rust, transformar esa entrada una sola vez a `TipoMovimiento` mediante `FromStr` garantiza que toda la lógica interna trabaje sobre un conjunto cerrado de variantes verificadas por el compilador.
2. **Trazabilidad superior frente a retornos booleanos:** Al convertir `registrarMovimientoInventario` de `boolean` en Java a `Result<&MovimientoInventario, ErrorInventario>` en Rust, el llamador distingue de inmediato si una operación falló por producto inexistente, baja lógica, cantidad inválida o stock insuficiente, sin depender de duplicar validaciones en la capa de interfaz.
3. **Disciplina del *Borrow Checker*:** Al mutar `self.productos.get_mut(&id_producto)` y luego insertar en `self.movimientos`, Rust impide conservar referencias prestadas hacia `producto` mientras se modifica otro campo o se mueve un valor. Separar la lectura del nombre (`producto.nombre.clone()`) y liberar el préstamo mutable antes de construir el registro produce un flujo de datos más explícito y libre de condiciones de carrera.
4. **Complementariedad tecnológica:** Java junto con JavaFX, UCanAccess y JasperReports ofrece productividad inmediata para interfaces gráficas de escritorio, conectividad JDBC heredada y reportería corporativa; por su parte, Rust destaca en motores de reglas de negocio, validación de invariantes críticas, concurrencia segura y utilidades de alto rendimiento con pruebas unitarias integradas (`cargo test`) y análisis estático (`cargo clippy`).

---

## 6. Verificación de Compilación y Pruebas

El módulo fue compilado y verificado localmente con la toolchain `rustc 1.100.1` / `cargo 1.100.1`:

- `cargo clippy --all-targets -- -D warnings`: **0 advertencias** y **0 errores**.
- `cargo test`: **9 pruebas unitarias aprobadas** (`9 passed; 0 failed`), cubriendo entradas, salidas con rechazo de stock insuficiente, ajustes con diferencia absoluta, ventas/devoluciones, baja lógica, actualización de stock mínimo, clasificación de alertas, filtros combinados y conversión `FromStr`.
- `cargo run`: ejecución demostrativa verificada sobre catálogo representativo de Ferny's Pizza (Pepperoni, Hawaiana, Star Supreme, Boneless BBQ, Aderezo Ranch 2 oz y Coca-Cola 600 ml).
