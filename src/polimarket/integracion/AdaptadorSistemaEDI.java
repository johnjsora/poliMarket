package polimarket.integracion;

import polimarket.integracion.externo.SistemaPedidosEDI;
import polimarket.modelo.DetalleOrdenCompra;
import polimarket.modelo.OrdenCompra;

/**
 * PATRÓN ADAPTER (GoF, estructural) - rol: Adaptador (adaptador de objetos).
 *
 * Implementa la interfaz que PoliMarket espera (IPasarelaProveedor) y, por dentro, traduce la
 * OrdenCompra al formato EDI del sistema del proveedor (SistemaPedidosEDI), interpreta su código
 * de error y convierte el número de acuse en el comprobante de texto que usa PoliMarket.
 * Ni ProveedoresComponent ni los clientes conocen la API EDI.
 */
public class AdaptadorSistemaEDI implements IPasarelaProveedor {

    /** NIT de PoliMarket como comprador ante los proveedores. */
    public static final String NIT_POLIMARKET = "901999888-1";

    private final SistemaPedidosEDI sistemaExterno;

    public AdaptadorSistemaEDI(SistemaPedidosEDI sistemaExterno) {
        this.sistemaExterno = sistemaExterno;
    }

    @Override
    public String confirmarDespacho(OrdenCompra orden) {
        // 1. Traducir el objeto de PoliMarket al formato del sistema externo.
        String[] lineas = new String[orden.getDetalles().size()];
        for (int i = 0; i < lineas.length; i++) {
            DetalleOrdenCompra d = orden.getDetalles().get(i);
            lineas[i] = d.getProducto().getCodigoSku() + "|" + d.getCantidadSolicitada() + "|"
                    + Math.round(d.getPrecioCompra());
        }
        // 2. Invocar la API incompatible.
        int acuse = sistemaExterno.transmitirPedido(NIT_POLIMARKET, lineas);
        // 3. Traducir la respuesta (código de error / acuse) a lo que espera PoliMarket.
        if (acuse < 0) {
            throw new IllegalStateException("El sistema EDI del proveedor rechazó la orden " + orden.getNumeroOrden());
        }
        return "Orden " + orden.getNumeroOrden() + " confirmada por EDI: " + sistemaExterno.consultarAcuse(acuse);
    }
}
