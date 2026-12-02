use std::error::Error;
use std::fmt;

/// Errores tipados del dominio de inventario.
#[derive(Debug, Clone, PartialEq, Eq)]
pub enum ErrorInventario {
    ProductoNoEncontrado(u32),
    ProductoInactivo(u32),
    CantidadInvalida { operacion: String, cantidad: i32 },
    StockInsuficiente { producto: String, disponible: i32, solicitado: i32 },
    StockMinimoInvalido(i32),
    TipoMovimientoNoSoportado(String),
}

impl fmt::Display for ErrorInventario {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        match self {
            Self::ProductoNoEncontrado(id) => {
                write!(f, "No existe un producto registrado con ID {id}.")
            }
            Self::ProductoInactivo(id) => {
                write!(f, "El producto con ID {id} se encuentra dado de baja lógica.")
            }
            Self::CantidadInvalida { operacion, cantidad } => {
                write!(f, "Cantidad inválida ({cantidad}) para la operación {operacion}.")
            }
            Self::StockInsuficiente { producto, disponible, solicitado } => {
                write!(
                    f,
                    "Stock insuficiente para '{producto}': disponible {disponible}, solicitado {solicitado}."
                )
            }
            Self::StockMinimoInvalido(valor) => {
                write!(f, "El stock mínimo ({valor}) debe ser mayor o igual a 0.")
            }
            Self::TipoMovimientoNoSoportado(tipo) => {
                write!(f, "Tipo de movimiento no soportado: '{tipo}'.")
            }
        }
    }
}

impl Error for ErrorInventario {}
