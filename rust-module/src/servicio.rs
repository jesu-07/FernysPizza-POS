use std::cmp::Ordering;
use std::collections::HashMap;

use crate::errores::ErrorInventario;
use crate::modelos::{
    Categoria, GestionCatalogo, MovimientoInventario, Producto, Subcategoria, TipoMovimiento,
};

/// Criterios de filtrado para consultar existencias de inventario.
#[derive(Debug, Clone, Default)]
pub struct FiltroInventario {
    pub texto: String,
    pub id_categoria: Option<u32>,
    pub solo_stock_bajo: bool,
}

/// Elemento resumido para el banner de alertas de stock bajo.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct AlertaProducto {
    pub id_producto: u32,
    pub nombre: String,
    pub stock_actual: i32,
    pub stock_minimo: i32,
}

/// Indicadores clave (KPIs) equivalentes al tablero de inventario en JavaFX.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct ResumenInventario {
    pub total_productos_activos: usize,
    pub total_stock_bajo: usize,
    pub total_unidades: i64,
    pub alertas: Vec<AlertaProducto>,
    pub mensaje_alerta: String,
}

/// Servicio central de gestión de inventario en memoria.
#[derive(Debug, Default)]
pub struct ServicioInventario {
    categorias: HashMap<u32, Categoria>,
    subcategorias: HashMap<u32, Subcategoria>,
    productos: HashMap<u32, Producto>,
    movimientos: Vec<MovimientoInventario>,
    siguiente_id_movimiento: u32,
}

impl ServicioInventario {
    pub fn nuevo() -> Self {
        Self {
            categorias: HashMap::new(),
            subcategorias: HashMap::new(),
            productos: HashMap::new(),
            movimientos: Vec::new(),
            siguiente_id_movimiento: 1,
        }
    }

    pub fn agregar_categoria(&mut self, categoria: Categoria) {
        self.categorias.insert(categoria.id, categoria);
    }

    pub fn agregar_subcategoria(&mut self, subcategoria: Subcategoria) {
        self.subcategorias.insert(subcategoria.id, subcategoria);
    }

    pub fn agregar_producto(&mut self, producto: Producto) {
        self.productos.insert(producto.id, producto);
    }

    pub fn listar_categorias_activas(&self) -> Vec<&Categoria> {
        let mut lista: Vec<&Categoria> = self.categorias.values().filter(|c| c.activo).collect();
        lista.sort_by(|a, b| a.nombre.cmp(&b.nombre));
        lista
    }

    pub fn nombre_subcategoria(&self, id_subcategoria: u32) -> &str {
        self.subcategorias
            .get(&id_subcategoria)
            .map(|s| s.nombre.as_str())
            .unwrap_or("Sin subcategoría")
    }

    pub fn listar_productos_activos(&self) -> Vec<&Producto> {
        let mut lista: Vec<&Producto> = self.productos.values().filter(|p| p.activo).collect();
        lista.sort_by(|a, b| a.nombre.cmp(&b.nombre));
        lista
    }

    pub fn listar_productos_stock_bajo(&self) -> Vec<&Producto> {
        let mut lista: Vec<&Producto> = self
            .productos
            .values()
            .filter(|p| p.activo && p.es_stock_bajo())
            .collect();
        lista.sort_by(|a, b| {
            a.stock_actual
                .cmp(&b.stock_actual)
                .then_with(|| a.nombre.cmp(&b.nombre))
        });
        lista
    }

    pub fn filtrar_inventario(&self, filtro: &FiltroInventario) -> Vec<&Producto> {
        let texto_normalizado = filtro.texto.trim().to_lowercase();
        let mut resultado = Vec::new();

        for producto in self.listar_productos_activos() {
            if filtro.solo_stock_bajo && !producto.es_stock_bajo() {
                continue;
            }
            if let Some(id_cat) = filtro.id_categoria {
                let pertenece = self
                    .subcategorias
                    .get(&producto.id_subcategoria)
                    .is_some_and(|sub| sub.id_categoria == id_cat);
                if !pertenece {
                    continue;
                }
            }
            if !texto_normalizado.is_empty() {
                let coincide_nombre = producto.nombre.to_lowercase().contains(&texto_normalizado);
                let coincide_sku = producto.sku.to_lowercase().contains(&texto_normalizado);
                if !coincide_nombre && !coincide_sku {
                    continue;
                }
            }
            resultado.push(producto);
        }

        resultado
    }

