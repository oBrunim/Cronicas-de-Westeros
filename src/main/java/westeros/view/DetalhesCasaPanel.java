package westeros.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import westeros.model.Casa;
import westeros.model.Personagem;
import westeros.model.UnidadeMilitar;
import westeros.util.Texto;

/* Ficha da casa selecionada (dados gerais, personagens e unidades militares) */
public class DetalhesCasaPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String VAZIO = "vazio";
    private static final String FICHA = "ficha";

    private final CardLayout cartas = new CardLayout();
    private final JLabel nome = new JLabel();
    private final JLabel lema = new JLabel();
    private final JTextArea dados = Tema.textoCorrido(Tema.TINTA);
    private final JLabel efetivo = new JLabel();
    private final JLabel tituloMembros = new JLabel();
    private final JLabel tituloUnidades = new JLabel();
    private final DefaultListModel<Personagem> membros = new DefaultListModel<>();
    private final DefaultListModel<UnidadeMilitar> unidades = new DefaultListModel<>();

    public DetalhesCasaPanel() {
        setLayout(cartas);
        setBackground(Tema.PAPEL);
        setBorder(new LineBorder(Tema.LINHA));

        JLabel aviso = new JLabel("<html><center>Selecione uma casa na tabela<br>"
                + "para ver seus personagens<br>e exércitos.</center></html>", SwingConstants.CENTER);
        aviso.setFont(Tema.CORPO);
        aviso.setForeground(Tema.TINTA_SUAVE);

        add(aviso, VAZIO);
        add(montarFicha(), FICHA);
        exibir(null);
    }

    private JPanel montarFicha() {
        nome.setFont(Tema.SUBTITULO.deriveFont(22f));
        nome.setForeground(Tema.TINTA);
        nome.setIconTextGap(10);
        lema.setFont(Tema.CORPO.deriveFont(Font.ITALIC));
        lema.setForeground(Tema.TINTA_SUAVE);

        efetivo.setFont(Tema.CORPO_NEGRITO);
        efetivo.setForeground(Tema.TINTA);

        JPanel topo = new JPanel(new BorderLayout(0, 6));
        topo.setOpaque(false);
        JPanel identificacao = new JPanel(new BorderLayout(0, 2));
        identificacao.setOpaque(false);
        identificacao.add(nome, BorderLayout.NORTH);
        identificacao.add(lema, BorderLayout.CENTER);
        topo.add(identificacao, BorderLayout.NORTH);
        topo.add(dados, BorderLayout.CENTER);
        topo.add(efetivo, BorderLayout.SOUTH);

        JList<Personagem> listaMembros = new JList<>(membros);
        listaMembros.setCellRenderer(new RenderizadorItem());
        JList<UnidadeMilitar> listaUnidades = new JList<>(unidades);
        listaUnidades.setCellRenderer(new RenderizadorItem());
        for (JList<?> lista : new JList<?>[] {listaMembros, listaUnidades}) {
            lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            lista.setFont(Tema.CORPO);
            lista.setFixedCellHeight(26);
        }

        JPanel listas = new JPanel(new GridLayout(2, 1, 0, 12));
        listas.setOpaque(false);
        listas.add(bloco(tituloMembros, listaMembros));
        listas.add(bloco(tituloUnidades, listaUnidades));

        JPanel ficha = new JPanel(new BorderLayout(0, 14));
        ficha.setOpaque(false);
        ficha.setBorder(new EmptyBorder(18, 18, 16, 18));
        ficha.add(topo, BorderLayout.NORTH);
        ficha.add(listas, BorderLayout.CENTER);
        return ficha;
    }

    private static JPanel bloco(JLabel titulo, JList<?> lista) {
        titulo.setFont(Tema.CORPO_NEGRITO);
        titulo.setForeground(Tema.TINTA);
        JScrollPane rolagem = new JScrollPane(lista);
        rolagem.setBorder(BorderFactory.createLineBorder(Tema.LINHA));
        Tema.estilizarRolagem(rolagem);
        JPanel bloco = new JPanel(new BorderLayout(0, 6));
        bloco.setOpaque(false);
        bloco.add(titulo, BorderLayout.NORTH);
        bloco.add(rolagem, BorderLayout.CENTER);
        return bloco;
    }

    /* Mostra os dados da casa; {@code null} volta ao aviso inicial. */
    public void exibir(Casa casa) {
        if (casa == null) {
            cartas.show(this, VAZIO);
            return;
        }
        nome.setText(casa.getNome());
        nome.setIcon(new EscudoIcon(Tema.corDe(casa.getCor()), 20, 24));
        lema.setText(casa.getLema().isEmpty() ? "Sem lema registrado" : "“" + casa.getLema() + "”");

        StringBuilder texto = new StringBuilder("Sede: ").append(casa.getSede())
                .append("\nRegião: ").append(casa.getRegiao());
        if (!casa.getBrasao().isEmpty()) {
            texto.append("\nBrasão: ").append(casa.getBrasao());
        }
        dados.setText(texto.toString());
        efetivo.setText("Efetivo total: " + Texto.plural(casa.getTotalSoldados(), "soldado", "soldados"));

        membros.clear();
        casa.getMembros().forEach(membros::addElement);
        unidades.clear();
        casa.getUnidades().forEach(unidades::addElement);
        tituloMembros.setText("Personagens (" + membros.size() + ")");
        tituloUnidades.setText("Unidades militares (" + unidades.size() + ")");
        cartas.show(this, FICHA);
    }

    /* Uma linha por item: nome e, ao lado, o complemento mais útil (título ou efetivo). */
    private static class RenderizadorItem extends DefaultListCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                boolean selecionado, boolean foco) {
            super.getListCellRendererComponent(lista, valor, indice, selecionado, foco);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            if (valor instanceof Personagem personagem) {
                setText(personagem.getTitulo().isEmpty() ? personagem.getNome()
                        : personagem.getNome() + ", " + personagem.getTitulo());
            } else if (valor instanceof UnidadeMilitar unidade) {
                setText(unidade.getNome() + ", " + Texto.plural(unidade.getQuantidade(), "soldado", "soldados"));
            }
            setToolTipText(getText());
            return this;
        }
    }
}
