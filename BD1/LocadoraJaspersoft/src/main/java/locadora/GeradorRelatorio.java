package locadora;

import java.awt.Desktop;
import java.io.File;
import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;

/**
 * Chama qualquer relatorio .jasper que esteja em src/main/resources/relatorios.
 * Gera um PDF na pasta do usuario e tenta abri-lo.
 */
public class GeradorRelatorio {

    private static final String PASTA_RELATORIOS = "relatorios/";
    private static final String LOGO = "imagens/IFES.png";

    // nomeJasper: ex. "relFitasNaoDevolvidas" (sem extensao)
    // parametros: parametros especificos do relatorio (pode ser null)
    public static void gerar(String nomeJasper, Map<String, Object> parametros) {
        try {
            Connection con = ConexaoBD.getConexao();

            Map<String, Object> params = new HashMap<>();
            if (parametros != null) {
                params.putAll(parametros);
            }
            params.put("logo", LOGO); // logo pertence a aplicacao, entao ela que passa

            String caminho = PASTA_RELATORIOS + nomeJasper + ".jasper";
            InputStream stream = Thread.currentThread()
                    .getContextClassLoader().getResourceAsStream(caminho);
            if (stream == null) {
                System.out.println("Relatorio NAO encontrado: " + caminho);
                return;
            }

            JasperReport report = (JasperReport) JRLoader.loadObject(stream);
            JasperPrint print = JasperFillManager.fillReport(report, params, con);

            String caminhoPdf = System.getProperty("user.home") + File.separator + nomeJasper + ".pdf";
            JasperExportManager.exportReportToPdfFile(print, caminhoPdf);

            File pdf = new File(caminhoPdf);
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(pdf);
            } else {
                System.out.println("Relatorio salvo em: " + pdf.getAbsolutePath());
            }
        } catch (Exception e) {
            System.out.println("Falha ao gerar relatorio: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
