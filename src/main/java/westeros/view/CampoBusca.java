package westeros.view;

import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.JTextField;

/* Campo de texto que mostra uma dica enquanto está vazio. */
public final class CampoBusca extends JTextField {

    private static final long serialVersionUID = 1L;

    private final String dica;

    public CampoBusca(String dica, int colunas) {
        super(colunas);
        this.dica = dica;
        Tema.estilizarCampo(this);
        getAccessibleContext().setAccessibleName(dica);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText().isEmpty()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(getFont());
            g2.setColor(Tema.TINTA_SUAVE);
            FontMetrics medidas = g2.getFontMetrics();
            Insets margem = getInsets();
            int y = (getHeight() - medidas.getHeight()) / 2 + medidas.getAscent();
            g2.drawString(dica, margem.left, y);
            g2.dispose();
        }
    }
}
