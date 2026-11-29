package westeros.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import westeros.exception.RegraDeNegocioException;
import westeros.model.Entidade;
import westeros.util.Texto;

/*
Tela de listagem com busca, tabela e os botões Novo, Editar e Excluir. As telas de casas,
personagens e exércitos só informam o que muda (colunas, formulário e serviço).
*/
public abstract class PainelCrud<T extends Entidade> extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    protected final ModeloTabela<T> modelo = new ModeloTabela<>();
    protected final TabelaTema tabela = new TabelaTema(modelo);
    protected final CampoBusca campoBusca = new CampoBusca("Pesquisar por nome", 22);
    protected final BotaoTema botaoNovo;
    protected final BotaoTema botaoEditar = new BotaoTema("Editar", BotaoTema.Estilo.SECUNDARIO);
    protected final BotaoTema botaoExcluir = new BotaoTema("Excluir", BotaoTema.Estilo.PERIGO);

    private final JPanel areaFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private final JPanel areaAcoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
    private final JPanel conteudo = new JPanel(new BorderLayout(14, 0));
    private final JScrollPane rolagem = new JScrollPane(tabela);
    private final JLabel rodape = new JLabel(" ");
    private final String substantivo;
    private final boolean feminino;
    private final Runnable aoAlterar;

    /*
    @param substantivo nome do registro nas mensagens (Casa, Personagem, etc)
    @param feminino define a concordância de excluída ou excluído
    @param aoAlterar executado após qualquer alteração, para atualizar as demais telas
    */
    protected PainelCrud(String titulo, String dica, String rotuloNovo, String substantivo, boolean feminino,
            Runnable aoAlterar) {
        super(new BorderLayout(0, 16));
        this.substantivo = substantivo;
        this.feminino = feminino;
        this.aoAlterar = aoAlterar;
        this.botaoNovo = new BotaoTema(rotuloNovo, BotaoTema.Estilo.PRIMARIO);

        setBackground(Tema.PEDRA);
        setBorder(new EmptyBorder(24, 28, 20, 28));

        JLabel rotuloTitulo = new JLabel(titulo);
        rotuloTitulo.setFont(Tema.TITULO);
        rotuloTitulo.setForeground(Tema.TINTA);
        JLabel rotuloDica = new JLabel(dica);
        rotuloDica.setFont(Tema.CORPO);
        rotuloDica.setForeground(Tema.TINTA_SUAVE);
        JPanel cabecalho = new JPanel(new BorderLayout(0, 4));
        cabecalho.setOpaque(false);
        cabecalho.add(rotuloTitulo, BorderLayout.NORTH);
        cabecalho.add(rotuloDica, BorderLayout.CENTER);

        areaFiltros.setOpaque(false);
        areaFiltros.add(campoBusca);
        areaAcoes.setOpaque(false);
        areaAcoes.add(botaoExcluir);
        areaAcoes.add(Box.createHorizontalStrut(8));
        areaAcoes.add(botaoEditar);
        areaAcoes.add(Box.createHorizontalStrut(8));
        areaAcoes.add(botaoNovo);
        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.add(areaFiltros, BorderLayout.WEST);
        barra.add(areaAcoes, BorderLayout.EAST);

        rolagem.setBorder(new LineBorder(Tema.LINHA));
        rolagem.getViewport().setBackground(Tema.PAPEL);
        Tema.estilizarRolagem(rolagem);
        conteudo.setOpaque(false);
        conteudo.add(rolagem, BorderLayout.CENTER);

        rodape.setFont(Tema.PEQUENA);
        rodape.setForeground(Tema.TINTA_SUAVE);

        JPanel centro = new JPanel(new BorderLayout(0, 12));
        centro.setOpaque(false);
        centro.add(barra, BorderLayout.NORTH);
        centro.add(conteudo, BorderLayout.CENTER);
        centro.add(rodape, BorderLayout.SOUTH);

        add(cabecalho, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);

        tabela.setMensagemVazia("Nenhum registro encontrado.\nAjuste a pesquisa ou use “" + rotuloNovo + "”.");
        configurarEventos();
 
        botaoEditar.setEnabled(false);
        botaoExcluir.setEnabled(false);
    }

    // ---------- pontos de extensão ----------

    /* Registros a exibir, filtrados pelo termo de busca e pelos filtros da subclasse. */
    protected abstract List<T> listarItens(String termoDeBusca);

    protected abstract void aoNovo();

    protected abstract void aoEditar(T item);

    /* Remove o registro. Deve lançar {@link RegraDeNegocioException} se a regra não permitir. */
    protected abstract void excluirItem(T item);

    /* Verificação feita antes de pedir a confirmação de exclusão. */
    protected void validarExclusao(T item) {
    }

    protected String textoRodape(List<T> itens) {
        return Texto.plural(itens.size(), "registro", "registros");
    }

    /* Gancho para habilitar ou desabilitar botões extras conforme haja um item selecionado. */
    protected void atualizarEstadoDosBotoes(boolean haSelecao) {
    }

    // ---------- API para as subclasses ----------

    /* Deve ser chamado no fim do construtor da subclasse, quando todos os campos já existem. */
    protected final void iniciar() {
        atualizar();
    }

    protected final void adicionarFiltro(JComponent componente) {
        areaFiltros.add(Box.createHorizontalStrut(10));
        areaFiltros.add(componente);
    }

    protected final void adicionarAcao(JComponent componente) {
        areaAcoes.add(componente, 0);
        areaAcoes.add(Box.createHorizontalStrut(8), 1);
    }

    /* Coloca um painel de apoio à direita da tabela. */
    protected final void definirLateral(JComponent lateral, int largura) {
        lateral.setPreferredSize(new Dimension(largura, 100));
        conteudo.add(lateral, BorderLayout.EAST);
        conteudo.revalidate();
    }

    protected final void notificarAlteracao() {
        aoAlterar.run();
    }

    protected final Window janela() {
        return SwingUtilities.getWindowAncestor(this);
    }

    /* O registro selecionado na tabela, ou {@code null}. */
    public T itemSelecionado() {
        int linha = tabela.linhaDoModeloSelecionada();
        return linha < 0 ? null : modelo.itemEm(linha);
    }

    protected final void selecionar(T item) {
        if (item == null) {
            return;
        }
        int linhaModelo = modelo.indiceDe(item);
        if (linhaModelo < 0) {
            return;
        }
        int linhaVisao = tabela.convertRowIndexToView(linhaModelo);
        if (linhaVisao < 0) {
            return;
        }
        tabela.setRowSelectionInterval(linhaVisao, linhaVisao);
        tabela.scrollRectToVisible(tabela.getCellRect(linhaVisao, 0, true));
    }

    @Override
    public void atualizar() {
        T anterior = itemSelecionado();
        List<T> itens = listarItens(campoBusca.getText());
        modelo.definir(itens);
        selecionar(anterior);
        rodape.setText(textoRodape(itens));
        atualizarBotoes();
    }

    // ---------- internos ----------

    private void configurarEventos() {
        botaoNovo.addActionListener(e -> aoNovo());
        botaoEditar.addActionListener(e -> editarSelecionado());
        botaoExcluir.addActionListener(e -> excluirSelecionado());

        campoBusca.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                atualizar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                atualizar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                atualizar();
            }
        });
        campoBusca.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "limpar");
        campoBusca.getActionMap().put("limpar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                campoBusca.setText("");
            }
        });

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                atualizarBotoes();
            }
        });
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabela.rowAtPoint(e.getPoint()) >= 0) {
                    editarSelecionado();
                }
            }
        });
        tabela.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "editar");
        tabela.getActionMap().put("editar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editarSelecionado();
            }
        });
        tabela.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "excluir");
        tabela.getActionMap().put("excluir", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                excluirSelecionado();
            }
        });
    }

    private void atualizarBotoes() {
        boolean haSelecao = tabela.getSelectedRow() >= 0;
        botaoEditar.setEnabled(haSelecao);
        botaoExcluir.setEnabled(haSelecao);
        atualizarEstadoDosBotoes(haSelecao);
    }

    private void editarSelecionado() {
        T item = itemSelecionado();
        if (item == null) {
            Mensagens.aviso(this, "Selecione um registro na tabela para editar.");
            return;
        }
        aoEditar(item);
    }

    private void excluirSelecionado() {
        T item = itemSelecionado();
        if (item == null) {
            Mensagens.aviso(this, "Selecione um registro na tabela para excluir.");
            return;
        }
        try {
            validarExclusao(item);
        } catch (RegraDeNegocioException erro) {
            Mensagens.erro(this, erro.getMessage());
            return;
        }
        if (!Mensagens.confirmarExclusao(this, item.getDescricaoResumida())) {
            return;
        }
        try {
            excluirItem(item);
            notificarAlteracao();
            Mensagens.sucesso(this, substantivo + (feminino ? " excluída" : " excluído") + " com sucesso.");
        } catch (RegraDeNegocioException erro) {
            Mensagens.erro(this, erro.getMessage());
        }
    }
}
