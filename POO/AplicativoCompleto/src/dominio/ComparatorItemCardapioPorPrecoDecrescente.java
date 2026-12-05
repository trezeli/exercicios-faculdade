package dominio;

import java.util.Comparator;

public class ComparatorItemCardapioPorPrecoDecrescente implements Comparator<ItemCardapio> {
    @Override
    public int compare(ItemCardapio o1, ItemCardapio o2) {
        return Double.compare(o2.getPreco(), o1.getPreco());
    }
}
