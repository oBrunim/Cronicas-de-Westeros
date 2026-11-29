package westeros.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import westeros.util.Texto;

/* 
Gráfico de barras horizontais desenhado com Java 2D, com rótulo à esquerda e 
valor ao fim da barra. 
*/
public class GraficoBarras extends JPanel implements Scrollable {

    private static final long serialVersionUID = 1L;
    private static final int ALTURA_LINHA = 30;

    /* Uma barra do gráfico. */
    public record Barra(String rotulo, int valor, Color cor) {
    }

    private transient List<Barra> barras = List.of();
    private final String mensagemVazia;

    public GraficoBarras(String mensagemVazia) {
        this.mensagemVazia = mensagemVazia;
        setOpaque(false);
        setFont(Tema.CORPO);
    }

    public void definir(List<Barra> novasBarras) {
        barras = List.copyOf(novasBarras);
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(260, Math.max(40, barras.size() * ALTURA_LINHA + 4));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(getFont());
        FontMetrics medidas = g2.getFontMetrics();

        if (barras.isEmpty()) {
            g2.setColor(Tema.TINTA_SUAVE);
            g2.drawString(mensagemVazia, 0, medidas.getAscent() + 6);
            g2.dispose();
            return;
        }

        int maior = 1;
        int larguraRotulo = 0;
        for (Barra barra : barras) {
            maior = Math.max(maior, barra.valor());
            larguraRotulo = Math.max(larguraRotulo, medidas.stringWidth(barra.rotulo()));
        }
        larguraRotulo = Math.min(larguraRotulo, 150);
        int larguraValor = medidas.stringWidth(Texto.formatarNumero(maior)) + 12;
        int inicioBarra = larguraRotulo + 14;
        int larguraMaxima = Math.max(20, getWidth() - inicioBarra - larguraValor);

        for (int i = 0; i < barras.size(); i++) {
            Barra barra = barras.get(i);
            int topo = 2 + i * ALTURA_LINHA;
            int linhaDeBase = topo + (ALTURA_LINHA - medidas.getHeight()) / 2 + medidas.getAscent();

            g2.setColor(Tema.TINTA);
            g2.drawString(ajustar(medidas, barra.rotulo(), larguraRotulo), 0, linhaDeBase);

            int largura = barra.valor() <= 0 ? 0
                    : Math.max(3, (int) Math.round((double) larguraMaxima * barra.valor() / maior));
            if (largura > 0) {
                g2.setColor(barra.cor());
                g2.fillRoundRect(inicioBarra, topo + 6, largura, ALTURA_LINHA - 12, 4, 4);
            }
            g2.setColor(Tema.TINTA_SUAVE);
            g2.drawString(Texto.formatarNumero(barra.valor()), inicioBarra + largura + 8, linhaDeBase);
        }
        g2.dispose();
    }

    private static String ajustar(FontMetrics medidas, String texto, int larguraMaxima) {
        if (medidas.stringWidth(texto) <= larguraMaxima) {
            return texto;
        }
        String cortado = texto;
        while (cortado.length() > 1 && medidas.stringWidth(cortado + "…") > larguraMaxima) {
            cortado = cortado.substring(0, cortado.length() - 1);
        }
        return cortado + "…";
    }

    // O gráfico acompanha a largura da área visível e rola na vertical quando há muitas barras.

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle area, int orientacao, int direcao) {
        return ALTURA_LINHA;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle area, int orientacao, int direcao) {
        return ALTURA_LINHA * 4;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
