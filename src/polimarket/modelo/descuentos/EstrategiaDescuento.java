package polimarket.modelo.descuentos;

import polimarket.modelo.Ventas;

/**
 * PATRÓN STRATEGY (GoF, comportamiento) - rol: Estrategia.
 *
 * Problema: en U2 el total de la venta se calculaba con una fórmula fija dentro de
 * Ventas.calcularTotales(). Cada política comercial nueva (cliente empresarial, compras
 * por volumen, temporadas) obligaba a editar la clase Ventas con más condicionales.
 *
 * Solución: cada política de descuento es una clase que implementa esta interfaz.
 * La venta (Contexto) recibe la estrategia y le delega el cálculo.
 */
public interface EstrategiaDescuento {

    /** Valor en pesos que se descuenta del subtotal de la venta (antes de IVA). */
    float calcularDescuento(Ventas venta);

    /** Nombre legible de la política, para mostrarlo en los clientes y en la bitácora. */
    String getNombre();
}
