package polimarket.integracion;

import polimarket.modelo.OrdenCompra;

/**
 * Implementación directa del Objetivo para proveedores que no tienen sistema propio:
 * la factura la genera el modelo Proveedor de PoliMarket (comportamiento de U2).
 */
public class PasarelaProveedorInterna implements IPasarelaProveedor {

    @Override
    public String confirmarDespacho(OrdenCompra orden) {
        return orden.getProveedor().emitirFacturaProveedor();
    }
}
