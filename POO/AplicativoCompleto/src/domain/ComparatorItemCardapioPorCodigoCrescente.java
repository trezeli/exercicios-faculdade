package domain;

import java.util.Comparator;

/**
 * Ordena itens do cardapio por Codigo (Crescente).
 */
public class ComparatorItemCardapioPorCodigoCrescente implements Comparator<ItemCardapio> {

    @Override
    public int compare(ItemCardapio o1, ItemCardapio o2) {
        return Integer.compare(o1.getCodigo(), o2.getCodigo());
    }
}
