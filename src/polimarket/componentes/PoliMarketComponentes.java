package polimarket.componentes;

import polimarket.integracion.AdaptadorSistemaEDI;
import polimarket.integracion.externo.SistemaPedidosEDI;

/**
 * Ensambla los componentes respetando las interfaces requeridas del diagrama de componentes.
 * Los clientes solo reciben interfaces; ambos comparten estas mismas instancias.
 *
 * PATRÓN SINGLETON (GoF, creacional) - formalizado en U4.
 *   Constructor privado + única instancia estática + método de acceso global instancia().
 *   Garantiza que el cliente de escritorio y el cliente web operen sobre los MISMOS componentes
 *   (si cada cliente creara los suyos, una venta registrada en escritorio no aparecería en la web).
 *   La instancia se crea al cargar la clase (inicialización temprana), que en Java es segura
 *   entre hilos sin sincronización adicional: el servidor web atiende peticiones concurrentes.
 *
 * U4 - Cambios de ensamblaje respecto a U2:
 *   - Proxy:    ventas() entrega VentasProxy, que protege a VentasFacade con IRecursosHumanos.
 *   - Observer: ReabastecimientoAutomatico se suscribe a la Bodega.
 *   - Adapter:  el proveedor 3 (Bebidas Andinas SAS) se conecta a su sistema EDI con un adaptador.
 */
public final class PoliMarketComponentes {

    private static final PoliMarketComponentes INSTANCIA = new PoliMarketComponentes();

    /** Id del proveedor que trabaja con sistema EDI propio (datos de ejemplo). */
    static final int PROVEEDOR_CON_EDI = 3;
    static final String NIT_PROVEEDOR_CON_EDI = "900765432-3";

    private final IRecursosHumanos recursosHumanos;
    private final IProveedores proveedores;
    private final IBodega bodega;
    private final IVentas ventas;
    private final IEntregas entregas;

    private PoliMarketComponentes() {
        recursosHumanos = new RecursosHumanosFacade();

        ProveedoresComponent proveedoresComponent = new ProveedoresComponent();
        proveedoresComponent.registrarPasarela(PROVEEDOR_CON_EDI,
                new AdaptadorSistemaEDI(new SistemaPedidosEDI(NIT_PROVEEDOR_CON_EDI)));
        proveedores = proveedoresComponent;

        bodega = new BodegaComponent(proveedores);
        bodega.getBodega().agregarObservador(new ReabastecimientoAutomatico(bodega));

        ventas = new VentasProxy(new VentasFacade(bodega), recursosHumanos);
        entregas = new EntregasComponent(ventas, bodega);
    }

    public static PoliMarketComponentes instancia() { return INSTANCIA; }

    public IRecursosHumanos recursosHumanos() { return recursosHumanos; }
    public IVentas ventas() { return ventas; }
    public IBodega bodega() { return bodega; }
    public IProveedores proveedores() { return proveedores; }
    public IEntregas entregas() { return entregas; }
}
