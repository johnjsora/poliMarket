package polimarket.componentes;

import java.util.List;

import polimarket.modelo.Bodega;
import polimarket.modelo.OrdenCompra;
import polimarket.modelo.Producto;

/** Interfaz provista por BodegaComponent. */
public interface IBodega {

    Bodega getBodega();

    List<Producto> listarInventario();

    Producto buscarProducto(int idProducto);

    int consultarStock(Producto p);

    List<Producto> listarProductosBajoMinimo();

    /** Emite una orden de compra al proveedor del producto. */
    OrdenCompra solicitarReabastecimiento(Producto p);

    List<OrdenCompra> listarOrdenesCompra();

    /** Recibe una orden EN_TRANSITO e ingresa las unidades a bodega. */
    OrdenCompra registrarRecepcion(int idOrden);

    OrdenCompra cancelarOrden(int idOrden);

    /** true si el producto ya tiene una orden de compra EMITIDA o EN_TRANSITO. */
    boolean tieneOrdenAbierta(Producto p);
}
