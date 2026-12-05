package dominio;

import java.util.Comparator;

public class ComparatorItemCardapioPorPrecoCrescente implements Comparator<ItemCardapio> {
    public int compare(ItemCardapio o1, ItemCardapio o2) {
        return Double.compare(o1.getPreco(), o2.getPreco());
    }
}
