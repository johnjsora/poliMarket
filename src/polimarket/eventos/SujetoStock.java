package polimarket.eventos;

/**
 * PATRÓN OBSERVER - rol: Sujeto (interfaz). Lo implementa la Bodega.
 * Permite suscribir y retirar observadores sin conocer su clase concreta.
 */
public interface SujetoStock {

    void agregarObservador(ObservadorStock observador);

    void eliminarObservador(ObservadorStock observador);
}
