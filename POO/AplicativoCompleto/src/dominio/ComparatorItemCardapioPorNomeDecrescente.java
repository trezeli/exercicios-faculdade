package dominio;

import java.util.Comparator;

public class ComparatorItemCardapioPorNomeDecrescente implements Comparator<ItemCardapio> {
    @Override
    public int compare(ItemCardapio o1, ItemCardapio o2) {
        return (-1) * o1.getNome().compareToIgnoreCase(o2.getNome());
    }
}
