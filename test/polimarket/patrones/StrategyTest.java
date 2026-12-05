package polimarket.patrones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.util.Map;

import org.junit.jupiter.api.Test;

import polimarket.modelo.Cliente;
import polimarket.modelo.Producto;
import polimarket.modelo.Ventas;
import polimarket.modelo.descuentos.DescuentoClienteEmpresarial;
import polimarket.modelo.descuentos.DescuentoPorVolumen;
import polimarket.modelo.descuentos.SelectorEstrategiaDescuento;
import polimarket.modelo.descuentos.SinDescuento;

/** Strategy: la venta delega el descuento en una estrategia intercambiable. */
class StrategyTest {

    private final Producto arroz = new Producto(901, "T-001", "Arroz prueba", "", 1000f, 5, 100);
    private final Cliente persona = new Cliente(901, "CC", "1", "Ana", "Prueba", "", "", "Calle 1");
    private final Cliente empresa = new Cliente(902, "NIT", "900-1", "Tienda", "Prueba SAS", "", "", "Calle 2");

    private Ventas ventaDe(Cliente c, int unidades) {
        Ventas v = new Ventas(0, c);
        v.agregarDetalle(arroz, unidades);
        return v;
    }

    @Test
    void sinDescuentoMantieneElCalculoDeU2() {
        Ventas v = ventaDe(persona, 10);               // subtotal 10.000
        v.setEstrategiaDescuento(new SinDescuento());
        assertEquals(0f, v.getDescuento(), 0.01f);
        assertEquals(11900f, v.getTotalVenta(), 0.01f); // 10.000 + 19 % IVA
    }

    @Test
    void clienteEmpresarialRecibeCincoPorCiento() {
        Ventas v = ventaDe(empresa, 10);
        v.setEstrategiaDescuento(new DescuentoClienteEmpresarial());
        assertEquals(500f, v.getDescuento(), 0.01f);
        assertEquals(9500f * 1.19f, v.getTotalVenta(), 0.01f);
    }

    @Test
    void volumenSoloAplicaDesdeElUmbral() {
        Ventas pocas = ventaDe(persona, DescuentoPorVolumen.UNIDADES_MINIMAS - 1);
        pocas.setEstrategiaDescuento(new DescuentoPorVolumen());
        assertEquals(0f, pocas.getDescuento(), 0.01f);

        Ventas muchas = ventaDe(persona, DescuentoPorVolumen.UNIDADES_MINIMAS);
        muchas.setEstrategiaDescuento(new DescuentoPorVolumen());
        assertEquals(muchas.getSubtotal() * 0.03f, muchas.getDescuento(), 0.01f);
    }

    @Test
    void elSelectorEligeLaEstrategiaSegunClienteYCarrito() {
        assertInstanceOf(DescuentoClienteEmpresarial.class, SelectorEstrategiaDescuento.elegir(empresa, Map.of(arroz, 1)));
        assertInstanceOf(DescuentoPorVolumen.class, SelectorEstrategiaDescuento.elegir(persona, Map.of(arroz, 25)));
        assertInstanceOf(SinDescuento.class, SelectorEstrategiaDescuento.elegir(persona, Map.of(arroz, 2)));
    }
}
