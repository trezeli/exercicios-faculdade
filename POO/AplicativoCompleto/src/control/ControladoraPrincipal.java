package control;

import windows.JanelaPrincipalItemCardapio;
import windows.JanelaVisualizarItemCardapio;

/**
 * Ponto de partida do sistema (contem o main).
 */
public class ControladoraPrincipal {

    public static void main(String[] args) {
        JanelaVisualizarItemCardapio janela = new JanelaPrincipalItemCardapio();
        janela.executar();
    }
}
