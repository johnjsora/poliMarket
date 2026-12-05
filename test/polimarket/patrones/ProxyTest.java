package polimarket.patrones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import polimarket.componentes.IRecursosHumanos;
import polimarket.componentes.IVentas;
import polimarket.componentes.VentasProxy;
import polimarket.modelo.Cliente;
import polimarket.modelo.Producto;
import polimarket.modelo.Vendedor;
import polimarket.modelo.Ventas;

/** Proxy: solo los vendedores autorizados por RH llegan al componente real de Ventas. */
class ProxyTest {

    /** RH de prueba: autoriza únicamente al vendedor indicado. */
    static class RecursosHumanosFalso implements IRecursosHumanos {
        private final int autorizado;
        RecursosHumanosFalso(int autorizado) { this.autorizado = autorizado; }
        @Override public boolean validarAutorizacionVigente(int id) { return id == autorizado; }
        @Override public List<Vendedor> listarVendedores() { return List.of(); }
        @Override public Vendedor buscarVendedor(int id) { return null; }
        @Override public Vendedor buscarVendedorDeVenta(Ventas v) { return null; }
        @Override public boolean autorizarVendedor(int id) { return false; }
        @Override public boolean revocarAutorizacion(int id) { return false; }
        @Override public String consultarEstadoPersonal(int id) { return ""; }
    }

    /** Sujeto real de prueba: registra qué operaciones le llegaron. */
    static class VentasEspia implements IVentas {
        final List<String> llamadas = new ArrayList<>();
        @Override public List<Cliente> listarClientes() { llamadas.add("listarClientes"); return List.of(); }
        @Override public List<Producto> listarProductosDisponibles(Vendedor v) { llamadas.add("listarProductos"); return List.of(); }
        @Override public int consultarDisponibilidad(Producto p) { return 0; }
        @Override public Ventas registrarVenta(Vendedor v, Cliente c, Map<Producto, Integer> carrito) { llamadas.add("registrarVenta"); return null; }
        @Override public Ventas cotizarVenta(Cliente c, Map<Producto, Integer> carrito) { return null; }
        @Override public void cancelarVenta(int id) { }
        @Override public List<Ventas> listarVentas() { return List.of(); }
        @Override public List<Ventas> obtenerVentasPendientesDeEntrega() { return List.of(); }
        @Override public Ventas buscarVenta(int id) { return null; }
    }

    private final Vendedor autorizado = new Vendedor(1, "Ana", "Autorizada", "", "", new java.util.Date());
    private final Vendedor sinPermiso = new Vendedor(2, "Luis", "SinPermiso", "", "", new java.util.Date());

    @Test
    void elVendedorAutorizadoLlegaAlComponenteReal() {
        VentasEspia real = new VentasEspia();
        IVentas proxy = new VentasProxy(real, new RecursosHumanosFalso(1));
        proxy.listarProductosDisponibles(autorizado);
        proxy.registrarVenta(autorizado, null, Map.of());
        assertEquals(List.of("listarProductos", "registrarVenta"), real.llamadas);
    }

    @Test
    void elVendedorNoAutorizadoEsBloqueadoAntesDeLlegarAVentas() {
        VentasEspia real = new VentasEspia();
        IVentas proxy = new VentasProxy(real, new RecursosHumanosFalso(1));
        assertThrows(IllegalStateException.class, () -> proxy.registrarVenta(sinPermiso, null, Map.of()));
        assertThrows(IllegalStateException.class, () -> proxy.listarProductosDisponibles(sinPermiso));
        assertEquals(List.of(), real.llamadas);
    }

    @Test
    void lasConsultasSinVendedorSeDeleganSinRestriccion() {
        VentasEspia real = new VentasEspia();
        new VentasProxy(real, new RecursosHumanosFalso(1)).listarClientes();
        assertEquals(List.of("listarClientes"), real.llamadas);
    }
}
