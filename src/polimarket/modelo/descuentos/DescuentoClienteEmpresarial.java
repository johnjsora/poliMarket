package polimarket.modelo.descuentos;

import polimarket.modelo.Ventas;

/**
 * Strategy - Estrategia concreta: clientes empresariales (documento NIT)
 * reciben un porcentaje fijo de descuento sobre el subtotal.
 */
public class DescuentoClienteEmpresarial implements EstrategiaDescuento {

    public static final float PORCENTAJE = 0.05f;

    @Override
    public float calcularDescuento(Ventas venta) {
        return venta.getSubtotal() * PORCENTAJE;
    }

    @Override
    public String getNombre() {
        return "Cliente empresarial (5%)";
    }
}
