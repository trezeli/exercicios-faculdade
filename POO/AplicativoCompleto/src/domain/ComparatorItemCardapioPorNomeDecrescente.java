package domain;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

/**
 * Ordena itens do cardapio por Nome (Decrescente).
 * Usa Collator para ordenar corretamente palavras com acento (ex.: "Agua").
 */
public class ComparatorItemCardapioPorNomeDecrescente implements Comparator<ItemCardapio> {

    private final Collator collator = Collator.getInstance(Locale.forLanguageTag("pt-BR"));

    @Override
    public int compare(ItemCardapio o1, ItemCardapio o2) {
        return collator.compare(o2.getNome(), o1.getNome());
    }
}
