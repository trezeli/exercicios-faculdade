package dominio;

import java.util.Comparator;

public class ComparatorItemCardapioPorCategoriaCrescente implements Comparator<ItemCardapio> {
    @Override
    public int compare(ItemCardapio o1, ItemCardapio o2) {
        return o1.getCategoria().compareToIgnoreCase(o2.getCategoria());
    }
}
