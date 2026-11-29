package westeros.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import westeros.service.Servicos;

/** Conteúdo da janela principal: navegação lateral e as quatro telas do sistema. */
public final class PainelPrincipal extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int LARGURA_BARRA = 236;

    private final CardLayout cartas = new CardLayout();
    private final JPanel conteudo = new JPanel(cartas);
    private final JPanel navegacao = new JPanel();
    private final ButtonGroup grupo = new ButtonGroup();
    private final transient List<Atualizavel> telas = new ArrayList<>();

    public PainelPrincipal(Servicos servicos) {
        super(new BorderLayout());
        navegacao.setLayout(new BoxLayout(navegacao, BoxLayout.Y_AXIS));
        navegacao.setOpaque(false);
        add(montarBarraLateral(), BorderLayout.WEST);
        add(conteudo, BorderLayout.CENTER);

        Runnable aoAlterar = this::atualizarTudo;
        adicionarTela("painel", "Painel geral", new PainelGeralPanel(servicos));
        adicionarTela("casas", "Casas", new CasasPanel(servicos, aoAlterar));
        adicionarTela("personagens", "Personagens", new PersonagensPanel(servicos, aoAlterar));
        adicionarTela("exercitos", "Exércitos", new ExercitosPanel(servicos, aoAlterar));
    }

    /** Relê os dados em todas as telas (chamado após qualquer alteração). */
    public void atualizarTudo() {
        for (Atualizavel tela : telas) {
            tela.atualizar();
        }
    }

    private <P extends JComponent & Atualizavel> void adicionarTela(String chave, String rotulo, P tela) {
        conteudo.add(tela, chave);
        telas.add(tela);

        BotaoNavegacao botao = new BotaoNavegacao(rotulo);
        grupo.add(botao);
        navegacao.add(botao);
        botao.addActionListener(e -> {
            cartas.show(conteudo, chave);
            tela.atualizar();
        });
        if (telas.size() == 1) {
            botao.setSelected(true);
        }
    }

    private JPanel montarBarraLateral() {
        JLabel escudo = new JLabel(new EscudoIcon(Tema.OURO, 26, 32));
        JLabel marca = new JLabel("<html>Crônicas<br>de Westeros</html>");
        marca.setFont(Tema.MARCA);
        marca.setForeground(Tema.OURO);
        JLabel reinado = new JLabel("Reinado de Robert Baratheon");
        reinado.setFont(Tema.PEQUENA);
        reinado.setForeground(Tema.TEXTO_SUAVE_NO_FERRO);

        JPanel identidade = new JPanel();
        identidade.setLayout(new BoxLayout(identidade, BoxLayout.Y_AXIS));
        identidade.setOpaque(false);
        identidade.setBorder(new EmptyBorder(28, 28, 26, 20));
        for (JComponent item : new JComponent[] {escudo, marca, reinado}) {
            item.setAlignmentX(LEFT_ALIGNMENT);
        }
        identidade.add(escudo);
        identidade.add(Box.createVerticalStrut(14));
        identidade.add(marca);
        identidade.add(Box.createVerticalStrut(8));
        identidade.add(reinado);

        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Tema.FERRO);
        barra.setPreferredSize(new Dimension(LARGURA_BARRA, 100));
        barra.add(identidade, BorderLayout.NORTH);
        barra.add(navegacao, BorderLayout.CENTER);
        return barra;
    }

    /** Item da navegação lateral: faixa dourada à esquerda quando selecionado. */
    private static final class BotaoNavegacao extends JToggleButton {

        private static final long serialVersionUID = 1L;

        BotaoNavegacao(String texto) {
            super(texto);
            setFont(Tema.CORPO_NEGRITO.deriveFont(14f));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setHorizontalAlignment(SwingConstants.LEFT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(LARGURA_BARRA, 46));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setAlignmentX(LEFT_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            boolean selecionado = isSelected();
            if (selecionado) {
                g2.setColor(Tema.FERRO_CLARO);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Tema.OURO);
                g2.fillRect(0, 0, 4, getHeight());
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(0x2A3341));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
            if (isFocusOwner()) {
                g2.setColor(Tema.OURO);
                g2.drawRect(8, 4, getWidth() - 17, getHeight() - 9);
            }
            g2.setFont(getFont());
            g2.setColor(selecionado ? Tema.OURO : Tema.TEXTO_NO_FERRO);
            FontMetrics medidas = g2.getFontMetrics();
            g2.drawString(getText(), 28, (getHeight() - medidas.getHeight()) / 2 + medidas.getAscent());
            g2.dispose();
        }
    }
}
