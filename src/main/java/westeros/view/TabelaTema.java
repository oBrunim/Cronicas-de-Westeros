package westeros.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.List;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import westeros.model.Casa;
import westeros.util.Texto;

/* Tabela com o visual do tema. */
public class TabelaTema extends JTable {

    private static final long serialVersionUID = 1L;

    private String mensagemVazia = "";

    public TabelaTema(ModeloTabela<?> modelo) {
        super(modelo);
        setRowHeight(32);
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setFillsViewportHeight(true);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setAutoCreateRowSorter(true);
        setFont(Tema.CORPO);
        setForeground(Tema.TINTA);
        setBackground(Tema.PAPEL);
        setSelectionBackground(Tema.SELECAO);
        setSelectionForeground(Tema.TINTA);
        setDefaultRenderer(Casa.class, new RenderizadorCasa());
        setDefaultRenderer(Integer.class, new RenderizadorNumero());

        JTableHeader cabecalho = getTableHeader();
        cabecalho.setReorderingAllowed(false);
        cabecalho.setDefaultRenderer(new RenderizadorCabecalho());
        cabecalho.setPreferredSize(new Dimension(0, 36));
    }

    /* Texto mostrado no centro da tabela quando não há registros. */
    public void setMensagemVazia(String mensagem) {
        this.mensagemVazia = mensagem;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getRowCount() == 0 && !mensagemVazia.isEmpty()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(Tema.CORPO);
            g2.setColor(Tema.TINTA_SUAVE);
            FontMetrics medidas = g2.getFontMetrics();
            String[] linhas = mensagemVazia.split("\n");
            int y = (getHeight() - medidas.getHeight() * linhas.length) / 2 + medidas.getAscent();
            for (String linha : linhas) {
                g2.drawString(linha, (getWidth() - medidas.stringWidth(linha)) / 2, y);
                y += medidas.getHeight();
            }
            g2.dispose();
        }
    }

    @Override
    public void createDefaultColumnsFromModel() {
        super.createDefaultColumnsFromModel();
        if (getModel() instanceof ModeloTabela<?> modelo) {
            for (int i = 0; i < getColumnModel().getColumnCount(); i++) {
                int largura = modelo.larguraDaColuna(i);
                TableColumn coluna = getColumnModel().getColumn(i);
                if (largura > 0) {
                    coluna.setPreferredWidth(largura);
                }
                if (largura > 0 && modelo.colunaEhFixa(i)) {
                    coluna.setMinWidth(largura);
                    coluna.setMaxWidth(largura);
                }
            }
        }
    }

    @Override
    public Component prepareRenderer(TableCellRenderer renderizador, int linha, int coluna) {
        Component celula = super.prepareRenderer(renderizador, linha, coluna);
        celula.setBackground(isRowSelected(linha) ? getSelectionBackground()
                : (linha % 2 == 0 ? Tema.PAPEL : Tema.ZEBRA));
        if (celula instanceof JLabel rotulo) {
            rotulo.setBorder(new EmptyBorder(0, 10, 0, 10));
            // Quando o texto não cabe na célula, o conteúdo completo aparece em uma dica.
            boolean cortado = rotulo.getPreferredSize().width > getCellRect(linha, coluna, false).width;
            rotulo.setToolTipText(cortado && !rotulo.getText().isEmpty() ? rotulo.getText() : null);
        }
        return celula;
    }

    /* Linha selecionada da tabela convertida para o índice do modelo, ou -1. */
    public int linhaDoModeloSelecionada() {
        int linha = getSelectedRow();
        return linha < 0 ? -1 : convertRowIndexToModel(linha);
    }

    // ---------- renderizadores ----------

    /* Mostra o escudo e o nome da casa. Células vazias aparecem como Sem casa. */
    private static class RenderizadorCasa extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionada,
                boolean foco, int linha, int coluna) {
            super.getTableCellRendererComponent(tabela, null, selecionada, foco, linha, coluna);
            setIconTextGap(8);
            if (valor instanceof Casa casa) {
                setText(casa.getNome());
                setIcon(new EscudoIcon(Tema.corDe(casa.getCor())));
                setForeground(Tema.TINTA);
            } else {
                setText("Sem casa");
                setIcon(null);
                setForeground(Tema.TINTA_SUAVE);
            }
            return this;
        }
    }

    /* Números inteiros alinhados à direita e com separador de milhar. */
    private static class RenderizadorNumero extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        RenderizadorNumero() {
            setHorizontalAlignment(SwingConstants.RIGHT);
        }

        @Override
        protected void setValue(Object valor) {
            setText(valor instanceof Number numero ? Texto.formatarNumero(numero.longValue()) : "");
        }
    }

    /* Cabeçalho discreto, com uma seta indicando a coluna ordenada. */
    private static class RenderizadorCabecalho extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionada,
                boolean foco, int linha, int coluna) {
            super.getTableCellRendererComponent(tabela, valor, false, false, linha, coluna);
            setOpaque(true);
            setBackground(Tema.CABECALHO);
            setForeground(Tema.TINTA);
            setFont(Tema.CORPO_NEGRITO);
            setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, Tema.LINHA), new EmptyBorder(0, 10, 0, 10)));

            int colunaModelo = tabela.convertColumnIndexToModel(coluna);
            Class<?> tipo = tabela.getModel().getColumnClass(colunaModelo);
            boolean numerica = Number.class.isAssignableFrom(tipo);
            setHorizontalAlignment(numerica ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setHorizontalTextPosition(numerica ? SwingConstants.LEADING : SwingConstants.TRAILING);
            setIconTextGap(6);
            setIcon(setaDaColuna(tabela, colunaModelo));
            return this;
        }

        private static Icon setaDaColuna(JTable tabela, int colunaModelo) {
            RowSorter<?> ordenador = tabela.getRowSorter();
            if (ordenador == null) {
                return null;
            }
            List<? extends RowSorter.SortKey> chaves = ordenador.getSortKeys();
            if (chaves.isEmpty() || chaves.get(0).getColumn() != colunaModelo
                    || chaves.get(0).getSortOrder() == SortOrder.UNSORTED) {
                return null;
            }
            return new SetaOrdenacao(chaves.get(0).getSortOrder() == SortOrder.ASCENDING);
        }
    }

    private static class SetaOrdenacao implements Icon {

        private final boolean crescente;

        SetaOrdenacao(boolean crescente) {
            this.crescente = crescente;
        }

        @Override
        public int getIconWidth() {
            return 9;
        }

        @Override
        public int getIconHeight() {
            return 6;
        }

        @Override
        public void paintIcon(Component componente, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Path2D.Float triangulo = new Path2D.Float();
            if (crescente) {
                triangulo.moveTo(x, y + 6);
                triangulo.lineTo(x + 9, y + 6);
                triangulo.lineTo(x + 4.5f, y);
            } else {
                triangulo.moveTo(x, y);
                triangulo.lineTo(x + 9, y);
                triangulo.lineTo(x + 4.5f, y + 6);
            }
            triangulo.closePath();
            g2.setColor(Color.DARK_GRAY);
            g2.fill(triangulo);
            g2.dispose();
        }
    }
}
