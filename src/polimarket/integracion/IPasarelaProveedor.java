package polimarket.integracion;

import polimarket.modelo.OrdenCompra;

/**
 * PATRÓN ADAPTER (GoF, estructural) - rol: Objetivo (Target).
 *
 * Problema: el enunciado plantea que cada área (y cada empresa proveedora) tiene su propio
 * sistema de información. Cuando un proveedor despacha una orden de compra, PoliMarket debe
 * confirmarlo en el sistema de ese proveedor, y cada sistema expone una API distinta.
 *
 * Solución: ProveedoresComponent trabaja siempre contra esta interfaz. Para cada sistema
 * externo con una API incompatible se escribe un adaptador que la traduce.
 */
public interface IPasarelaProveedor {

    /**
     * Comunica al sistema del proveedor que despache la orden y devuelve el comprobante
     * (factura o acuse) en el formato que entiende PoliMarket.
     */
    String confirmarDespacho(OrdenCompra orden);
}
