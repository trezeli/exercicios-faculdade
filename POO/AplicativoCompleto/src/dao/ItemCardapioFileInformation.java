package dao;

/**
 * Armazena o nome e o caminho do arquivo de armazenamento de dados.
 */
public class ItemCardapioFileInformation {

    private static String nomeArquivo = "itemcardapio.txt";
    private static String caminhoArquivo = "";

    public static String getCaminhoArquivo() {
        return caminhoArquivo;
    }

    public static String getNomeArquivo() {
        return nomeArquivo;
    }
}
