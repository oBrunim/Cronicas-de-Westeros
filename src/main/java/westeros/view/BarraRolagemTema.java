package westeros.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.plaf.basic.BasicScrollBarUI;

/* Barra de rolagem plana e fina, sem setas, no estilo do tema. */
final class BarraRolagemTema extends BasicScrollBarUI {

    private static final Color POLEGAR = new Color(0xB4BCC6);

    @Override
    protected void configureScrollBarColors() {
        thumbColor = POLEGAR;
        trackColor = Tema.CABECALHO;
    }

    @Override
    protected JButton createDecreaseButton(int orientacao) {
        return botaoInvisivel();
    }

    @Override
    protected JButton createIncreaseButton(int orientacao) {
        return botaoInvisivel();
    }

    private static JButton botaoInvisivel() {
        JButton botao = new JButton();
        Dimension zero = new Dimension(0, 0);
        botao.setPreferredSize(zero);
        botao.setMinimumSize(zero);
        botao.setMaximumSize(zero);
        botao.setFocusable(false);
        return botao;
    }

    @Override
    public Dimension getPreferredSize(JComponent componente) {
        return scrollbar.getOrientation() == JScrollBar.VERTICAL ? new Dimension(12, 48) : new Dimension(48, 12);
    }

    @Override
    protected void paintTrack(Graphics g, JComponent componente, Rectangle area) {
        g.setColor(Tema.CABECALHO);
        g.fillRect(area.x, area.y, area.width, area.height);
    }

    @Override
    protected void paintThumb(Graphics g, JComponent componente, Rectangle area) {
        if (area.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isDragging || isThumbRollover() ? Tema.TINTA_SUAVE : POLEGAR);
        g2.fillRoundRect(area.x + 2, area.y + 2, area.width - 4, area.height - 4, 8, 8);
        g2.dispose();
    }
}
