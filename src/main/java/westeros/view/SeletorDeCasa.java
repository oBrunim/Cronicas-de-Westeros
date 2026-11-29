package westeros.view;

import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import westeros.model.Casa;

/* Diálogo simples para escolher uma casa. */
public final class SeletorDeCasa {

    /* Resultado quando a pessoa escolhe remover a associação. */
    public static final String SEM_CASA = "Sem casa";

    private SeletorDeCasa() {
    }

    /*
    Devolve a {@link Casa} escolhida, {@link #SEM_CASA} (se permitido) ou {@code null}
    quando a pessoa cancela.
    */
    public static Object escolher(Component pai, String titulo, String mensagem, List<Casa> casas, Casa atual,
            boolean permitirSemCasa) {
        List<Object> opcoes = new ArrayList<>();
        if (permitirSemCasa) {
            opcoes.add(SEM_CASA);
        }
        opcoes.addAll(casas);

        ComboTema<Object> combo = new ComboTema<>(opcoes.toArray());
        combo.setRenderer(new RenderizadorLista(SEM_CASA));
        combo.setSelectedItem(atual != null ? atual : (permitirSemCasa ? SEM_CASA : opcoes.get(0)));

        int resposta = JOptionPane.showConfirmDialog(pai, new Object[] {mensagem, combo}, titulo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        return resposta == JOptionPane.OK_OPTION ? combo.getSelectedItem() : null;
    }
}
