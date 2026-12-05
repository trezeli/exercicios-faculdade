package domain;

import java.util.Comparator;

/**
 * Ordena itens do cardapio por Codigo (Decrescente).
 */
public class ComparatorItemCardapioPorCodigoDecrescente implements Comparator<ItemCardapio> {

    @Override
    public int compare(ItemCardapio o1, ItemCardapio o2) {
        return Integer.compare(o2.getCodigo(), o1.getCodigo());
    }
}
