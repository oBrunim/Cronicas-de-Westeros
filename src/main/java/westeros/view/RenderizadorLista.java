package westeros.view;

import java.awt.Component;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import westeros.model.Casa;
import westeros.model.CorHeraldica;

/*
Desenha itens de listas e caixas de seleção. Casas e cores heráldicas ganham um escudo;
valor nulo mostra um texto de apoio.
*/
public class RenderizadorLista extends DefaultListCellRenderer {

    private static final long serialVersionUID = 1L;

    private final String textoParaNulo;

    public RenderizadorLista(String textoParaNulo) {
        this.textoParaNulo = textoParaNulo;
    }

    @Override
    public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice, boolean selecionado,
            boolean foco) {
        super.getListCellRendererComponent(lista, valor, indice, selecionado, foco);
        setIcon(null);
        setIconTextGap(8);
        if (valor == null) {
            setText(textoParaNulo);
        } else if (valor instanceof Casa casa) {
            setText(casa.getNome());
            setIcon(new EscudoIcon(Tema.corDe(casa.getCor())));
        } else if (valor instanceof CorHeraldica cor) {
            setText(cor.getRotulo());
            setIcon(new EscudoIcon(Tema.corDe(cor)));
        }
        return this;
    }
}
