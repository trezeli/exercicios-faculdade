package control;

import dao.ItemCardapioFileDao;
import domain.ItemCardapio;
import java.io.IOException;
import java.util.Locale;
import java.util.Vector;

/**
 * Direciona os comandos da interface (windows) para o DAO e devolve os
 * resultados para a interface. Tambem converte e valida os dados digitados.
 */
public class ControladoraItensCardapio {

    private Vector<ItemCardapio> itens;
    private int marcador;
    private ItemCardapioFileDao itemDao;

    public ControladoraItensCardapio() {
        this.itemDao = new ItemCardapioFileDao();
    }

    private String obterNomeColunaBanco(String coluna) {
        if (coluna.equals("Código"))
            return "codigo";
        if (coluna.equals("Nome"))
            return "nome";
        if (coluna.equals("Categoria"))
            return "categoria";
        if (coluna.equals("Preço"))
            return "preco";
        return "codigo";
    }

    /** Converte os textos digitados em dados do item, validando cada um. */
    private void atualizarItem(ItemCardapio item, Vector linha) {
        int codigo;
        double preco;
        try {
            codigo = Integer.parseInt(linha.get(0).toString().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("O código deve ser um número inteiro.");
        }
        String nome = linha.get(1).toString().trim();
        String categoria = linha.get(2).toString().trim();
        try {
            preco = Double.parseDouble(linha.get(3).toString().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("O preço deve ser um número (ex.: 12,50).");
        }
        if (codigo <= 0)
            throw new IllegalArgumentException("O código deve ser maior que zero.");
        if (nome.isEmpty())
            throw new IllegalArgumentException("O nome não pode ser vazio.");
        if (categoria.isEmpty())
            throw new IllegalArgumentException("A categoria não pode ser vazia.");
        if (preco < 0)
            throw new IllegalArgumentException("O preço não pode ser negativo.");
        if (existeCodigo(codigo, item))
            throw new IllegalArgumentException("Já existe um item com o código " + codigo + ".");

        item.setCodigo(codigo);
        item.setNome(nome);
        item.setCategoria(categoria);
        item.setPreco(preco);
    }

    /** Verifica se outro item (diferente de 'ignorar') ja usa o codigo. */
    private boolean existeCodigo(int codigo, ItemCardapio ignorar) {
        for (ItemCardapio outro : itens) {
            if (outro != ignorar && outro.getCodigo() == codigo)
                return true;
        }
        return false;
    }

    private Vector criarLinhaItem(ItemCardapio item) {
        Vector linha = new Vector();
        linha.addElement(String.valueOf(item.getCodigo()));
        linha.addElement(item.getNome());
        linha.addElement(item.getCategoria());
        linha.addElement(String.format(Locale.forLanguageTag("pt-BR"), "R$ %.2f", item.getPreco()));
        return linha;
    }

    // ---------- Create ----------
    public void inserirNovoItem(Vector linha) throws IOException, ClassNotFoundException {
        if (this.itens == null) {
            this.itens = itemDao.obterItens();
        }
        ItemCardapio item = new ItemCardapio();
        this.atualizarItem(item, linha);
        this.itens.add(item);
        itemDao.salvarItens(this.itens);
    }

    /** Define a linha (numero mostrado na tela, a partir de 1) a alterar/excluir. */
    public void setMarcador(int numeroLinha) {
        if (this.itens == null || numeroLinha < 1 || numeroLinha > this.itens.size()) {
            throw new IllegalArgumentException("Linha inválida.");
        }
        this.marcador = numeroLinha - 1;
    }

    // ---------- Update ----------
    public void alterarItem(Vector linha) throws IOException, ClassNotFoundException {
        ItemCardapio item = itens.get(marcador);
        this.atualizarItem(item, linha);
        itemDao.salvarItens(this.itens);
    }

    // ---------- Delete ----------
    public void excluirItem() throws IOException, ClassNotFoundException {
        itens.remove(marcador);
        itemDao.salvarItens(this.itens);
    }

    // ---------- Read ----------
    private Vector<ItemCardapio> obterItens(String coluna, boolean crescente) throws IOException, ClassNotFoundException {
        String nomeColunaBanco = this.obterNomeColunaBanco(coluna);
        itens = itemDao.obterItens(nomeColunaBanco, crescente);
        return itens;
    }

    public Vector obterLinhasItens(String coluna, boolean crescente) throws IOException, ClassNotFoundException {
        Vector<ItemCardapio> lista = obterItens(coluna, crescente);
        Vector linhas = new Vector();
        for (int i = 0; i < lista.size(); i++) {
            linhas.addElement(this.criarLinhaItem(lista.get(i)));
        }
        return linhas;
    }
}
