package dominio;

import java.util.Comparator;

public class ComparatorItemCardapioPorNomeCrescente implements Comparator<ItemCardapio> {
    @Override
    public int compare(ItemCardapio o1, ItemCardapio o2) {
        return o1.getNome().compareToIgnoreCase(o2.getNome());
    }
}
