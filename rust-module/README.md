# Módulo de Inventario en Rust (`fernys_inventario`)

Implementación equivalente en Rust del módulo de gestión de inventario de **Ferny's Pizza POS**, desarrollada sin dependencias externas sobre la biblioteca estándar (`std`).

## Estructura del crate

- `src/errores.rs`: enum tipado `ErrorInventario` (`std::error::Error`) para validaciones de negocio.
- `src/modelos.rs`: traits `ResumenEntidad` y `GestionCatalogo<T>`, enums `EstadoStock` y `TipoMovimiento`, y structs `Categoria`, `Subcategoria`, `Producto` y `MovimientoInventario`.
- `src/servicio.rs`: `ServicioInventario`, cálculo de KPIs y alertas (`ResumenInventario`), filtros de existencias y movimientos, baja lógica y batería de pruebas unitarias.
- `src/main.rs`: ejecutable de demostración con catálogo representativo de Ferny's Pizza.

## Comandos de verificación

```bash
cargo test
cargo run
```
