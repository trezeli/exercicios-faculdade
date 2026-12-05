package controle;

import dao.ItemCardapioFileDao;
import dominio.ItemCardapio;
import java.io.IOException;
import java.util.Vector;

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

    // passa os dados digitados (texto) para o item, validando antes
    private void atualizarItem(ItemCardapio item, Vector linha) {
        int codigo;
        double preco;

        try {
            codigo = Integer.parseInt(linha.get(0).toString().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("O código precisa ser um número inteiro.");
        }
        try {
            preco = Double.parseDouble(linha.get(3).toString().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("O preço precisa ser um número (ex.: 12,50).");
        }
        String nome = linha.get(1).toString().trim();
        String categoria = linha.get(2).toString().trim();

        if (codigo <= 0)
            throw new IllegalArgumentException("O código precisa ser maior que zero.");
        if (nome.equals(""))
            throw new IllegalArgumentException("O nome não pode ficar vazio.");
        if (categoria.equals(""))
            throw new IllegalArgumentException("A categoria não pode ficar vazia.");
        if (preco < 0)
            throw new IllegalArgumentException("O preço não pode ser negativo.");
        if (existeCodigo(codigo, item))
            throw new IllegalArgumentException("Já existe um item com o código " + codigo + ".");

        item.setCodigo(codigo);
        item.setNome(nome);
        item.setCategoria(categoria);
        item.setPreco(preco);
    }

    // procura outro item com o mesmo codigo (o proprio item e ignorado)
    private boolean existeCodigo(int codigo, ItemCardapio ignorar) {
        for (int i = 0; i < itens.size(); i++) {
            ItemCardapio outro = itens.get(i);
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
        linha.addElement("R$ " + String.format("%.2f", item.getPreco()));
        return linha;
    }

    public void inserirNovoItem(Vector linha) throws IOException, ClassNotFoundException {
        if (this.itens == null) {
            this.itens = itemDao.obterItens();
        }
        ItemCardapio item = new ItemCardapio();
        this.atualizarItem(item, linha);
        this.itens.add(item);
        itemDao.salvarItens(this.itens);
    }

    // numeroLinha e o numero mostrado na tela (comeca em 1)
    public void setMarcador(int numeroLinha) {
        if (this.itens == null || numeroLinha < 1 || numeroLinha > this.itens.size()) {
            throw new IllegalArgumentException("Linha inválida.");
        }
        this.marcador = numeroLinha - 1;
    }

    public void alterarItem(Vector linha) throws IOException, ClassNotFoundException {
        ItemCardapio item = itens.get(marcador);
        this.atualizarItem(item, linha);
        itemDao.salvarItens(this.itens);
    }

    public void excluirItem() throws IOException, ClassNotFoundException {
        itens.remove(marcador);
        itemDao.salvarItens(this.itens);
    }

    private Vector<ItemCardapio> obterItens(String coluna, boolean crescente) throws IOException, ClassNotFoundException {
        String nomeColunaBanco = this.obterNomeColunaBanco(coluna);
        itens = itemDao.obterItens(nomeColunaBanco, crescente);
        return itens;
    }

    public Vector obterLinhasItens(String coluna, boolean crescente) throws IOException, ClassNotFoundException {
        Vector<ItemCardapio> lista = obterItens(coluna, crescente);
        Vector linhas = new Vector();

        for (int i = 0; i < lista.size(); i++) {
            ItemCardapio item = lista.get(i);
            linhas.addElement(this.criarLinhaItem(item));
        }
        return linhas;
    }
}
