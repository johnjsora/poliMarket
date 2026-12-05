package polimarket.componentes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import polimarket.datos.Bitacora;
import polimarket.datos.RepositorioPoliMarket;
import polimarket.integracion.IPasarelaProveedor;
import polimarket.integracion.PasarelaProveedorInterna;
import polimarket.modelo.DetalleOrdenCompra;
import polimarket.modelo.EstadoOrden;
import polimarket.modelo.OrdenCompra;
import polimarket.modelo.Producto;
import polimarket.modelo.Proveedor;

/**
 * Componente de negocio de Proveedores (provee IProveedores).
 * Registra qué empresa surte cada producto y despacha las órdenes de compra.
 *
 * PATRÓN ADAPTER (U4) - rol: Cliente del adaptador.
 *   Para confirmar el despacho usa siempre IPasarelaProveedor. Si el proveedor tiene un sistema
 *   propio con otra API, se registra su adaptador (p. ej. AdaptadorSistemaEDI); si no, se usa
 *   la pasarela interna. Agregar un proveedor con otro sistema no cambia esta clase.
 */
public class ProveedoresComponent implements IProveedores {

    private final RepositorioPoliMarket repo = RepositorioPoliMarket.instancia();
    private final IPasarelaProveedor pasarelaInterna = new PasarelaProveedorInterna();
    /** Pasarela (adaptador) por idProveedor. */
    private final Map<Integer, IPasarelaProveedor> pasarelas = new HashMap<>();

    /** Conecta el sistema externo de un proveedor a través de su adaptador. */
    public void registrarPasarela(int idProveedor, IPasarelaProveedor pasarela) {
        pasarelas.put(idProveedor, pasarela);
    }

    private IPasarelaProveedor pasarelaDe(Proveedor pr) {
        return pasarelas.getOrDefault(pr.getIdProveedor(), pasarelaInterna);
    }

    @Override
    public List<Proveedor> listarProveedores() {
        return repo.getProveedores();
    }

    @Override
    public Proveedor obtenerProveedorDe(Producto p) {
        Proveedor pr = repo.getProveedorDe(p);
        if (pr == null) {
            throw new IllegalStateException("El producto " + p.getNombreProducto() + " no tiene proveedor asignado.");
        }
        return pr;
    }

    @Override
    public OrdenCompra despacharOrden(int idOrden) {
        OrdenCompra orden = buscarOrden(idOrden);
        if (orden.getEstadoOrden() != EstadoOrden.EMITIDA) {
            throw new IllegalStateException("Solo se despacha una orden EMITIDA (" + orden.getNumeroOrden()
                    + " está " + orden.getEstadoOrden() + ").");
        }
        Proveedor pr = orden.getProveedor();
        for (DetalleOrdenCompra d : orden.getDetalles()) {
            pr.suministrarProductos(d.getProducto(), d.getCantidadSolicitada());
        }
        // Adapter: el componente no sabe si detrás hay un sistema EDI, una API REST o nada.
        String comprobante = pasarelaDe(pr).confirmarDespacho(orden);
        orden.setEstadoOrden(EstadoOrden.EN_TRANSITO);
        Bitacora.registrar("Proveedores", pr.getNombreEmpresa() + " despachó la orden " + orden.getNumeroOrden()
                + ". " + comprobante);
        return orden;
    }

    @Override
    public List<String> consultarHistorialCompras(Proveedor pr) {
        return pr.getHistorialSuministros();
    }

    private OrdenCompra buscarOrden(int idOrden) {
        for (OrdenCompra o : repo.getOrdenesCompra()) {
            if (o.getIdOrden() == idOrden) return o;
        }
        throw new IllegalArgumentException("No existe la orden de compra " + idOrden);
    }
}
