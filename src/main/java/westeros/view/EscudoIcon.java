package westeros.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.Icon;

/* Escudo heráldico pintado com a cor da casa. Identifica a casa em tabelas, listas e gráficos. */
public class EscudoIcon implements Icon {

    private final Color cor;
    private final int largura;
    private final int altura;

    public EscudoIcon(Color cor) {
        this(cor, 14, 17);
    }

    public EscudoIcon(Color cor, int largura, int altura) {
        this.cor = cor;
        this.largura = largura;
        this.altura = altura;
    }

    @Override
    public int getIconWidth() {
        return largura;
    }

    @Override
    public int getIconHeight() {
        return altura;
    }

    @Override
    public void paintIcon(Component componente, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x + 0.5, y + 0.5);
        Path2D escudo = forma(largura - 1, altura - 1);
        g2.setColor(cor);
        g2.fill(escudo);
        g2.setColor(cor.darker());
        g2.setStroke(new BasicStroke(1f));
        g2.draw(escudo);
        g2.dispose();
    }

    /* Contorno de um escudo: topo reto, laterais retas e base em ponta. */
    static Path2D forma(float largura, float altura) {
        Path2D.Float caminho = new Path2D.Float();
        caminho.moveTo(0, 0);
        caminho.lineTo(largura, 0);
        caminho.lineTo(largura, altura * 0.5f);
        caminho.quadTo(largura, altura * 0.86f, largura / 2f, altura);
        caminho.quadTo(0, altura * 0.86f, 0, altura * 0.5f);
        caminho.closePath();
        return caminho;
    }
}
