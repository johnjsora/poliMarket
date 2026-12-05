package polimarket.componentes;

import java.util.List;
import java.util.Map;

import polimarket.modelo.Cliente;
import polimarket.modelo.Producto;
import polimarket.modelo.Vendedor;
import polimarket.modelo.Ventas;

/**
 * Interfaz provista por el componente de Ventas.
 * U4: la implementan VentasFacade (Facade, sujeto real) y VentasProxy (Proxy de protección).
 * Los clientes solo conocen esta interfaz, por eso no notan cuál de las dos reciben.
 */
public interface IVentas {

    List<Cliente> listarClientes();

    List<Producto> listarProductosDisponibles(Vendedor v);

    /** Stock en bodega menos las unidades de ventas CONFIRMADAS que aún no salen. */
    int consultarDisponibilidad(Producto p);

    Ventas registrarVenta(Vendedor vendedor, Cliente cliente, Map<Producto, Integer> carrito);

    /**
     * Calcula subtotal, descuento (Strategy), IVA y total de un carrito sin registrar la venta.
     * Lo usa el cliente de escritorio para mostrar los totales antes de confirmar.
     */
    Ventas cotizarVenta(Cliente cliente, Map<Producto, Integer> carrito);

    void cancelarVenta(int idVenta);

    List<Ventas> listarVentas();

    /** Ventas CONFIRMADAS que todavía no tienen entrega programada. */
    List<Ventas> obtenerVentasPendientesDeEntrega();

    Ventas buscarVenta(int idVenta);
}
