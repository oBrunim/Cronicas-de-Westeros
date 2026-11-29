package westeros.view;

import java.util.List;
import westeros.model.Casa;

/* Caixa de seleção para filtrar listagens por casa. */
public class FiltroCasas extends ComboTema<Object> {

    private static final long serialVersionUID = 1L;

    public static final String TODAS = "Todas as casas";
    public static final String SEM_CASA = "Sem casa";

    private final boolean incluirSemCasa;
    private boolean carregando = false;

    public FiltroCasas(boolean incluirSemCasa, Runnable aoMudar) {
        this.incluirSemCasa = incluirSemCasa;
        setRenderer(new RenderizadorLista(TODAS));
        addActionListener(e -> {
            if (!carregando) {
                aoMudar.run();
            }
        });
        recarregar(List.of());
    }

    /* Recarrega as opções preservando a seleção, quando a casa ainda existir. */
    public final void recarregar(List<Casa> casas) {
        Object anterior = getSelectedItem();
        carregando = true;
        try {
            removeAllItems();
            addItem(TODAS);
            if (incluirSemCasa) {
                addItem(SEM_CASA);
            }
            for (Casa casa : casas) {
                addItem(casa);
            }
            if (anterior != null) {
                setSelectedItem(anterior);
            }
            if (getSelectedItem() == null) {
                setSelectedIndex(0);
            }
        } finally {
            carregando = false;
        }
    }

    public boolean filtraSemCasa() {
        return SEM_CASA.equals(getSelectedItem());
    }

    /* A casa escolhida, ou {@code null} quando o filtro é Todas ou Sem casa. */
    public Casa casaEscolhida() {
        return getSelectedItem() instanceof Casa casa ? casa : null;
    }
}
