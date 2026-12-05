package windows;

import java.io.IOException;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Herda de JanelaVisualizarItemCardapio e acrescenta
 * inclusao, alteracao e exclusao de itens (CRUD completo).
 */
public class JanelaPrincipalItemCardapio extends JanelaVisualizarItemCardapio {

    @Override
    protected void montarCabecalho() {
        super.montarCabecalho();
        int qtMenus = this.obterNomeColunasTabela().size() * 2;
        System.out.println(" " + (qtMenus + 1) + ") Incluir Novo Item");
        System.out.println(" " + (qtMenus + 2) + ") Alterar Item");
        System.out.println(" " + (qtMenus + 3) + ") Excluir Item");
    }

    private String obterRotuloEntrada(int i) {
        String nome = this.obterNomeColunasTabela().get(i).toString();
        if (nome.equals("Preço")) {
            return nome + " (ex.: 12,50)";
        }
        return nome;
    }

    private Vector lerDados() {
        System.out.println(LINHA);
        System.out.println("Digite os seguintes dados: ");
        Vector colunas = this.obterNomeColunasTabela();
        Vector dados = new Vector();
        for (int i = 0; i < colunas.size(); i++) {
            System.out.println(this.obterRotuloEntrada(i));
            dados.add(leitor.hasNextLine() ? leitor.nextLine() : "");
        }
        System.out.println("");
        System.out.println(LINHA);
        return dados;
    }

    private void incluir() {
        limparTela();
        Vector dados = lerDados();
        try {
            this.controladora.inserirNovoItem(dados);
            limparTela();
            System.out.println("Item incluído com sucesso!");
        } catch (IllegalArgumentException ex) {
            limparTela();
            System.out.println("Não foi possível incluir. " + ex.getMessage());
        } catch (IOException ex) {
            Logger.getLogger(JanelaPrincipalItemCardapio.class.getName()).log(Level.SEVERE, null, ex);
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(JanelaPrincipalItemCardapio.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void alterar() {
        System.out.println("Digite o número da linha que deseja alterar: ");
        try {
            this.controladora.setMarcador(this.lerOpcao());
            limparTela();
            Vector dados = lerDados();
            this.controladora.alterarItem(dados);
            limparTela();
            System.out.println("Item alterado com sucesso!");
        } catch (IllegalArgumentException ex) {
            limparTela();
            System.out.println("Não foi possível alterar. " + ex.getMessage());
        } catch (IOException ex) {
            Logger.getLogger(JanelaPrincipalItemCardapio.class.getName()).log(Level.SEVERE, null, ex);
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(JanelaPrincipalItemCardapio.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void excluir() {
        System.out.println("Digite o número da linha que deseja excluir: ");
        try {
            this.controladora.setMarcador(this.lerOpcao());
            this.controladora.excluirItem();
            limparTela();
            System.out.println("Item excluído com sucesso!");
        } catch (IllegalArgumentException ex) {
            limparTela();
            System.out.println("Não foi possível excluir. " + ex.getMessage());
        } catch (IOException ex) {
            Logger.getLogger(JanelaPrincipalItemCardapio.class.getName()).log(Level.SEVERE, null, ex);
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(JanelaPrincipalItemCardapio.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @Override
    public void executar() {
        int qtMenus = this.obterNomeColunasTabela().size() * 2;
        int opcao;
        do {
            this.montarLayout();
            opcao = this.lerOpcao();
            if (opcao == 0) {
                break;
            } else if (opcao >= 1 && opcao <= qtMenus) {   // ordenação
                limparTela();
                this.definirOrdenacao(opcao);
            } else if (opcao == qtMenus + 1) {               // incluir
                incluir();
            } else if (opcao == qtMenus + 2) {               // alterar
                alterar();
            } else if (opcao == qtMenus + 3) {               // excluir
                excluir();
            } else {
                limparTela();
                System.out.println("Opção inválida!");
            }
        } while (true);
        leitor.close();
    }
}
