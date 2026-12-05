package polimarket.patrones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

import polimarket.componentes.IBodega;
import polimarket.componentes.IEntregas;
import polimarket.componentes.IProveedores;
import polimarket.componentes.IVentas;
import polimarket.componentes.PoliMarketComponentes;
import polimarket.datos.Bitacora;
import polimarket.modelo.Cliente;
import polimarket.modelo.EstadoOrden;
import polimarket.modelo.OrdenCompra;
import polimarket.modelo.Producto;
import polimarket.modelo.Vendedor;
import polimarket.modelo.Ventas;

/**
 * Prueba de integración sobre los componentes reales ensamblados (Singleton):
 * Proxy -> Facade -> Strategy al vender; Observer al despachar; Adapter al recibir del proveedor.
 */
class FlujoIntegradoTest {

    @Test
    void ventaDespachoYReabastecimientoUsanLosPatrones() {
        PoliMarketComponentes c = PoliMarketComponentes.instancia();
        IVentas ventas = c.ventas();
        IBodega bodega = c.bodega();
        IEntregas entregas = c.entregas();
        IProveedores proveedores = c.proveedores();

        Vendedor carlos = c.recursosHumanos().buscarVendedor(101);           // autorizado en los datos de ejemplo
        Cliente empresa = ventas.listarClientes().get(2);                    // Tiendas El Ahorro SAS (NIT)
        Producto agua = bodega.buscarProducto(7);                            // stock 22, mínimo 20 (Bebidas Andinas, EDI)

        // Proxy + Facade + Strategy
        Ventas venta = ventas.registrarVenta(carlos, empresa, Map.of(agua, 5));
        assertEquals("Cliente empresarial (5%)", venta.getEstrategiaDescuento().getNombre());
        assertEquals(venta.getSubtotal() * 0.05f, venta.getDescuento(), 0.01f);

        // Observer: al despachar, el agua queda en 17 (< 20) y se emite la orden automáticamente.
        int idEntrega = entregas.programarEntrega(venta.getIdVenta(), "Transportes Prueba").getIdEntrega();
        entregas.despacharEntrega(idEntrega);
        assertTrue(bodega.tieneOrdenAbierta(agua));

        // Adapter: el proveedor de bebidas confirma el despacho a través de su sistema EDI.
        OrdenCompra orden = bodega.listarOrdenesCompra().get(0);
        proveedores.despacharOrden(orden.getIdOrden());
        assertEquals(EstadoOrden.EN_TRANSITO, orden.getEstadoOrden());
        String ultimoEvento = Bitacora.getEventos().get(Bitacora.getEventos().size() - 1);
        assertTrue(ultimoEvento.contains("confirmada por EDI"), ultimoEvento);
    }
}
