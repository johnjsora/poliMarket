package polimarket.componentes;

import polimarket.datos.Bitacora;
import polimarket.eventos.ObservadorStock;
import polimarket.modelo.Producto;

/**
 * PATRÓN OBSERVER (GoF) - rol: Observador concreto.
 *
 * Se suscribe a la Bodega y, cuando un producto queda bajo el stock mínimo, emite la orden de
 * compra al proveedor a través de IBodega, siempre que no haya ya una orden abierta.
 * Entregas, Ventas y la propia Bodega desconocen esta clase: se conecta en PoliMarketComponentes.
 */
public class ReabastecimientoAutomatico implements ObservadorStock {

    private final IBodega bodega;

    public ReabastecimientoAutomatico(IBodega bodega) {
        this.bodega = bodega;
    }

    @Override
    public void stockBajoMinimo(Producto p) {
        Bitacora.registrar("Bodega", p.getNombreProducto() + " quedó bajo el stock mínimo ("
                + p.getStockActual() + "/" + p.getStockMinimo() + ").");
        if (!bodega.tieneOrdenAbierta(p)) {
            bodega.solicitarReabastecimiento(p);
        }
    }
}
