package locadora;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class MenuRelatorio {
    private final Scanner sc;
    private final ClienteDAO clienteDao = new ClienteDAO();

    public MenuRelatorio(Scanner sc) {
        this.sc = sc;
    }

    public void executar() {
        int op;
        do {
            System.out.println("\n=== RELATORIOS ===");
            System.out.println("1 - Fitas locadas e nao devolvidas");
            System.out.println("2 - Valor a ser recebido (por ano/mes)");
            System.out.println("3 - Valor gasto por cliente (e dependentes)");
            System.out.println("0 - Voltar");
            op = lerInt("Opcao: ");
            try {
                switch (op) {
                    case 1: GeradorRelatorio.gerar("relFitasNaoDevolvidas", null); break;
                    case 2: GeradorRelatorio.gerar("relValorAReceber", null); break;
                    case 3: valorPorCliente(); break;
                    case 0: break;
                    default: System.out.println("Opcao invalida.");
                }
            } catch (SQLException e) {
                System.out.println("Erro no banco: " + e.getMessage());
            }
        } while (op != 0);
    }

    private void valorPorCliente() throws SQLException {
        int cod = lerInt("Codigo do cliente: ");
        Cliente c = clienteDao.buscar(cod);
        if (c == null) {
            System.out.println("Cliente nao encontrado.");
            return;
        }
        Map<String, Object> p = new HashMap<>();
        p.put("cod_cliente", cod); // Integer, igual ao tipo do parametro no relatorio
        GeradorRelatorio.gerar("relValorPorCliente", p);
    }

    private int lerInt(String msg) {
        System.out.print(msg);
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
