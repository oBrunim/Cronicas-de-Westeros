package westeros.view;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Path2D;
import javax.swing.BorderFactory;
import javax.swing.ComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JScrollPane;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

public class ComboTema<E> extends JComboBox<E> {

    private static final long serialVersionUID = 1L;

    public ComboTema() {
        super();
        configurar();
    }

    public ComboTema(E[] itens) {
        super(itens);
        configurar();
    }

    public ComboTema(ComboBoxModel<E> modelo) {
        super(modelo);
        configurar();
    }

    private void configurar() {
        setFont(Tema.CORPO);
        setBackground(Tema.PAPEL);
        setForeground(Tema.TINTA);
        setOpaque(true);
        setMaximumRowCount(10);
        setBorder(new LineBorder(Tema.LINHA));
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                setBorder(new LineBorder(Tema.OURO_ESCURO));
            }

            @Override
            public void focusLost(FocusEvent e) {
                setBorder(new LineBorder(Tema.LINHA));
            }
        });
    }

    @Override
    public void updateUI() {
        setUI(new InterfacePlana());
    }

    private static final class InterfacePlana extends BasicComboBoxUI {

        @Override
        protected JButton createArrowButton() {
            JButton botao = new JButton() {
                private static final long serialVersionUID = 1L;

                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Tema.PAPEL);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    float centroX = getWidth() / 2f;
                    float centroY = getHeight() / 2f;
                    Path2D.Float seta = new Path2D.Float();
                    seta.moveTo(centroX - 4, centroY - 2);
                    seta.lineTo(centroX + 4, centroY - 2);
                    seta.lineTo(centroX, centroY + 3);
                    seta.closePath();
                    g2.setColor(Tema.TINTA_SUAVE);
                    g2.fill(seta);
                    g2.dispose();
                }
            };
            botao.setBorder(BorderFactory.createEmptyBorder());
            botao.setContentAreaFilled(false);
            botao.setFocusable(false);
            botao.setPreferredSize(new Dimension(28, 20));
            return botao;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle area, boolean temFoco) {
            g.setColor(comboBox.isEnabled() ? Tema.PAPEL : Tema.CABECALHO);
            g.fillRect(area.x, area.y, area.width, area.height);
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox) {
                private static final long serialVersionUID = 1L;

                @Override
                protected JScrollPane createScroller() {
                    JScrollPane rolagem = super.createScroller();
                    Tema.estilizarRolagem(rolagem);
                    return rolagem;
                }
            };
            popup.setBorder(new LineBorder(Tema.LINHA));
            popup.getList().setSelectionBackground(Tema.SELECAO);
            popup.getList().setSelectionForeground(Tema.TINTA);
            return popup;
        }
    }
}
