pub mod errores;
pub mod modelos;
pub mod servicio;

pub use errores::ErrorInventario;
pub use modelos::{
    Categoria, EstadoStock, GestionCatalogo, MovimientoInventario, Producto, ResumenEntidad,
    Subcategoria, TipoMovimiento,
};
pub use servicio::{
    datos_demo_fernys, AlertaProducto, FiltroInventario, ResumenInventario, ServicioInventario,
};
