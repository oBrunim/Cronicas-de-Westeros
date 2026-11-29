package westeros.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.text.JTextComponent;
import westeros.model.CorHeraldica;

/*
Identidade visual da aplicação. Pedra e ferro formam a base, o ouro marca ação e
seleção, a cor de cada casa é o único destaque colorido das telas.
*/
public final class Tema {

    // Paleta
    public static final Color FERRO = new Color(0x222A35);
    public static final Color FERRO_CLARO = new Color(0x303B4A);
    public static final Color PEDRA = new Color(0xE4E7EB);
    public static final Color PAPEL = Color.WHITE;
    public static final Color CABECALHO = new Color(0xEEF0F3);
    public static final Color ZEBRA = new Color(0xF7F8FA);
    public static final Color OURO = new Color(0xD9B35C);
    public static final Color OURO_ESCURO = new Color(0x8A6A21);
    public static final Color SELECAO = new Color(0xF1E4C3);
    public static final Color TINTA = new Color(0x1F2933);
    public static final Color TINTA_SUAVE = new Color(0x5F6B7A);
    public static final Color LINHA = new Color(0xCBD2D9);
    public static final Color PERIGO = new Color(0x9B2226);
    public static final Color ACO = new Color(0x5B6B7F);
    public static final Color TEXTO_NO_FERRO = new Color(0xE6E9ED);
    public static final Color TEXTO_SUAVE_NO_FERRO = new Color(0x9AA5B1);

    // Tipografia: sans-serif logica para o corpo, serifa para titulos e numeros
    public static final Font CORPO;
    public static final Font CORPO_NEGRITO;
    public static final Font PEQUENA;
    public static final Font TITULO;
    public static final Font SUBTITULO;
    public static final Font NUMERO;
    public static final Font MARCA;

    static {
        String serifa = escolherSerifa();
        CORPO = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
        CORPO_NEGRITO = CORPO.deriveFont(Font.BOLD);
        PEQUENA = CORPO.deriveFont(12f);
        TITULO = new Font(serifa, Font.BOLD, 26);
        SUBTITULO = new Font(serifa, Font.BOLD, 17);
        NUMERO = new Font(serifa, Font.PLAIN, 34);
        MARCA = new Font(serifa, Font.BOLD, 24);
    }

    private Tema() {
    }

    /* Instala o Look and Feel Nimbus quando existe e a fonte padrão. */
    public static void aplicar() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            // Se falhar, o Look and Feel padrão do Java continua valendo.
        }
        UIManager.put("defaultFont", CORPO);
        UIManager.put("nimbusSelectionBackground", SELECAO);
        UIManager.put("nimbusSelectedText", TINTA);
        UIManager.put("nimbusFocus", OURO_ESCURO);
    }

    public static Color corDe(CorHeraldica cor) {
        return new Color(cor.getRgb());
    }

    /* Campo de texto com a borda do tema, que ganha destaque dourado quando recebe o foco. */
    public static JTextField campoTexto(int colunas) {
        JTextField campo = new JTextField(colunas);
        estilizarCampo(campo);
        return campo;
    }

    public static void estilizarCampo(JTextComponent campo) {
        campo.setFont(CORPO);
        campo.setForeground(TINTA);
        campo.setBackground(PAPEL);
        campo.setCaretColor(TINTA);
        campo.setBorder(bordaCampo(LINHA));
        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                campo.setBorder(bordaCampo(OURO_ESCURO));
            }

            @Override
            public void focusLost(FocusEvent e) {
                campo.setBorder(bordaCampo(LINHA));
            }
        });
    }

    /*
    Área de texto somente leitura, sem fundo nem borda, que quebra linhas sozinha. O Nimbus ignora
    {@code setOpaque(false)} em componentes de texto, por isso o fundo recebe uma cor transparente.
    */
    public static JTextArea textoCorrido(Color cor) {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setBackground(new Color(0, 0, 0, 0));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(CORPO);
        area.setForeground(cor);
        area.setBorder(null);
        return area;
    }

    /* Aplica barras de rolagem planas e remove a moldura do viewport. */
    public static void estilizarRolagem(JScrollPane rolagem) {
        // O popup de JComboBox remove a barra horizontal, então ela pode ser nula.
        if (rolagem.getVerticalScrollBar() != null) {
            rolagem.getVerticalScrollBar().setUI(new BarraRolagemTema());
            rolagem.getVerticalScrollBar().setUnitIncrement(16);
        }
        if (rolagem.getHorizontalScrollBar() != null) {
            rolagem.getHorizontalScrollBar().setUI(new BarraRolagemTema());
        }
        rolagem.setViewportBorder(null);
    }

    private static Border bordaCampo(Color cor) {
        return new CompoundBorder(new LineBorder(cor, 1), new EmptyBorder(7, 10, 7, 10));
    }

    /* Ícone da aplicação: um escudo dourado sobre fundo de ferro. */
    public static Image icone() {
        BufferedImage imagem = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = imagem.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(FERRO);
        g.fillRoundRect(0, 0, 64, 64, 16, 16);
        Path2D escudo = EscudoIcon.forma(28, 38);
        g.translate(18, 13);
        g.setColor(OURO);
        g.fill(escudo);
        g.dispose();
        return imagem;
    }

    private static String escolherSerifa() {
        try {
            Set<String> instaladas = new HashSet<>(Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
            for (String familia : new String[] {"Georgia", "Palatino Linotype", "Book Antiqua", "Cambria",
                "Constantia", "Times New Roman"}) {
                if (instaladas.contains(familia)) {
                    return familia;
                }
            }
        } catch (RuntimeException | Error ex) {
            // Ambiente sem fontes configuradas: usa a serifa lógica.
        }
        return Font.SERIF;
    }
}
