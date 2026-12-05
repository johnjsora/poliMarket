package polimarket.eventos;

import polimarket.modelo.Producto;

/**
 * PATRÓN OBSERVER (GoF, comportamiento) - rol: Observador.
 *
 * Problema: en U2, EntregasComponent, después de registrar la salida de bodega, invocaba
 * directamente bodega.revisarStockMinimo(venta). Entregas tenía que "saber" que una salida
 * puede disparar un reabastecimiento: acoplamiento entre áreas de negocio separadas.
 *
 * Solución: la Bodega (Sujeto) notifica a todos los observadores suscritos cuando un producto
 * queda bajo su stock mínimo. Quien deba reaccionar (reabastecimiento automático, alertas,
 * bitácora) se suscribe sin que la bodega ni entregas lo conozcan.
 */
public interface ObservadorStock {

    /** La bodega avisa que el producto quedó por debajo de su stock mínimo. */
    void stockBajoMinimo(Producto producto);
}
