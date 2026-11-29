package westeros.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.TableCellRenderer;
import westeros.exception.RegraDeNegocioException;
import westeros.model.Casa;
import westeros.model.TipoUnidade;
import westeros.model.UnidadeMilitar;
import westeros.service.Servicos;
import westeros.util.Texto;

/* Gerenciamento de exércitos (unidades militares e efetivo por casa) */
public final class ExercitosPanel extends PainelCrud<UnidadeMilitar> {

    private static final long serialVersionUID = 1L;

    private final transient Servicos servicos;
    private final FiltroCasas filtroCasa = new FiltroCasas(false, this::atualizar);
    private final BotaoTema botaoAssociar = new BotaoTema("Associar à casa", BotaoTema.Estilo.SECUNDARIO);
    private final ModeloTabela<Casa> modeloEfetivo = new ModeloTabela<>();
    private final TabelaTema tabelaEfetivo = new TabelaTema(modeloEfetivo);
    private int maiorEfetivo = 1;

    public ExercitosPanel(Servicos servicos, Runnable aoAlterar) {
        super("Exércitos",
                "Unidades militares de cada casa. O efetivo total é a soma dos soldados das unidades.",
                "Nova unidade", "Unidade militar", true, aoAlterar);
        this.servicos = servicos;

        modelo.coluna("Unidade", String.class, 230, UnidadeMilitar::getNome)
                .colunaFixa("Tipo", TipoUnidade.class, 96, UnidadeMilitar::getTipo)
                .coluna("Equipamento padrão", String.class, 230, UnidadeMilitar::getEquipamentoPadrao)
                .colunaFixa("Soldados", Integer.class, 92, UnidadeMilitar::getQuantidade)
                .coluna("Casa", Casa.class, 140, UnidadeMilitar::getCasa);

        adicionarFiltro(filtroCasa);
        adicionarAcao(botaoAssociar);
        botaoAssociar.addActionListener(e -> associarSelecionada());
        definirLateral(montarEfetivoPorCasa(), 330);
        iniciar();
    }

    /* Tabela com o total de soldados de cada casa, com uma barra proporcional. */
    private JPanel montarEfetivoPorCasa() {
        modeloEfetivo.coluna("Casa", Casa.class, 120, casa -> casa)
                .colunaFixa("Unid.", Integer.class, 64, casa -> casa.getUnidades().size())
                .colunaFixa("Soldados", Integer.class, 120, Casa::getTotalSoldados);
        tabelaEfetivo.getColumnModel().getColumn(2).setCellRenderer(new RenderizadorBarra(() -> maiorEfetivo));
        tabelaEfetivo.setMensagemVazia("Nenhuma casa cadastrada.");

        JLabel titulo = new JLabel("Efetivo por casa");
        titulo.setFont(Tema.SUBTITULO);
        titulo.setForeground(Tema.TINTA);
        titulo.setBorder(new EmptyBorder(0, 0, 8, 0));

        JScrollPane rolagem = new JScrollPane(tabelaEfetivo);
        rolagem.setBorder(new LineBorder(Tema.LINHA));
        rolagem.getViewport().setBackground(Tema.PAPEL);
        Tema.estilizarRolagem(rolagem);

        JPanel painel = new JPanel(new BorderLayout());
        painel.setOpaque(false);
        painel.add(titulo, BorderLayout.NORTH);
        painel.add(rolagem, BorderLayout.CENTER);
        return painel;
    }

    @Override
    public void atualizar() {
        filtroCasa.recarregar(servicos.casas().listarPorNome());
        List<Casa> porEfetivo = servicos.casas().listarPorEfetivo();
        maiorEfetivo = porEfetivo.stream().mapToInt(Casa::getTotalSoldados).max().orElse(1);
        modeloEfetivo.definir(porEfetivo);
        super.atualizar();
    }

