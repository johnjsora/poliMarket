package polimarket.integracion.externo;

import java.util.HashMap;
import java.util.Map;

/**
 * Sistema EXTERNO (simulado) de pedidos de un proveedor, basado en mensajes EDI.
 * PATRÓN ADAPTER - rol: Adaptado (Adaptee).
 *
 * PoliMarket no puede modificar esta clase: pertenece al proveedor. Su API es incompatible
 * con IPasarelaProveedor: recibe el NIT del comprador y líneas de texto "SKU|CANTIDAD|PRECIO",
 * y devuelve un número de acuse que luego se consulta por separado.
 */
public class SistemaPedidosEDI {

    private final String nitProveedor;
    private final Map<Integer, String> acuses = new HashMap<>();
    private int consecutivo = 5000;

    public SistemaPedidosEDI(String nitProveedor) {
        this.nitProveedor = nitProveedor;
    }

    /** Recibe el pedido en formato EDI y devuelve el número de acuse de recibo. */
    public int transmitirPedido(String nitComprador, String[] lineasEdi) {
        if (lineasEdi == null || lineasEdi.length == 0) {
            return -1; // código de error del sistema externo
        }
        int acuse = ++consecutivo;
        acuses.put(acuse, "ACK " + nitProveedor + "/" + acuse + " comprador " + nitComprador
                + " (" + lineasEdi.length + " línea(s) EDI aceptadas)");
        return acuse;
    }

    /** Consulta el texto del acuse; null si no existe. */
    public String consultarAcuse(int numeroAcuse) {
        return acuses.get(numeroAcuse);
    }
}
