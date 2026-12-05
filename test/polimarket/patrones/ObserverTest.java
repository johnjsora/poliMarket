package polimarket.patrones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import polimarket.eventos.ObservadorStock;
import polimarket.modelo.Bodega;
import polimarket.modelo.Producto;

/** Observer: la bodega notifica a sus observadores cuando un producto cae bajo el mínimo. */
class ObserverTest {

    /** Observador de prueba que solo recuerda los avisos recibidos. */
    static class ObservadorEspia implements ObservadorStock {
        final List<Producto> avisos = new ArrayList<>();
        @Override public void stockBajoMinimo(Producto p) { avisos.add(p); }
    }

    private final Bodega bodega = new Bodega(99, "Bodega de prueba", "N/A", 100);
    private final Producto cafe = new Producto(902, "T-002", "Café prueba", "", 1000f, 5, 8);

    @Test
    void notificaCuandoElStockQuedaBajoElMinimo() {
        ObservadorEspia espia = new ObservadorEspia();
        bodega.agregarObservador(espia);
        bodega.registrarSalidaStock(cafe, 4);          // 8 -> 4, mínimo 5
        assertEquals(List.of(cafe), espia.avisos);
    }

    @Test
    void noNotificaSiElStockSigueSobreElMinimo() {
        ObservadorEspia espia = new ObservadorEspia();
        bodega.agregarObservador(espia);
        bodega.registrarSalidaStock(cafe, 2);          // 8 -> 6
        assertTrue(espia.avisos.isEmpty());
    }

    @Test
    void notificaATodosLosSuscritosYRespetaLaBaja() {
        ObservadorEspia uno = new ObservadorEspia();
        ObservadorEspia dos = new ObservadorEspia();
        bodega.agregarObservador(uno);
        bodega.agregarObservador(dos);
        bodega.eliminarObservador(dos);
        bodega.registrarSalidaStock(cafe, 6);
        assertEquals(1, uno.avisos.size());
        assertTrue(dos.avisos.isEmpty());
    }
}