    pub fn calcular_resumen(&self) -> ResumenInventario {
        let activos = self.listar_productos_activos();
        let total_productos_activos = activos.len();
        let mut total_stock_bajo = 0usize;
        let mut total_unidades = 0i64;
        let mut alertas = Vec::new();

        for p in activos {
            total_unidades += i64::from(p.stock_actual.max(0));
            if p.es_stock_bajo() {
                total_stock_bajo += 1;
                alertas.push(AlertaProducto {
                    id_producto: p.id,
                    nombre: p.nombre.clone(),
                    stock_actual: p.stock_actual,
                    stock_minimo: p.stock_minimo,
                });
            }
        }

        let mensaje_alerta = if total_stock_bajo > 0 {
            let resumen_productos: Vec<String> = alertas
                .iter()
                .take(5)
                .map(|a| format!("{} ({}/{})", a.nombre, a.stock_actual, a.stock_minimo))
                .collect();
            let sufijo = if total_stock_bajo > 5 {
                format!(" y {} más.", total_stock_bajo - 5)
            } else {
                ".".to_string()
            };
            format!(
                "ALERTA DE INVENTARIO BAJO: {} producto(s) en mínimo o agotados: {}{}",
                total_stock_bajo,
                resumen_productos.join(", "),
                sufijo
            )
        } else {
            "Inventario saludable: todos los productos activos están por encima de su stock mínimo."
                .to_string()
        };

        ResumenInventario {
            total_productos_activos,
            total_stock_bajo,
            total_unidades,
            alertas,
            mensaje_alerta,
        }
    }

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

    pub fn actualizar_stock_minimo(
        &mut self,
        id_producto: u32,
        nuevo_minimo: i32,
    ) -> Result<(), ErrorInventario> {
        if nuevo_minimo < 0 {
            return Err(ErrorInventario::StockMinimoInvalido(nuevo_minimo));
        }
        let producto = self
            .productos
            .get_mut(&id_producto)
            .ok_or(ErrorInventario::ProductoNoEncontrado(id_producto))?;
        producto.stock_minimo = nuevo_minimo;
        Ok(())
    }

    pub fn filtrar_movimientos(
        &self,
        fecha_prefijo: Option<&str>,
        tipo_filtro: Option<TipoMovimiento>,
        texto_producto: Option<&str>,
    ) -> Vec<&MovimientoInventario> {
        let texto = texto_producto.unwrap_or("").trim().to_lowercase();
        let fecha = fecha_prefijo.unwrap_or("").trim();

        let mut resultado: Vec<&MovimientoInventario> = self
            .movimientos
            .iter()
            .filter(|m| {
                if !fecha.is_empty() && !m.fecha_movimiento.starts_with(fecha) {
                    return false;
                }
                if let Some(tipo) = tipo_filtro {
                    if m.tipo_movimiento != tipo {
                        return false;
                    }
                }
                if !texto.is_empty() {
                    let coincide_nombre = m.nombre_producto.to_lowercase().contains(&texto);
                    let coincide_sku = self
                        .productos
                        .get(&m.id_producto)
                        .is_some_and(|p| p.sku.to_lowercase().contains(&texto));
                    if !coincide_nombre && !coincide_sku {
                        return false;
                    }
                }
                true
            })
            .collect();

        resultado.sort_by_key(|a| std::cmp::Reverse(a.id));
        resultado
    }
}

impl GestionCatalogo<Producto> for ServicioInventario {
    fn listar_todos(&self) -> Vec<&Producto> {
        let mut lista: Vec<&Producto> = self.productos.values().collect();
        lista.sort_by(|a, b| {
            match (a.activo, b.activo) {
                (true, false) => Ordering::Less,
                (false, true) => Ordering::Greater,
                _ => a.nombre.cmp(&b.nombre),
            }
        });
        lista
    }

    fn buscar_por_id(&self, id: u32) -> Option<&Producto> {
        self.productos.get(&id)
    }

