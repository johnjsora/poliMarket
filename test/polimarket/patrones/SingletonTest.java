package polimarket.patrones;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import org.junit.jupiter.api.Test;

import polimarket.componentes.PoliMarketComponentes;
import polimarket.datos.RepositorioPoliMarket;

/** Singleton: una única instancia accesible globalmente y sin constructor público. */
class SingletonTest {

    @Test
    void repositorioDevuelveSiempreLaMismaInstancia() {
        assertSame(RepositorioPoliMarket.instancia(), RepositorioPoliMarket.instancia());
    }

    @Test
    void componentesDevuelveSiempreLaMismaInstancia() {
        assertSame(PoliMarketComponentes.instancia(), PoliMarketComponentes.instancia());
    }

    @Test
    void losConstructoresSonPrivados() {
        for (Class<?> c : new Class<?>[]{RepositorioPoliMarket.class, PoliMarketComponentes.class}) {
            for (Constructor<?> k : c.getDeclaredConstructors()) {
                assertTrue(Modifier.isPrivate(k.getModifiers()), c.getSimpleName() + " expone un constructor");
            }
        }
    }

    @Test
    void ambosClientesCompartenLosMismosComponentes() {
        // El escritorio y la web piden los componentes por separado: deben ser los mismos objetos.
        assertSame(PoliMarketComponentes.instancia().ventas(), PoliMarketComponentes.instancia().ventas());
        assertSame(PoliMarketComponentes.instancia().bodega().getBodega(), RepositorioPoliMarket.instancia().getBodega());
    }
}