    @Override
    protected List<UnidadeMilitar> listarItens(String termo) {
        List<UnidadeMilitar> lista = new ArrayList<>(servicos.unidades().pesquisarPorNome(termo));
        Casa casa = filtroCasa.casaEscolhida();
        if (casa != null) {
            lista.removeIf(unidade -> !casa.equals(unidade.getCasa()));
        }
        return lista;
    }

    @Override
    protected String textoRodape(List<UnidadeMilitar> itens) {
        int soldados = itens.stream().mapToInt(UnidadeMilitar::getQuantidade).sum();
        return Texto.plural(itens.size(), "unidade", "unidades") + " listadas, somando "
                + Texto.plural(soldados, "soldado", "soldados");
    }

    @Override
    protected void atualizarEstadoDosBotoes(boolean haSelecao) {
        botaoAssociar.setEnabled(haSelecao);
    }

    @Override
    protected void aoNovo() {
        List<Casa> casas = servicos.casas().listarPorNome();
        if (casas.isEmpty()) {
            Mensagens.aviso(this, "Cadastre uma casa antes de criar unidades militares: toda unidade pertence a uma casa.");
            return;
        }
        UnidadeFormulario formulario = new UnidadeFormulario(servicos.unidades(), null, casas,
                filtroCasa.casaEscolhida());
        if (formulario.exibir(this, "Nova unidade militar")) {
            notificarAlteracao();
            selecionar(formulario.getUnidadeSalva());
        }
    }

    @Override
    protected void aoEditar(UnidadeMilitar unidade) {
        UnidadeFormulario formulario = new UnidadeFormulario(servicos.unidades(), unidade,
                servicos.casas().listarPorNome(), null);
        if (formulario.exibir(this, "Editar unidade militar")) {
            notificarAlteracao();
            selecionar(formulario.getUnidadeSalva());
        }
    }

    @Override
    protected void excluirItem(UnidadeMilitar unidade) {
        servicos.unidades().excluir(unidade);
    }

    /* Transfere a unidade selecionada para outra casa. */
    private void associarSelecionada() {
        UnidadeMilitar unidade = itemSelecionado();
        if (unidade == null) {
            Mensagens.aviso(this, "Selecione uma unidade para associar a uma casa.");
            return;
        }
        Object escolha = SeletorDeCasa.escolher(this, "Associar à casa",
                "Casa de " + unidade.getNome() + ":", servicos.casas().listarPorNome(), unidade.getCasa(), false);
        if (!(escolha instanceof Casa casa)) {
            return;
        }
        try {
            servicos.unidades().associar(unidade, casa);
            notificarAlteracao();
            Mensagens.sucesso(this, unidade.getNome() + " agora pertence à Casa " + casa.getNome() + ".");
        } catch (RegraDeNegocioException erro) {
            Mensagens.erro(this, erro.getMessage());
        }
    }

    /* Número à direita sobre uma barra dourada proporcional ao maior efetivo. */
    private static final class RenderizadorBarra extends JLabel implements TableCellRenderer {

        private static final long serialVersionUID = 1L;

        private final IntSupplier maximo;
        private int valor;

        RenderizadorBarra(IntSupplier maximo) {
            this.maximo = maximo;
            setOpaque(false);
            setHorizontalAlignment(SwingConstants.RIGHT);
            setFont(Tema.CORPO);
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object conteudo, boolean selecionada,
                boolean foco, int linha, int coluna) {
            valor = conteudo instanceof Number numero ? numero.intValue() : 0;
            setText(Texto.formatarNumero(valor));
            setForeground(Tema.TINTA);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());
            int largura = (int) Math.round((getWidth() - 4.0) * valor / Math.max(1, maximo.getAsInt()));
            if (largura > 0) {
                g2.setColor(new Color(Tema.OURO.getRed(), Tema.OURO.getGreen(), Tema.OURO.getBlue(), 120));
                g2.fillRoundRect(0, 6, largura, getHeight() - 12, 4, 4);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
