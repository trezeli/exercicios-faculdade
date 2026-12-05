package windows;

import control.ControladoraItensCardapio;
import java.io.IOException;
import java.util.Scanner;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Interface com o usuario (console) responsavel por apresentar os dados:
 * todas as opcoes de ordenacao (menus de 0 a 8).
 */
public class JanelaVisualizarItemCardapio {

    protected static final String LINHA = "===========================================================================================================";

    protected ControladoraItensCardapio controladora;
    protected String coluna;
    protected boolean crescente;
    protected Scanner leitor;
    private Vector colunas = null;

    public JanelaVisualizarItemCardapio() {
        controladora = new ControladoraItensCardapio();
        leitor = new Scanner(System.in);
        this.obterNomeColunasTabela();
        this.coluna = colunas.get(0).toString();
        this.crescente = true;
    }

    protected Vector obterNomeColunasTabela() {
        if (colunas == null) {
            colunas = new Vector(10);
            colunas.addElement("Código");
            colunas.addElement("Nome");
            colunas.addElement("Categoria");
            colunas.addElement("Preço");
        }
        return colunas;
    }

    protected void limparTela() {
        for (int i = 0; i < 25; i++) {
            System.out.println();
        }
    }

    /** Le uma linha digitada e converte para inteiro. Retorna -1 se invalido e 0 se acabou a entrada. */
    protected int lerOpcao() {
        if (!leitor.hasNextLine()) {
            return 0;
        }
        try {
            return Integer.parseInt(leitor.nextLine().trim());
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    protected void preencherTabelaItens() {
        try {
            Vector linhas = controladora.obterLinhasItens(coluna, crescente);

            System.out.println("Legenda da ordem das colunas");
            System.out.print("[Linha]   -   ");
            for (int i = 0; i < colunas.size() - 1; i++) {
                System.out.print(colunas.get(i) + "   -   ");
            }
            System.out.println(colunas.get(colunas.size() - 1));
            System.out.println(LINHA);

            if (linhas.isEmpty()) {
                System.out.println("(nenhum item cadastrado)");
            }
            for (int i = 0; i < linhas.size(); i++) {
                Vector linha = (Vector) linhas.get(i);
                System.out.print("[" + (i + 1) + "]   -   ");
                for (int j = 0; j < colunas.size() - 1; j++) {
                    System.out.print(linha.get(j) + "   -   ");
                }
                System.out.println(linha.get(colunas.size() - 1));
                System.out.println("----------------------------------------------------------------------------------------------------------");
            }
            System.out.println(LINHA);
        } catch (IOException ex) {
            Logger.getLogger(JanelaVisualizarItemCardapio.class.getName()).log(Level.SEVERE, null, ex);
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(JanelaVisualizarItemCardapio.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    protected void montarCabecalho() {
        System.out.println(" Escolha uma das opções abaixo:");
        System.out.println(" 0) Sair");
        for (int i = 0; i < colunas.size(); i++) {
            System.out.println(" " + (2 * i + 1) + ") " + colunas.get(i) + " - Crescente");
            System.out.println(" " + (2 * i + 2) + ") " + colunas.get(i) + " - Decrescente");
        }
    }

    protected void montarLayout() {
        System.out.println(LINHA);
        this.montarCabecalho();
        System.out.println(LINHA);
        this.preencherTabelaItens();
    }

    /** Opcoes impares = crescente, pares = decrescente, da coluna (opcao - 1) / 2. */
    protected void definirOrdenacao(int opcao) {
        this.coluna = (String) this.colunas.get((opcao - 1) / 2);
        this.crescente = ((opcao % 2) == 1);
    }

    public void executar() {
        int qtMenus = colunas.size() * 2;
        int opcao;
        do {
            this.montarLayout();
            opcao = this.lerOpcao();
            limparTela();
            if (opcao == 0) {
                break;
            } else if (opcao >= 1 && opcao <= qtMenus) {
                this.definirOrdenacao(opcao);
            } else {
                System.out.println("Opção inválida!");
            }
        } while (true);
        leitor.close();
    }
}
