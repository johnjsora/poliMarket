package polimarket.modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import polimarket.datos.RepositorioPoliMarket;
import polimarket.eventos.ObservadorStock;
import polimarket.eventos.SujetoStock;

/**
 * Bodega de PoliMarket.
 * Relaciones del diagrama de clases:
 *   Bodega "1" --> "0..*" Producto : almacena
 *   Bodega "1" --> "0..*" OrdenCompra : solicita
 *
 * PATRÓN OBSERVER (U4) - rol: Sujeto concreto.
 *   Al registrar una salida de stock, si el producto cruza su stock mínimo, la bodega
 *   notifica a los {@link ObservadorStock} suscritos. No sabe quiénes son ni qué harán.
 */
public class Bodega implements SujetoStock {

    /** Costo de compra estimado respecto al precio de venta. */
    public static final float FACTOR_COSTO_COMPRA = 0.6f;

    private int idBodega;
    private String nombreBodega;
    private String ubicacionFisica;
    private int capacidadMaxima;

    /** Asociación "almacena" (0..*). */
    private final List<Producto> productos = new ArrayList<>();
    /** Asociación "solicita" (0..*). */
    private final List<OrdenCompra> ordenesCompra = new ArrayList<>();
    /** Observer: observadores suscritos a los eventos de stock. */
    private final List<ObservadorStock> observadores = new CopyOnWriteArrayList<>();

    public Bodega(int idBodega, String nombreBodega, String ubicacionFisica, int capacidadMaxima) {
        this.idBodega = idBodega;
        this.nombreBodega = nombreBodega;
        this.ubicacionFisica = ubicacionFisica;
        this.capacidadMaxima = capacidadMaxima;
    }

    public int verificarStock(Producto p) {
        return p.getStockActual();
    }

    /**
     * Descarga unidades del stock. Si el producto queda bajo el mínimo, se notifica a los
     * observadores (Observer): esta es la única regla que la bodega conoce.
     */
    public void registrarSalidaStock(Producto p, int cantidad) {
        p.actualizarStock(-cantidad);
        if (p.requiereReabastecimiento()) {
            notificarStockBajoMinimo(p);
        }
    }

    @Override
    public void agregarObservador(ObservadorStock observador) {
        if (!observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    @Override
    public void eliminarObservador(ObservadorStock observador) {
        observadores.remove(observador);
    }

    /** Observer: recorre los observadores y les entrega el evento. */
    private void notificarStockBajoMinimo(Producto p) {
        for (ObservadorStock o : observadores) {
            o.stockBajoMinimo(p);
        }
    }

    public void registrarIngresoStock(Producto p, int cantidad) {
        p.actualizarStock(cantidad);
    }

    public List<Producto> listarProductosBajoMinimo() {
        List<Producto> bajos = new ArrayList<>();
        for (Producto p : productos) {
            if (p.requiereReabastecimiento()) bajos.add(p);
        }
        return bajos;
    }

    /**
     * Emite una orden de compra al proveedor por las unidades necesarias para dejar
     * el producto en el triple de su stock mínimo. El stock ingresa cuando la orden se recibe.
     */
    public OrdenCompra solicitarReabastecimiento(Proveedor pr, Producto p) {
        if (!pr.suministraProducto(p)) {
            throw new IllegalArgumentException(pr.getNombreEmpresa() + " no suministra " + p.getNombreProducto());
        }
        int cantidad = Math.max(p.getStockMinimo() * 3 - p.getStockActual(), p.getStockMinimo());
        OrdenCompra orden = new OrdenCompra(RepositorioPoliMarket.instancia().siguienteIdOrden(), pr);
        orden.agregarDetalle(p, cantidad, p.getPrecioUnitario() * FACTOR_COSTO_COMPRA);
        orden.generarOrden();
        ordenesCompra.add(orden);
        return orden;
    }

    public void agregarProducto(Producto p) {
        if (!productos.contains(p)) {
            productos.add(p);
        }
    }

    public List<Producto> getProductos() { return productos; }
    public List<OrdenCompra> getOrdenesCompra() { return ordenesCompra; }
    public int getIdBodega() { return idBodega; }
    public String getNombreBodega() { return nombreBodega; }
    public String getUbicacionFisica() { return ubicacionFisica; }
    public int getCapacidadMaxima() { return capacidadMaxima; }
}
