use std::io::{self, Write};

use fernys_inventario::{
    datos_demo_fernys, FiltroInventario, GestionCatalogo, ResumenEntidad, ServicioInventario,
    TipoMovimiento,
};

fn imprimir_linea(titulo: &str) {
    println!("\n=== {titulo} ===");
}

fn mostrar_tablero(servicio: &ServicioInventario) {
    let resumen = servicio.calcular_resumen();
    println!(
        "Productos activos: {} | En alerta/bajo stock: {} | Unidades totales: {}",
        resumen.total_productos_activos, resumen.total_stock_bajo, resumen.total_unidades
    );
    println!("Banner: {}", resumen.mensaje_alerta);

    println!("\nExistencias actuales:");
    for p in servicio.listar_productos_activos() {
        let sub = servicio.nombre_subcategoria(p.id_subcategoria);
        println!("  - {} | Subcategoría: {}", p, sub);
    }
}

fn ejecutar_demostracion(servicio: &mut ServicioInventario) {
    imprimir_linea("ESTADO INICIAL DEL INVENTARIO (FERNY'S PIZZA POS)");
    mostrar_tablero(servicio);

    imprimir_linea("1. APLICANDO ENTRADA A STAR SUPREME (ID 3, +10 pzas)");
    match servicio.registrar_movimiento(
        3,
        TipoMovimiento::Entrada,
        10,
        "Preparación de lote vespertino",
        "2026-12-02 16:00",
        1,
    ) {
        Ok(mov) => println!("OK: {mov}"),
        Err(err) => println!("Error: {err}"),
    }

    imprimir_linea("2. INTENTANDO SALIDA EXCESIVA EN PIZZA HAWAIANA (ID 2, -20 pzas)");
    match servicio.registrar_movimiento(
        2,
        TipoMovimiento::Salida,
        20,
        "Salida errónea de prueba",
        "2026-12-02 16:05",
        1,
    ) {
        Ok(mov) => println!("OK: {mov}"),
        Err(err) => println!("Controlado con Result::Err -> {err}"),
    }

    imprimir_linea("3. APLICANDO AJUSTE FÍSICO EN COCA-COLA 600 ML (ID 6 -> 30 botellas)");
    if let Ok(mov) = servicio.registrar_movimiento(
        6,
        TipoMovimiento::Ajuste,
        30,
        "Conteo físico en refrigerador",
        "2026-12-02 16:10",
        1,
    ) {
        println!("OK: {mov}");
    }

    imprimir_linea("4. ACTUALIZANDO STOCK MÍNIMO DE ADEREZO RANCH (ID 5 -> mínimo 8)");
    if let Err(err) = servicio.actualizar_stock_minimo(5, 8) {
        println!("Error: {err}");
    } else if let Some(prod) = servicio.buscar_por_id(5) {
        println!("Actualizado: {}", prod.resumen());
    }

    imprimir_linea("5. CONSULTA FILTRADA: SOLO PRODUCTOS CON STOCK BAJO");
    let filtro = FiltroInventario {
        solo_stock_bajo: true,
        ..Default::default()
    };
    for p in servicio.filtrar_inventario(&filtro) {
        println!("  * {p}");
    }

    imprimir_linea("6. BITÁCORA DE MOVIMIENTOS REGISTRADOS (ORDEN DESCENDENTE)");
    for mov in servicio.filtrar_movimientos(Some("2026-12-02"), None, None) {
        println!("  {mov}");
    }

    imprimir_linea("RESUMEN FINAL DE INVENTARIO");
    mostrar_tablero(servicio);
    let _ = io::stdout().flush();
}

fn main() {
    let mut servicio = datos_demo_fernys();
    ejecutar_demostracion(&mut servicio);
}
