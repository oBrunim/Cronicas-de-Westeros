package westeros.view;

import java.awt.Component;
import javax.swing.JOptionPane;
import westeros.util.Texto;

/* Caixas de mensagem padronizadas de confirmação, aviso e erro. */
public final class Mensagens {

    private static final int LARGURA = 70;

    private Mensagens() {
    }

    public static void sucesso(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, Texto.quebrarLinhas(mensagem, LARGURA), "Operação concluída",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static void aviso(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, Texto.quebrarLinhas(mensagem, LARGURA), "Atenção",
                JOptionPane.WARNING_MESSAGE);
    }

    public static void erro(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, Texto.quebrarLinhas(mensagem, LARGURA), "Não foi possível concluir",
                JOptionPane.ERROR_MESSAGE);
    }

    /* Pergunta com dois botões. Cancelar é a opção padrão. Devolve true se confirmou. */
    public static boolean confirmar(Component pai, String titulo, String mensagem, String rotuloConfirmar) {
        Object[] opcoes = {rotuloConfirmar, "Cancelar"};
        int escolha = JOptionPane.showOptionDialog(pai, Texto.quebrarLinhas(mensagem, LARGURA), titulo,
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null, opcoes, opcoes[1]);
        return escolha == 0;
    }

    public static boolean confirmarExclusao(Component pai, String descricao) {
        return confirmar(pai, "Confirmar exclusão", "Excluir " + descricao + "?\nEsta ação não pode ser desfeita.",
                "Excluir");
    }
}
