package polimarket.modelo.descuentos;

import polimarket.modelo.Ventas;

/** Strategy - Estrategia concreta: venta al detal, sin descuento (comportamiento de U2). */
public class SinDescuento implements EstrategiaDescuento {

    @Override
    public float calcularDescuento(Ventas venta) {
        return 0f;
    }

    @Override
    public String getNombre() {
        return "Sin descuento";
    }
}
