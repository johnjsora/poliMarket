package polimarket.modelo.descuentos;

import polimarket.modelo.Ventas;

/**
 * Strategy - Estrategia concreta: compras de muchas unidades reciben descuento
 * por volumen a partir de un umbral de unidades.
 */
public class DescuentoPorVolumen implements EstrategiaDescuento {

    public static final int UNIDADES_MINIMAS = 20;
    public static final float PORCENTAJE = 0.03f;

    @Override
    public float calcularDescuento(Ventas venta) {
        return venta.getCantidadTotalItems() >= UNIDADES_MINIMAS ? venta.getSubtotal() * PORCENTAJE : 0f;
    }

    @Override
    public String getNombre() {
        return "Volumen: " + UNIDADES_MINIMAS + "+ unidades (3%)";
    }
}
