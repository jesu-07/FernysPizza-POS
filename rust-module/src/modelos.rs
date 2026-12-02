use std::fmt;
use std::str::FromStr;

use crate::errores::ErrorInventario;

/// Contrato equivalente a `EntidadBase::getResumen()` en Java.
pub trait ResumenEntidad {
    fn id(&self) -> u32;
    fn activo(&self) -> bool;
    fn resumen(&self) -> String;
}

/// Contrato equivalente a la interfaz genérica `GestionDatos<T>` en Java.
pub trait GestionCatalogo<T> {
    fn listar_todos(&self) -> Vec<&T>;
    fn buscar_por_id(&self, id: u32) -> Option<&T>;
    fn desactivar(&mut self, id: u32) -> Result<(), ErrorInventario>;
}

/// Clasificación visual y operativa del nivel de existencias de un producto.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum EstadoStock {
    Agotado,
    StockBajo,
    Ok,
}

impl EstadoStock {
    pub fn etiqueta(self) -> &'static str {
        match self {
            Self::Agotado => "AGOTADO",
            Self::StockBajo => "STOCK BAJO",
            Self::Ok => "OK",
        }
    }
}

impl fmt::Display for EstadoStock {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        f.write_str(self.etiqueta())
    }
}

/// Tipos de movimiento admitidos por la bitácora de inventario.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum TipoMovimiento {
    Entrada,
    Salida,
    Ajuste,
    Venta,
    Devolucion,
}

impl TipoMovimiento {
    pub fn etiqueta(self) -> &'static str {
        match self {
            Self::Entrada => "ENTRADA",
            Self::Salida => "SALIDA",
            Self::Ajuste => "AJUSTE",
            Self::Venta => "VENTA",
            Self::Devolucion => "DEVOLUCION",
        }
    }
}

impl fmt::Display for TipoMovimiento {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        f.write_str(self.etiqueta())
    }
}

impl FromStr for TipoMovimiento {
    type Err = ErrorInventario;

    fn from_str(s: &str) -> Result<Self, Self::Err> {
        match s.trim().to_uppercase().as_str() {
            "ENTRADA" => Ok(Self::Entrada),
            "SALIDA" => Ok(Self::Salida),
            "AJUSTE" => Ok(Self::Ajuste),
            "VENTA" => Ok(Self::Venta),
            "DEVOLUCION" => Ok(Self::Devolucion),
            _ => Err(ErrorInventario::TipoMovimientoNoSoportado(s.trim().to_string())),
        }
    }
}

/// Categoría del catálogo de productos.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct Categoria {
    pub id: u32,
    pub nombre: String,
    pub descripcion: String,
    pub activo: bool,
}

impl ResumenEntidad for Categoria {
    fn id(&self) -> u32 {
        self.id
    }

    fn activo(&self) -> bool {
        self.activo
    }

    fn resumen(&self) -> String {
        if self.activo {
            self.nombre.clone()
        } else {
            format!("{} (Inactiva)", self.nombre)
        }
    }
}

/// Subcategoría asociada a una categoría padre.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct Subcategoria {
    pub id: u32,
    pub id_categoria: u32,
    pub nombre: String,
    pub descripcion: String,
    pub activo: bool,
}

impl ResumenEntidad for Subcategoria {
    fn id(&self) -> u32 {
        self.id
    }

    fn activo(&self) -> bool {
        self.activo
    }

    fn resumen(&self) -> String {
        if self.activo {
            self.nombre.clone()
        } else {
            format!("{} (Inactiva)", self.nombre)
        }
    }
}

/// Entidad de producto equivalente a `application.Modelo.Producto`.
#[derive(Debug, Clone, PartialEq)]
pub struct Producto {
    pub id: u32,
    pub sku: String,
    pub nombre: String,
    pub descripcion: String,
    pub id_subcategoria: u32,
    pub precio_compra: f64,
    pub precio_venta: f64,
    pub stock_actual: i32,
    pub stock_minimo: i32,
    pub unidad_medida: String,
    pub imagen_ruta: String,
    pub activo: bool,
}

impl Producto {
    pub fn es_stock_bajo(&self) -> bool {
        self.stock_actual <= self.stock_minimo
    }

    pub fn estado_stock(&self) -> EstadoStock {
        if self.stock_actual <= 0 {
            EstadoStock::Agotado
        } else if self.es_stock_bajo() {
            EstadoStock::StockBajo
        } else {
            EstadoStock::Ok
        }
    }
}

impl ResumenEntidad for Producto {
    fn id(&self) -> u32 {
        self.id
    }

    fn activo(&self) -> bool {
        self.activo
    }

    fn resumen(&self) -> String {
        format!(
            "{} | ${:.2} | Stock: {}",
            self.nombre, self.precio_venta, self.stock_actual
        )
    }
}

impl fmt::Display for Producto {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        write!(
            f,
            "[{}] {} ({}) - Stock: {}/{} {} [{}]",
            self.sku,
            self.nombre,
            self.id,
            self.stock_actual,
            self.stock_minimo,
            self.unidad_medida,
            self.estado_stock()
        )
    }
}

/// Registro histórico de un movimiento aplicado a un producto.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct MovimientoInventario {
    pub id: u32,
    pub id_producto: u32,
    pub nombre_producto: String,
    pub id_usuario: u32,
    pub tipo_movimiento: TipoMovimiento,
    pub cantidad: i32,
    pub stock_anterior: i32,
    pub stock_nuevo: i32,
    pub motivo: String,
    pub fecha_movimiento: String,
}

impl ResumenEntidad for MovimientoInventario {
    fn id(&self) -> u32 {
        self.id
    }

    fn activo(&self) -> bool {
        true
    }

    fn resumen(&self) -> String {
        format!(
            "{} | {} | {} -> {}",
            self.tipo_movimiento, self.nombre_producto, self.stock_anterior, self.stock_nuevo
        )
    }
}

impl fmt::Display for MovimientoInventario {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        write!(
            f,
            "#{} [{}] {} | {} ({} -> {}) | {}",
            self.id,
            self.fecha_movimiento,
            self.tipo_movimiento,
            self.nombre_producto,
            self.stock_anterior,
            self.stock_nuevo,
            self.motivo
        )
    }
}
