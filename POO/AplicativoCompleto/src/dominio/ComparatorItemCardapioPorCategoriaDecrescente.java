package dominio;

import java.util.Comparator;

public class ComparatorItemCardapioPorCategoriaDecrescente implements Comparator<ItemCardapio> {
    @Override
    public int compare(ItemCardapio o1, ItemCardapio o2) {
        return (-1) * o1.getCategoria().compareToIgnoreCase(o2.getCategoria());
    }
}
