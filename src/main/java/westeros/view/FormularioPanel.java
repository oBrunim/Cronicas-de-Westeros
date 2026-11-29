package westeros.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;
import westeros.exception.RegraDeNegocioException;

/*
Base dos formulários de cadastro e edição. Cuida do layout, dos campos obrigatórios,
dos botões e do tratamento de erros. Cada subclasse monta os seus campos e
implementa {@link #salvar()}.
*/
public abstract class FormularioPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private record Obrigatorio(String rotulo, JComponent campo) {
    }

    private final JPanel areaCampos = new JPanel(new GridBagLayout());
    private final List<Obrigatorio> obrigatorios = new ArrayList<>();
    private final BotaoTema botaoSalvar = new BotaoTema("Salvar", BotaoTema.Estilo.PRIMARIO);
    private final BotaoTema botaoCancelar = new BotaoTema("Cancelar", BotaoTema.Estilo.SECUNDARIO);
    private int linha = 0;
    private boolean salvo = false;
    private Runnable aoFechar = () -> { };
    private JComponent focoInicial;

    protected FormularioPanel(String titulo, String instrucao) {
        super(new BorderLayout());
        setBackground(Tema.PAPEL);

        JLabel rotuloTitulo = new JLabel(titulo);
        rotuloTitulo.setFont(Tema.SUBTITULO);
        rotuloTitulo.setForeground(Tema.TINTA);
        JLabel rotuloInstrucao = new JLabel(instrucao);
        rotuloInstrucao.setFont(Tema.PEQUENA);
        rotuloInstrucao.setForeground(Tema.TINTA_SUAVE);
        JPanel cabecalho = new JPanel(new BorderLayout(0, 4));
        cabecalho.setBackground(Tema.PAPEL);
        cabecalho.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.LINHA), new EmptyBorder(18, 24, 14, 24)));
        cabecalho.add(rotuloTitulo, BorderLayout.NORTH);
        cabecalho.add(rotuloInstrucao, BorderLayout.CENTER);

        areaCampos.setBackground(Tema.PAPEL);
        areaCampos.setBorder(new EmptyBorder(14, 24, 14, 24));

        JLabel legenda = new JLabel("* Campo obrigatório");
        legenda.setFont(Tema.PEQUENA);
        legenda.setForeground(Tema.TINTA_SUAVE);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        botoes.add(botaoCancelar);
        botoes.add(botaoSalvar);
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBackground(Tema.ZEBRA);
        rodape.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.LINHA), new EmptyBorder(12, 24, 12, 16)));
        rodape.add(legenda, BorderLayout.WEST);
        rodape.add(botoes, BorderLayout.EAST);

        add(cabecalho, BorderLayout.NORTH);
        add(areaCampos, BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);

        botaoSalvar.addActionListener(e -> acaoSalvar());
        botaoCancelar.addActionListener(e -> aoFechar.run());
    }

    /*
    Grava os dados chamando o serviço e devolve a mensagem de sucesso.
    Deve lançar {@link RegraDeNegocioException} quando algo violar uma regra.
    */
    protected abstract String salvar();

    protected final void adicionarCampo(String rotulo, JComponent campo, boolean obrigatorio) {
        JLabel legenda = new JLabel(obrigatorio ? rotulo + " *" : rotulo);
        legenda.setFont(Tema.CORPO);
        legenda.setForeground(Tema.TINTA);

        GridBagConstraints restricaoRotulo = new GridBagConstraints();
        restricaoRotulo.gridx = 0;
        restricaoRotulo.gridy = linha;
        restricaoRotulo.anchor = GridBagConstraints.WEST;
        restricaoRotulo.insets = new Insets(7, 0, 7, 18);
        areaCampos.add(legenda, restricaoRotulo);

        GridBagConstraints restricaoCampo = new GridBagConstraints();
        restricaoCampo.gridx = 1;
        restricaoCampo.gridy = linha;
        restricaoCampo.weightx = 1;
        restricaoCampo.fill = GridBagConstraints.HORIZONTAL;
        restricaoCampo.insets = new Insets(7, 0, 7, 0);
        campo.setPreferredSize(new Dimension(300, 36));
        areaCampos.add(campo, restricaoCampo);

        if (obrigatorio) {
            obrigatorios.add(new Obrigatorio(rotulo, campo));
        }
        if (focoInicial == null && campo.isEnabled()) {
            focoInicial = campo;
        }
        linha++;
    }

    /* Linha informativa (somente leitura), como o identificador de um registro já existente. */
    protected final void adicionarInformacao(String rotulo, String valor) {
        JLabel texto = new JLabel(valor);
        texto.setFont(Tema.CORPO_NEGRITO);
        texto.setForeground(Tema.TINTA_SUAVE);
        adicionarCampo(rotulo, texto, false);
    }

    /* Abre o formulário em uma janela modal. Devolve true se os dados foram salvos. */
    public final boolean exibir(Component pai, String tituloDaJanela) {
        Window dono = pai == null ? null : SwingUtilities.getWindowAncestor(pai);
        JDialog dialogo = new JDialog(dono, tituloDaJanela, Dialog.ModalityType.APPLICATION_MODAL);
        aoFechar = dialogo::dispose;
        Dimension tamanho = getPreferredSize();
        setPreferredSize(new Dimension(Math.max(tamanho.width, 540), tamanho.height));
        dialogo.setContentPane(this);
        dialogo.getRootPane().setDefaultButton(botaoSalvar);
        dialogo.getRootPane().registerKeyboardAction(e -> dialogo.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialogo.setResizable(false);
        dialogo.pack();
        dialogo.setLocationRelativeTo(dono);
        dialogo.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                if (focoInicial != null) {
                    focoInicial.requestFocusInWindow();
                }
            }
        });
        dialogo.setVisible(true);
        return salvo;
    }

    /* Nomes dos campos obrigatórios que continuam vazios. */
    final List<String> camposObrigatoriosVazios() {
        List<String> faltando = new ArrayList<>();
        for (Obrigatorio item : obrigatorios) {
            if (estaVazio(item.campo())) {
                faltando.add(item.rotulo());
            }
        }
        return faltando;
    }

    private void acaoSalvar() {
        for (Obrigatorio item : obrigatorios) {
            if (estaVazio(item.campo())) {
                List<String> faltando = camposObrigatoriosVazios();
                Mensagens.aviso(this, "Preencha os campos obrigatórios: " + String.join(", ", faltando) + ".");
                item.campo().requestFocusInWindow();
                return;
            }
        }
        try {
            String mensagem = salvar();
            salvo = true;
            Mensagens.sucesso(this, mensagem);
            aoFechar.run();
        } catch (RegraDeNegocioException erro) {
            Mensagens.erro(this, erro.getMessage());
        }
    }

    private static boolean estaVazio(JComponent campo) {
        if (campo instanceof JTextComponent texto) {
            return texto.getText().isBlank();
        }
        if (campo instanceof JComboBox<?> combo) {
            if (combo.isEditable()) {
                Object item = combo.getEditor().getItem();
                return item == null || item.toString().isBlank();
            }
            return combo.getSelectedItem() == null;
        }
        return false;
    }
}
