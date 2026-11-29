package westeros;

import java.util.Arrays;
import java.util.Locale;
import javax.swing.SwingUtilities;
import westeros.service.Servicos;
import westeros.view.JanelaPrincipal;
import westeros.view.Mensagens;
import westeros.view.Tema;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.forLanguageTag("pt-BR"));
        boolean comDemonstracao = !Arrays.asList(args).contains("--vazio");

        Thread.setDefaultUncaughtExceptionHandler((thread, erro) -> {
            erro.printStackTrace();
            SwingUtilities.invokeLater(() -> Mensagens.erro(null,
                    "Ocorreu um erro inesperado e a operação foi interrompida: " + erro));
        });

        SwingUtilities.invokeLater(() -> {
            Tema.aplicar();
            Servicos servicos = new Servicos();
            if (comDemonstracao) {
                servicos.carregarDadosDeDemonstracao();
            }
            new JanelaPrincipal(servicos).setVisible(true);
        });
    }
}
