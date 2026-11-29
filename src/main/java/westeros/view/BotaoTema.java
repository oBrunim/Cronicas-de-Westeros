package westeros.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;

public final class BotaoTema extends JButton {

    private static final long serialVersionUID = 1L;
    private static final int ARCO = 8;

    /* PRIMARIO: ação principal da tela. SECUNDARIO: demais ações. PERIGO: ações destrutivas. */
    public enum Estilo { PRIMARIO, SECUNDARIO, PERIGO }

    private final Estilo estilo;

    public BotaoTema(String texto, Estilo estilo) {
        super(texto);
        this.estilo = estilo;
        setFont(Tema.CORPO_NEGRITO);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics medidas = getFontMetrics(getFont());
        return new Dimension(medidas.stringWidth(getText()) + 36, Math.max(36, medidas.getHeight() + 16));
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        boolean ativo = isEnabled();
        boolean pressionado = ativo && getModel().isPressed();
        boolean sobre = ativo && getModel().isRollover();
        int largura = getWidth();
        int altura = getHeight();

        Color fundo;
        Color borda = null;
        Color texto;
        switch (estilo) {
            case PRIMARIO:
                fundo = !ativo ? Tema.LINHA : pressionado ? Tema.OURO.darker() : sobre ? Tema.OURO.brighter()
                        : Tema.OURO;
                texto = ativo ? Tema.TINTA : Tema.TINTA_SUAVE;
                break;
            case PERIGO:
                fundo = pressionado ? Tema.CABECALHO : sobre ? Tema.ZEBRA : Tema.PAPEL;
                borda = ativo ? Tema.PERIGO : Tema.LINHA;
                texto = ativo ? Tema.PERIGO : Tema.LINHA;
                break;
            default:
                fundo = pressionado ? Tema.CABECALHO : sobre ? Tema.ZEBRA : Tema.PAPEL;
                borda = Tema.LINHA;
                texto = ativo ? Tema.TINTA : Tema.LINHA;
                break;
        }

        g2.setColor(fundo);
        g2.fillRoundRect(0, 0, largura, altura, ARCO, ARCO);
        if (borda != null) {
            g2.setColor(borda);
            g2.drawRoundRect(0, 0, largura - 1, altura - 1, ARCO, ARCO);
        }
        if (isFocusOwner()) {
            g2.setColor(Tema.OURO_ESCURO);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, largura - 3, altura - 3, ARCO, ARCO);
        }

        g2.setFont(getFont());
        FontMetrics medidas = g2.getFontMetrics();
        int x = (largura - medidas.stringWidth(getText())) / 2;
        int y = (altura - medidas.getHeight()) / 2 + medidas.getAscent();
        g2.setColor(texto);
        g2.drawString(getText(), x, y);
        g2.dispose();
    }
}
