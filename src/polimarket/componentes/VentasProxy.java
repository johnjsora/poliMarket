package polimarket.componentes;

import java.util.List;
import java.util.Map;

import polimarket.datos.Bitacora;
import polimarket.modelo.Cliente;
import polimarket.modelo.Producto;
import polimarket.modelo.Vendedor;
import polimarket.modelo.Ventas;

/**
 * PATRÓN PROXY (GoF, estructural) - Proxy de protección.
 *
 * Problema: el enunciado exige que "los vendedores deben ser autorizados por recursos humanos
 * para que puedan interactuar con los demás sistemas". En U2 esa regla estaba mezclada dentro
 * de VentasFacade.registrarVenta(), y listarProductosDisponibles() no la validaba.
 *
 * Solución: VentasProxy implementa la misma interfaz IVentas que el sujeto real (VentasFacade)
 * y se interpone entre el cliente y la fachada. Antes de delegar una operación hecha por un
 * vendedor, consulta a Recursos Humanos (IRecursosHumanos). Si no está autorizado, la operación
 * no llega a Ventas y el intento queda en la bitácora.
 *
 * Roles GoF: Sujeto = IVentas · Sujeto real = VentasFacade · Proxy = VentasProxy.
 */
public class VentasProxy implements IVentas {

    private final IVentas ventasReal;
    private final IRecursosHumanos recursosHumanos;

    public VentasProxy(IVentas ventasReal, IRecursosHumanos recursosHumanos) {
        this.ventasReal = ventasReal;
        this.recursosHumanos = recursosHumanos;
    }

    /** Control de acceso: el vendedor debe tener autorización vigente otorgada por RH. */
    private void verificarAutorizacion(Vendedor vendedor, String operacion) {
        if (vendedor == null || !recursosHumanos.validarAutorizacionVigente(vendedor.getIdVendedor())) {
            String quien = vendedor == null ? "Vendedor desconocido" : vendedor.getNombreCompleto();
            Bitacora.registrar("VentasProxy", "ACCESO DENEGADO a " + operacion + ": " + quien
                    + " no tiene autorización vigente de Recursos Humanos.");
            throw new IllegalStateException("Recursos Humanos reporta que " + quien
                    + " no tiene autorización vigente"
                    + (vendedor == null ? "." : " (" + vendedor.getDescripcionAutorizacion() + ")."));
        }
    }

    // ---- Operaciones protegidas: las ejecuta un vendedor ----

    @Override
    public List<Producto> listarProductosDisponibles(Vendedor v) {
        verificarAutorizacion(v, "consultar productos");
        return ventasReal.listarProductosDisponibles(v);
    }

    @Override
    public Ventas registrarVenta(Vendedor vendedor, Cliente cliente, Map<Producto, Integer> carrito) {
        verificarAutorizacion(vendedor, "registrar venta");
        return ventasReal.registrarVenta(vendedor, cliente, carrito);
    }

    // ---- Operaciones de consulta: se delegan sin cambios ----

    @Override
    public List<Cliente> listarClientes() { return ventasReal.listarClientes(); }

    @Override
    public int consultarDisponibilidad(Producto p) { return ventasReal.consultarDisponibilidad(p); }

    @Override
    public Ventas cotizarVenta(Cliente cliente, Map<Producto, Integer> carrito) {
        return ventasReal.cotizarVenta(cliente, carrito);
    }

    @Override
    public void cancelarVenta(int idVenta) { ventasReal.cancelarVenta(idVenta); }

    @Override
    public List<Ventas> listarVentas() { return ventasReal.listarVentas(); }

    @Override
    public List<Ventas> obtenerVentasPendientesDeEntrega() { return ventasReal.obtenerVentasPendientesDeEntrega(); }

    @Override
    public Ventas buscarVenta(int idVenta) { return ventasReal.buscarVenta(idVenta); }
}