    fn desactivar(&mut self, id: u32) -> Result<(), ErrorInventario> {
        let producto = self
            .productos
            .get_mut(&id)
            .ok_or(ErrorInventario::ProductoNoEncontrado(id))?;
        producto.activo = false;
        Ok(())
    }
}

/// Construye un catálogo representativo con productos reales de Ferny's Pizza.
pub fn datos_demo_fernys() -> ServicioInventario {
    let mut servicio = ServicioInventario::nuevo();

    servicio.agregar_categoria(Categoria {
        id: 1,
        nombre: "Pizzas".to_string(),
        descripcion: "Especialidades horneadas".to_string(),
        activo: true,
    });
    servicio.agregar_categoria(Categoria {
        id: 2,
        nombre: "Boneless y Complementos".to_string(),
        descripcion: "Entradas y acompañamientos".to_string(),
        activo: true,
    });
    servicio.agregar_categoria(Categoria {
        id: 3,
        nombre: "Aderezos y Extras".to_string(),
        descripcion: "Salsas e ingredientes adicionales".to_string(),
        activo: true,
    });
    servicio.agregar_categoria(Categoria {
        id: 4,
        nombre: "Bebidas".to_string(),
        descripcion: "Refrescos en presentación 600 ml y 2 L".to_string(),
        activo: true,
    });

    servicio.agregar_subcategoria(Subcategoria {
        id: 1,
        id_categoria: 1,
        nombre: "Pizzas Clásicas".to_string(),
        descripcion: "Especialidades tradicionales".to_string(),
        activo: true,
    });
    servicio.agregar_subcategoria(Subcategoria {
        id: 2,
        id_categoria: 1,
        nombre: "Pizzas Especiales".to_string(),
        descripcion: "Especialidades de la casa".to_string(),
        activo: true,
    });
    servicio.agregar_subcategoria(Subcategoria {
        id: 3,
        id_categoria: 2,
        nombre: "Boneless".to_string(),
        descripcion: "Trocitos de pollo con salsa".to_string(),
        activo: true,
    });
    servicio.agregar_subcategoria(Subcategoria {
        id: 4,
        id_categoria: 3,
        nombre: "Aderezos 2 oz".to_string(),
        descripcion: "Porciones individuales".to_string(),
        activo: true,
    });
    servicio.agregar_subcategoria(Subcategoria {
        id: 5,
        id_categoria: 4,
        nombre: "Refrescos 600 ml".to_string(),
        descripcion: "Bebida individual".to_string(),
        activo: true,
    });

    let productos_iniciales = vec![
        Producto {
            id: 1,
            sku: "PIZ-01".to_string(),
            nombre: "Pizza Pepperoni".to_string(),
            descripcion: "Queso y pepperoni".to_string(),
            id_subcategoria: 1,
            precio_compra: 55.0,
            precio_venta: 110.0,
            stock_actual: 28,
            stock_minimo: 10,
            unidad_medida: "pza".to_string(),
            imagen_ruta: "imagenes/01_pepperoni.jpg".to_string(),
            activo: true,
        },
        Producto {
            id: 2,
            sku: "PIZ-02".to_string(),
            nombre: "Pizza Hawaiana".to_string(),
            descripcion: "Queso, jamón y piña".to_string(),
            id_subcategoria: 1,
            precio_compra: 75.0,
            precio_venta: 170.0,
            stock_actual: 8,
            stock_minimo: 10,
            unidad_medida: "pza".to_string(),
            imagen_ruta: "imagenes/02_hawaiana.jpg".to_string(),
            activo: true,
        },
        Producto {
            id: 3,
            sku: "PIZ-11".to_string(),
            nombre: "Star Supreme".to_string(),
            descripcion: "Queso, pepperoni, carne molida y tocino con orilla rellena".to_string(),
            id_subcategoria: 2,
            precio_compra: 145.0,
            precio_venta: 300.0,
            stock_actual: 0,
            stock_minimo: 5,
            unidad_medida: "pza".to_string(),
            imagen_ruta: "imagenes/11_star_supreme.jpg".to_string(),
            activo: true,
        },
        Producto {
            id: 4,
            sku: "BON-01".to_string(),
            nombre: "Boneless BBQ".to_string(),
            descripcion: "Trocitos de pollo bañados en salsa BBQ + ranch".to_string(),
            id_subcategoria: 3,
            precio_compra: 58.0,
            precio_venta: 120.0,
            stock_actual: 18,
            stock_minimo: 8,
            unidad_medida: "orden".to_string(),
            imagen_ruta: "imagenes/14_boneless.jpg".to_string(),
            activo: true,
        },
        Producto {
            id: 5,
            sku: "ADR-01".to_string(),
            nombre: "Aderezo Ranch 2 oz".to_string(),
            descripcion: "Aderezo ranch porción individual".to_string(),
            id_subcategoria: 4,
            precio_compra: 4.5,
            precio_venta: 15.0,
            stock_actual: 9,
            stock_minimo: 15,
            unidad_medida: "pza".to_string(),
            imagen_ruta: "imagenes/16_aderezos.jpg".to_string(),
            activo: true,
        },
        Producto {
            id: 6,
            sku: "REF-01".to_string(),
            nombre: "Coca-Cola 600 ml".to_string(),
            descripcion: "Refresco 600 ml".to_string(),
            id_subcategoria: 5,
            precio_compra: 16.0,
            precio_venta: 30.0,
            stock_actual: 36,
            stock_minimo: 12,
            unidad_medida: "botella".to_string(),
            imagen_ruta: "imagenes/18_coca_cola_600ml.jpg".to_string(),
            activo: true,
        },
    ];

    for p in productos_iniciales {
        servicio.agregar_producto(p);
    }

    servicio
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::modelos::{EstadoStock, ResumenEntidad};

    #[test]
    fn entrada_incrementa_stock_y_registra_movimiento() {
        let mut servicio = datos_demo_fernys();
        let mov = servicio
            .registrar_movimiento(
                2,
                TipoMovimiento::Entrada,
                12,
                "Abastecimiento diario",
                "2026-12-02 10:00",
                1,
            )
            .expect("entrada válida");

        assert_eq!(mov.stock_anterior, 8);
        assert_eq!(mov.stock_nuevo, 20);
        assert_eq!(mov.cantidad, 12);
        assert_eq!(
            servicio.buscar_por_id(2).unwrap().estado_stock(),
            EstadoStock::Ok
        );
    }

    #[test]
    fn salida_rechaza_stock_insuficiente_sin_alterar_existencia() {
        let mut servicio = datos_demo_fernys();
        let err = servicio
            .registrar_movimiento(
                2,
                TipoMovimiento::Salida,
                15,
                "Merma",
                "2026-12-02 11:00",
                1,
            )
            .unwrap_err();

        assert!(matches!(
            err,
            ErrorInventario::StockInsuficiente {
                disponible: 8,
                solicitado: 15,
                ..
            }
        ));
        assert_eq!(servicio.buscar_por_id(2).unwrap().stock_actual, 8);
    }

    #[test]
    fn ajuste_fija_stock_y_calcula_diferencia_absoluta() {
        let mut servicio = datos_demo_fernys();
        let mov = servicio
            .registrar_movimiento(
                1,
                TipoMovimiento::Ajuste,
                22,
                "Conteo físico",
                "2026-12-02 12:00",
                1,
            )
            .expect("ajuste válido");

        assert_eq!(mov.stock_anterior, 28);
        assert_eq!(mov.stock_nuevo, 22);
        assert_eq!(mov.cantidad, 6);
        assert_eq!(servicio.buscar_por_id(1).unwrap().stock_actual, 22);
    }

    #[test]
    fn venta_y_devolucion_actualizan_existencias_y_motivo_por_defecto() {
        let mut servicio = datos_demo_fernys();
        servicio
            .registrar_movimiento(6, TipoMovimiento::Venta, 6, "", "2026-12-02 13:10", 1)
            .expect("venta válida");
        assert_eq!(servicio.buscar_por_id(6).unwrap().stock_actual, 30);

        let dev = servicio
            .registrar_movimiento(
                6,
                TipoMovimiento::Devolucion,
                2,
                "   ",
                "2026-12-02 13:20",
                1,
            )
            .expect("devolución válida");
        assert_eq!(dev.stock_nuevo, 32);
        assert_eq!(dev.motivo, "DEVOLUCION");
    }

    #[test]
    fn rechaza_cantidades_invalidas_y_producto_inactivo() {
        let mut servicio = datos_demo_fernys();
        assert!(matches!(
            servicio.registrar_movimiento(1, TipoMovimiento::Entrada, 0, "Test", "2026-12-02", 1),
            Err(ErrorInventario::CantidadInvalida { cantidad: 0, .. })
        ));
        assert!(matches!(
            servicio.registrar_movimiento(1, TipoMovimiento::Ajuste, -3, "Test", "2026-12-02", 1),
            Err(ErrorInventario::CantidadInvalida { cantidad: -3, .. })
        ));

        servicio.desactivar(4).expect("baja lógica");
        assert!(matches!(
            servicio.registrar_movimiento(4, TipoMovimiento::Entrada, 5, "Test", "2026-12-02", 1),
            Err(ErrorInventario::ProductoInactivo(4))
        ));
        assert!(matches!(
            servicio.registrar_movimiento(999, TipoMovimiento::Entrada, 5, "Test", "2026-12-02", 1),
            Err(ErrorInventario::ProductoNoEncontrado(999))
        ));
    }

    #[test]
    fn resumen_y_alertas_reflejan_agotados_y_stock_bajo() {
        let servicio = datos_demo_fernys();
        let resumen = servicio.calcular_resumen();

        assert_eq!(resumen.total_productos_activos, 6);
        assert_eq!(resumen.total_stock_bajo, 3);
        assert_eq!(resumen.total_unidades, 99);
        assert!(resumen
            .mensaje_alerta
            .starts_with("ALERTA DE INVENTARIO BAJO: 3 producto(s)"));

        let orden_bajo = servicio.listar_productos_stock_bajo();
        assert_eq!(orden_bajo[0].nombre, "Star Supreme");
        assert_eq!(orden_bajo[0].estado_stock(), EstadoStock::Agotado);
        assert_eq!(orden_bajo[1].nombre, "Pizza Hawaiana");
        assert_eq!(orden_bajo[1].estado_stock(), EstadoStock::StockBajo);
    }

    #[test]
    fn actualizar_stock_minimo_cambia_estado_y_valida_negativos() {
        let mut servicio = datos_demo_fernys();
        assert!(matches!(
            servicio.actualizar_stock_minimo(5, -1),
            Err(ErrorInventario::StockMinimoInvalido(-1))
        ));

        servicio
            .actualizar_stock_minimo(5, 5)
            .expect("actualización válida");
        assert_eq!(
            servicio.buscar_por_id(5).unwrap().estado_stock(),
            EstadoStock::Ok
        );
    }

    #[test]
    fn filtros_de_inventario_y_movimientos_funcionan_combinados() {
        let mut servicio = datos_demo_fernys();
        servicio
            .registrar_movimiento(1, TipoMovimiento::Entrada, 5, "Compra", "2026-12-02 09:00", 1)
            .unwrap();
        servicio
            .registrar_movimiento(6, TipoMovimiento::Salida, 4, "Consumo", "2026-12-02 09:30", 1)
            .unwrap();

        let filtro_cat = FiltroInventario {
            texto: "piz".to_string(),
            id_categoria: Some(1),
            solo_stock_bajo: true,
        };
        let encontrados = servicio.filtrar_inventario(&filtro_cat);
        assert_eq!(encontrados.len(), 2);

        let movs_coca = servicio.filtrar_movimientos(
            Some("2026-12-02"),
            Some(TipoMovimiento::Salida),
            Some("REF-01"),
        );
        assert_eq!(movs_coca.len(), 1);
        assert_eq!(movs_coca[0].nombre_producto, "Coca-Cola 600 ml");
        assert!(movs_coca[0].resumen().contains("36 -> 32"));
    }

    #[test]
    fn trait_from_str_parsea_tipos_sin_importar_mayusculas() {
        assert_eq!(
            " entrada ".parse::<TipoMovimiento>().unwrap(),
            TipoMovimiento::Entrada
        );
        assert!("OTRO".parse::<TipoMovimiento>().is_err());
    }
}
