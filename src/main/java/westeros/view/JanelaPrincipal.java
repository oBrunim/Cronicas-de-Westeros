package westeros.view;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import westeros.service.Servicos;

/* Janela principal da aplicação: menu, confirmação ao sair e o {@link PainelPrincipal}. */
public final class JanelaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient Servicos servicos;
    private final PainelPrincipal painel;

    public JanelaPrincipal(Servicos servicos) {
        super("Crônicas de Westeros");
        this.servicos = servicos;
        this.painel = new PainelPrincipal(servicos);

        setIconImage(Tema.icone());
        setContentPane(painel);
        setJMenuBar(criarMenu());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                sair();
            }
        });
        Dimension tela = Toolkit.getDefaultToolkit().getScreenSize();
        setMinimumSize(new Dimension(Math.min(1040, tela.width - 40), Math.min(660, tela.height - 90)));
        setSize(Math.min(1360, tela.width - 40), Math.min(800, tela.height - 90));
        setLocationRelativeTo(null);
    }

    private JMenuBar criarMenu() {
        JMenuItem restaurar = new JMenuItem("Restaurar dados de demonstração");
        restaurar.addActionListener(e -> restaurarDemonstracao());
        JMenuItem limpar = new JMenuItem("Limpar todos os dados");
        limpar.addActionListener(e -> limparDados());
        JMenuItem sair = new JMenuItem("Sair");
        sair.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, KeyEvent.CTRL_DOWN_MASK));
        sair.addActionListener(e -> sair());
        JMenu arquivo = new JMenu("Arquivo");
        arquivo.add(restaurar);
        arquivo.add(limpar);
        arquivo.addSeparator();
        arquivo.add(sair);

        JMenuItem sobre = new JMenuItem("Sobre");
        sobre.addActionListener(e -> mostrarSobre());
        JMenu ajuda = new JMenu("Ajuda");
        ajuda.add(sobre);

        JMenuBar barra = new JMenuBar();
        barra.add(arquivo);
        barra.add(ajuda);
        return barra;
    }

    private void restaurarDemonstracao() {
        if (Mensagens.confirmar(this, "Restaurar dados de demonstração",
                "Todos os registros atuais serão substituídos pelos dados de demonstração.", "Restaurar")) {
            servicos.restaurarDadosDeDemonstracao();
            painel.atualizarTudo();
        }
    }

    private void limparDados() {
        if (Mensagens.confirmar(this, "Limpar todos os dados",
                "Casas, personagens e unidades militares serão apagados.", "Limpar tudo")) {
            servicos.limparDados();
            painel.atualizarTudo();
        }
    }

    private void sair() {
        if (Mensagens.confirmar(this, "Sair do programa",
                "Os dados ficam apenas na memória e serão descartados. Deseja sair?", "Sair")) {
            dispose();
            System.exit(0);
        }
    }

    private void mostrarSobre() {
        JOptionPane.showMessageDialog(this,
                "Crônicas de Westeros 1.0\n"
                + "Projeto acadêmico de Programação I, em Java com Swing.\n\n"
                + "As Crônicas de Gelo e Fogo pertencem a George R. R. Martin.\n"
                + "Este projeto não é oficial e não tem fins comerciais.",
                "Sobre", JOptionPane.INFORMATION_MESSAGE);
    }
}
