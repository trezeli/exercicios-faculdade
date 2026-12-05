package domain;

import java.util.Comparator;

/**
 * Ordena itens do cardapio por Preco (Decrescente).
 */
public class ComparatorItemCardapioPorPrecoDecrescente implements Comparator<ItemCardapio> {

    @Override
    public int compare(ItemCardapio o1, ItemCardapio o2) {
        return Double.compare(o2.getPreco(), o1.getPreco());
    }
}
