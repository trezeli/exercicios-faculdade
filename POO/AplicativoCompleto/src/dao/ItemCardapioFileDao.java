package dao;

import dominio.ComparatorItemCardapioPorCategoriaCrescente;
import dominio.ComparatorItemCardapioPorCategoriaDecrescente;
import dominio.ComparatorItemCardapioPorCodigoCrescente;
import dominio.ComparatorItemCardapioPorCodigoDecrescente;
import dominio.ComparatorItemCardapioPorNomeCrescente;
import dominio.ComparatorItemCardapioPorNomeDecrescente;
import dominio.ComparatorItemCardapioPorPrecoCrescente;
import dominio.ComparatorItemCardapioPorPrecoDecrescente;
import dominio.ItemCardapio;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Collections;
import java.util.Vector;

public class ItemCardapioFileDao {

    // se o arquivo ainda nao existe, cria um vazio
    private File obterArquivo() throws IOException {
        File arquivo = new File(ItemCardapioFileInformation.getCaminhoArquivo() + ItemCardapioFileInformation.getNomeArquivo());
        if (!arquivo.exists()) {
            arquivo.createNewFile();
        }
        return arquivo;
    }

    public void salvarItens(Vector<ItemCardapio> itens) throws IOException {
        FileOutputStream arquivo = new FileOutputStream(obterArquivo());
        ObjectOutputStream objGravar = new ObjectOutputStream(arquivo);

        objGravar.writeObject(itens);
        objGravar.flush();
        objGravar.close();
        arquivo.close();
    }

    private boolean estaArquivoVazio() throws IOException {
        return obterArquivo().length() == 0;
    }

    public Vector<ItemCardapio> obterItens() throws IOException, ClassNotFoundException {
        if (estaArquivoVazio()) {
            return new Vector<ItemCardapio>();
        } else {
            FileInputStream arquivoLeitura = new FileInputStream(obterArquivo());
            ObjectInputStream objLeitura = new ObjectInputStream(arquivoLeitura);
            Vector<ItemCardapio> vetor = (Vector<ItemCardapio>) objLeitura.readObject();
            objLeitura.close();
            arquivoLeitura.close();
            return vetor;
        }
    }

    public Vector<ItemCardapio> obterItens(String coluna, boolean crescente) throws IOException, ClassNotFoundException {
        Vector<ItemCardapio> itens = this.obterItens();
        if (coluna.equals("codigo")) {
            if (crescente) Collections.sort(itens, new ComparatorItemCardapioPorCodigoCrescente());
            else Collections.sort(itens, new ComparatorItemCardapioPorCodigoDecrescente());
        } else if (coluna.equals("nome")) {
            if (crescente) Collections.sort(itens, new ComparatorItemCardapioPorNomeCrescente());
            else Collections.sort(itens, new ComparatorItemCardapioPorNomeDecrescente());
        } else if (coluna.equals("categoria")) {
            if (crescente) Collections.sort(itens, new ComparatorItemCardapioPorCategoriaCrescente());
            else Collections.sort(itens, new ComparatorItemCardapioPorCategoriaDecrescente());
        } else if (coluna.equals("preco")) {
            if (crescente) Collections.sort(itens, new ComparatorItemCardapioPorPrecoCrescente());
            else Collections.sort(itens, new ComparatorItemCardapioPorPrecoDecrescente());
        }
        return itens;
    }
}
