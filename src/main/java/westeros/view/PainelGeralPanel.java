package westeros.view;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import westeros.model.Casa;
import westeros.model.TipoUnidade;
import westeros.service.Indicadores;
import westeros.service.Servicos;
import westeros.util.Texto;

/* Números do reino e distribuição do efetivo militar. */
public final class PainelGeralPanel extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final transient Servicos servicos;
    private final JLabel numeroCasas = new JLabel();
    private final JLabel numeroPersonagens = new JLabel();
    private final JLabel numeroUnidades = new JLabel();
    private final JLabel numeroSoldados = new JLabel();
    private final GraficoBarras graficoCasas = new GraficoBarras("Nenhuma casa cadastrada.");
    private final GraficoBarras graficoTipos = new GraficoBarras("Nenhuma unidade cadastrada.");
    private final JTextArea destaques = Tema.textoCorrido(Tema.TINTA);

    public PainelGeralPanel(Servicos servicos) {
        super(new BorderLayout(0, 18));
        this.servicos = servicos;
        setBackground(Tema.PEDRA);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel titulo = new JLabel("Painel geral");
        titulo.setFont(Tema.TITULO);
        titulo.setForeground(Tema.TINTA);
        JLabel dica = new JLabel("Westeros em números, no reinado de Robert Baratheon.");
        dica.setFont(Tema.CORPO);
        dica.setForeground(Tema.TINTA_SUAVE);
        JPanel cabecalho = new JPanel(new BorderLayout(0, 4));
        cabecalho.setOpaque(false);
        cabecalho.add(titulo, BorderLayout.NORTH);
        cabecalho.add(dica, BorderLayout.CENTER);

        JPanel direita = new JPanel(new GridLayout(2, 1, 0, 16));
        direita.setOpaque(false);
        direita.add(cartao("Efetivo por tipo de unidade", rolavel(graficoTipos)));
        direita.add(cartao("Destaques", destaques));

        JPanel principal = new JPanel(new GridBagLayout());
        principal.setOpaque(false);
        GridBagConstraints esquerdaRestricao = new GridBagConstraints();
        esquerdaRestricao.gridx = 0;
        esquerdaRestricao.weightx = 0.56;
        esquerdaRestricao.weighty = 1;
        esquerdaRestricao.fill = GridBagConstraints.BOTH;
        esquerdaRestricao.insets = new Insets(0, 0, 0, 16);
        principal.add(cartao("Efetivo militar por casa", rolavel(graficoCasas)), esquerdaRestricao);
        GridBagConstraints direitaRestricao = new GridBagConstraints();
        direitaRestricao.gridx = 1;
        direitaRestricao.weightx = 0.44;
        direitaRestricao.weighty = 1;
        direitaRestricao.fill = GridBagConstraints.BOTH;
        principal.add(direita, direitaRestricao);

        JPanel centro = new JPanel(new BorderLayout(0, 16));
        centro.setOpaque(false);
        centro.add(montarResumo(), BorderLayout.NORTH);
        centro.add(principal, BorderLayout.CENTER);

        add(cabecalho, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        atualizar();
    }

    private JPanel montarResumo() {
        JPanel faixa = new JPanel(new GridLayout(1, 4));
        faixa.setBackground(Tema.PAPEL);
        faixa.setBorder(new LineBorder(Tema.LINHA));
        faixa.add(celula(numeroCasas, "Casas nobres", false));
        faixa.add(celula(numeroPersonagens, "Personagens", true));
        faixa.add(celula(numeroUnidades, "Unidades militares", true));
        faixa.add(celula(numeroSoldados, "Soldados", true));
        return faixa;
    }

    private static JPanel celula(JLabel numero, String legenda, boolean comDivisoria) {
        numero.setFont(Tema.NUMERO);
        numero.setForeground(Tema.TINTA);
        JLabel rotulo = new JLabel(legenda);
        rotulo.setFont(Tema.CORPO);
        rotulo.setForeground(Tema.TINTA_SUAVE);

        JPanel celula = new JPanel(new BorderLayout(0, 0));
        celula.setBackground(Tema.PAPEL);
        celula.setBorder(new CompoundBorder(
                comDivisoria ? new MatteBorder(0, 1, 0, 0, Tema.LINHA) : new EmptyBorder(0, 0, 0, 0),
                new EmptyBorder(14, 24, 14, 24)));
        celula.add(numero, BorderLayout.CENTER);
        celula.add(rotulo, BorderLayout.SOUTH);
        return celula;
    }

    private static JPanel cartao(String titulo, JComponent conteudo) {
        JLabel rotulo = new JLabel(titulo);
        rotulo.setFont(Tema.SUBTITULO);
        rotulo.setForeground(Tema.TINTA);
        JPanel cartao = new JPanel(new BorderLayout(0, 10));
        cartao.setBackground(Tema.PAPEL);
        cartao.setBorder(new CompoundBorder(new LineBorder(Tema.LINHA), new EmptyBorder(16, 18, 14, 18)));
        cartao.add(rotulo, BorderLayout.NORTH);
        cartao.add(conteudo, BorderLayout.CENTER);
        return cartao;
    }

    private static JScrollPane rolavel(JComponent conteudo) {
        JScrollPane rolagem = new JScrollPane(conteudo, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        rolagem.setBorder(null);
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        Tema.estilizarRolagem(rolagem);
        return rolagem;
    }

    @Override
    public void atualizar() {
        Indicadores indicadores = servicos.painel().calcular();

        numeroCasas.setText(Texto.formatarNumero(indicadores.totalCasas()));
        numeroPersonagens.setText(Texto.formatarNumero(indicadores.totalPersonagens()));
        numeroUnidades.setText(Texto.formatarNumero(indicadores.totalUnidades()));
        numeroSoldados.setText(Texto.formatarNumero(indicadores.totalSoldados()));

        graficoCasas.definir(indicadores.casasPorEfetivo().stream()
                .map(casa -> new GraficoBarras.Barra(casa.getNome(), casa.getTotalSoldados(),
                        Tema.corDe(casa.getCor())))
                .collect(Collectors.toList()));

        List<GraficoBarras.Barra> porTipo = new ArrayList<>();
        for (Map.Entry<TipoUnidade, Integer> entrada : indicadores.efetivoPorTipo().entrySet()) {
            porTipo.add(new GraficoBarras.Barra(entrada.getKey().getRotulo(), entrada.getValue(), Tema.ACO));
        }
        graficoTipos.definir(porTipo);

        destaques.setText(String.join("\n\n", montarDestaques(indicadores)));
        destaques.setCaretPosition(0);
    }

    private static List<String> montarDestaques(Indicadores indicadores) {
        List<String> linhas = new ArrayList<>();
        if (indicadores.casaMaiorExercito() != null) {
            Casa casa = indicadores.casaMaiorExercito();
            linhas.add("Maior exército: Casa " + casa.getNome() + ", com "
                    + Texto.plural(casa.getTotalSoldados(), "soldado", "soldados") + ".");
        } else {
            linhas.add("Nenhuma casa tem soldados cadastrados.");
        }
        if (indicadores.casaMaisPersonagens() != null) {
            Casa casa = indicadores.casaMaisPersonagens();
            linhas.add("Mais personagens: Casa " + casa.getNome() + ", com " + casa.getMembros().size() + ".");
        }
        if (indicadores.totalCasas() > 0) {
            linhas.add("Média de " + Texto.formatarNumero(Math.round(indicadores.mediaSoldadosPorCasa()))
                    + " soldados por casa.");
            if (indicadores.casasSemExercito().isEmpty()) {
                linhas.add("Todas as casas têm ao menos uma unidade militar.");
            } else {
                linhas.add("Sem unidades militares: " + indicadores.casasSemExercito().stream()
                        .map(Casa::getNome).collect(Collectors.joining(", ")) + ".");
            }
        }
        linhas.add(indicadores.personagensSemCasa() == 0 ? "Todos os personagens têm casa."
                : Texto.plural(indicadores.personagensSemCasa(), "personagem", "personagens") + " sem casa.");
        return linhas;
    }
}
