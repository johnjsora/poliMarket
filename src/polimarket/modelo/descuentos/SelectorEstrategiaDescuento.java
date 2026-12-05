package polimarket.modelo.descuentos;

import java.util.Map;

import polimarket.modelo.Cliente;
import polimarket.modelo.Producto;

/**
 * Decide qué estrategia de descuento aplica a una venta según el cliente y el carrito.
 * Centraliza la regla de negocio de selección para que ni la venta ni los clientes
 * (escritorio / web) la repitan.
 */
public final class SelectorEstrategiaDescuento {

    private SelectorEstrategiaDescuento() { }

    public static EstrategiaDescuento elegir(Cliente cliente, Map<Producto, Integer> carrito) {
        if (cliente != null && "NIT".equalsIgnoreCase(cliente.getTipoDocumento())) {
            return new DescuentoClienteEmpresarial();
        }
        int unidades = 0;
        for (int cantidad : carrito.values()) unidades += cantidad;
        if (unidades >= DescuentoPorVolumen.UNIDADES_MINIMAS) {
            return new DescuentoPorVolumen();
        }
        return new SinDescuento();
    }
}
