package polimarket.patrones;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import polimarket.integracion.AdaptadorSistemaEDI;
import polimarket.integracion.IPasarelaProveedor;
import polimarket.integracion.externo.SistemaPedidosEDI;
import polimarket.modelo.OrdenCompra;
import polimarket.modelo.Producto;
import polimarket.modelo.Proveedor;

/** Adapter: PoliMarket usa IPasarelaProveedor aunque el proveedor exponga una API EDI distinta. */
class AdapterTest {

    @Test
    void elAdaptadorTraduceLaOrdenAlSistemaEdiYDevuelveElAcuse() {
        Proveedor proveedor = new Proveedor(99, "900-9", "Proveedor EDI prueba", "", "", "");
        Producto agua = new Producto(903, "T-003", "Agua prueba", "", 1000f, 5, 0);
        proveedor.agregarProductoSuministrado(agua);
        OrdenCompra orden = new OrdenCompra(77, proveedor);
        orden.agregarDetalle(agua, 12, 600f);
        orden.generarOrden();

        IPasarelaProveedor pasarela = new AdaptadorSistemaEDI(new SistemaPedidosEDI("900-9"));
        String comprobante = pasarela.confirmarDespacho(orden);

        assertTrue(comprobante.contains("OC-000077"), comprobante);
        assertTrue(comprobante.contains("ACK 900-9"), comprobante);
        assertTrue(comprobante.contains("1 línea(s) EDI"), comprobante);
    }
}
