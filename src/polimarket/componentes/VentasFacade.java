package polimarket.componentes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import polimarket.datos.Bitacora;
import polimarket.datos.RepositorioPoliMarket;
import polimarket.modelo.Cliente;
import polimarket.modelo.EstadoVenta;
import polimarket.modelo.Producto;
import polimarket.modelo.Vendedor;
import polimarket.modelo.Ventas;
import polimarket.modelo.descuentos.SelectorEstrategiaDescuento;

/**
 * Componente de negocio de Ventas (provee IVentas; requiere IBodega).
 * RF2: Registrar ventas (listado de clientes y productos disponibles).
 *
 * PATRÓN FACADE (GoF, estructural) - formalizado en U4.
 *   Ofrece a los clientes una interfaz simple (IVentas) sobre un subsistema de varias clases:
 *   Vendedor, Ventas, DetalleVenta, Cliente, Producto, Bodega y las estrategias de descuento.
 *   Un registro de venta es UNA llamada para el cliente; la fachada coordina internamente
 *   la validación de disponibilidad, la creación de la venta, sus líneas, el descuento y los totales.
 *
 *   U4: la validación de autorización de RH salió de esta clase y pasó a {@link VentasProxy}
 *   (responsabilidad única). En U2 esta clase dependía de IRecursosHumanos; ahora no.
 */
public class VentasFacade implements IVentas {

    private final RepositorioPoliMarket repo = RepositorioPoliMarket.instancia();
    private final IBodega bodega;

    public VentasFacade(IBodega bodega) {
        this.bodega = bodega;
    }

    @Override
    public List<Cliente> listarClientes() {
        return repo.getClientes();
    }

    @Override
    public List<Producto> listarProductosDisponibles(Vendedor v) {
        return v.consultarProductosDisponibles();
    }

    /** Unidades de ventas CONFIRMADAS: vendidas pero aún no han salido de bodega. */
    private int cantidadComprometida(Producto p) {
        int total = 0;
        for (Ventas venta : listarVentas()) {
            if (venta.getEstadoVenta() == EstadoVenta.CONFIRMADA) {
                total += venta.getCantidadDe(p);
            }
        }
        return total;
    }

    @Override
    public int consultarDisponibilidad(Producto p) {
        return Math.max(0, bodega.consultarStock(p) - cantidadComprometida(p));
    }

    @Override
    public Ventas registrarVenta(Vendedor vendedor, Cliente cliente, Map<Producto, Integer> carrito) {
        if (carrito.isEmpty()) {
            throw new IllegalArgumentException("Agregue al menos un producto a la venta.");
        }
        // Se valida la disponibilidad antes de crear la venta para no dejar ventas incompletas.
        for (Map.Entry<Producto, Integer> item : carrito.entrySet()) {
            if (consultarDisponibilidad(item.getKey()) < item.getValue()) {
                throw new IllegalStateException("No hay disponibilidad suficiente de "
                        + item.getKey().getNombreProducto() + " (disponible: "
                        + consultarDisponibilidad(item.getKey()) + ", solicitado: " + item.getValue() + ").");
            }
        }
        Ventas venta = vendedor.gestionarVenta(cliente);
        for (Map.Entry<Producto, Integer> item : carrito.entrySet()) {
            if (!venta.consultarDisponibilidadBodega(bodega.getBodega(), item.getKey())) {
                venta.cancelarVenta();
                throw new IllegalStateException("La bodega no tiene existencias de " + item.getKey().getNombreProducto());
            }
            venta.agregarDetalle(item.getKey(), item.getValue());
        }
        // Strategy: la fachada elige la política de descuento; la venta la aplica.
        venta.setEstrategiaDescuento(SelectorEstrategiaDescuento.elegir(cliente, carrito));
        venta.registrarVenta();
        Bitacora.registrar("Ventas", String.format("Venta #%d CONFIRMADA por %s para %s. Descuento: %s ($%,.0f). Total $%,.0f",
                venta.getIdVenta(), vendedor.getNombreCompleto(), cliente.getNombreCompleto(),
                venta.getEstrategiaDescuento().getNombre(), venta.getDescuento(), venta.getTotalVenta()));
        return venta;
    }

    @Override
    public Ventas cotizarVenta(Cliente cliente, Map<Producto, Integer> carrito) {
        // Venta temporal (id 0): no se asocia a ningún vendedor ni se guarda en el repositorio.
        Ventas cotizacion = new Ventas(0, cliente);
        for (Map.Entry<Producto, Integer> item : carrito.entrySet()) {
            cotizacion.agregarDetalle(item.getKey(), item.getValue());
        }
        cotizacion.setEstrategiaDescuento(SelectorEstrategiaDescuento.elegir(cliente, carrito));
        return cotizacion;
    }

    @Override
    public void cancelarVenta(int idVenta) {
        Ventas v = buscarVenta(idVenta);
        if (repo.getEntregaDe(v) != null) {
            throw new IllegalStateException("La venta #" + idVenta + " ya tiene una entrega programada; no se puede anular.");
        }
        v.cancelarVenta();
        Bitacora.registrar("Ventas", "Venta #" + idVenta + " ANULADA.");
    }

    @Override
    public List<Ventas> listarVentas() {
        List<Ventas> todas = new ArrayList<>();
        for (Vendedor v : repo.getVendedores()) {
            todas.addAll(v.getVentas());
        }
        todas.sort((a, b) -> Integer.compare(a.getIdVenta(), b.getIdVenta()));
        return todas;
    }

    @Override
    public List<Ventas> obtenerVentasPendientesDeEntrega() {
        List<Ventas> pendientes = new ArrayList<>();
        for (Ventas v : listarVentas()) {
            if (v.getEstadoVenta() == EstadoVenta.CONFIRMADA && repo.getEntregaDe(v) == null) {
                pendientes.add(v);
            }
        }
        return pendientes;
    }

    @Override
    public Ventas buscarVenta(int idVenta) {
        for (Ventas v : listarVentas()) {
            if (v.getIdVenta() == idVenta) return v;
        }
        throw new IllegalArgumentException("No existe la venta #" + idVenta);
    }
}
