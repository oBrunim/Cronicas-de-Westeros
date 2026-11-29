package westeros.view;

import java.util.ArrayList;
import java.util.List;
import westeros.exception.RegraDeNegocioException;
import westeros.model.Casa;
import westeros.model.Funcao;
import westeros.model.Personagem;
import westeros.service.Servicos;

/* Gerenciamento de personagens. */
public final class PersonagensPanel extends PainelCrud<Personagem> {

    private static final long serialVersionUID = 1L;

    private final transient Servicos servicos;
    private final FiltroCasas filtroCasa = new FiltroCasas(true, this::atualizar);
    private final BotaoTema botaoAssociar = new BotaoTema("Associar à casa", BotaoTema.Estilo.SECUNDARIO);

    public PersonagensPanel(Servicos servicos, Runnable aoAlterar) {
        super("Personagens",
                "Pesquise por nome ou filtre por casa. Clique duas vezes para editar.",
                "Novo personagem", "Personagem", false, aoAlterar);
        this.servicos = servicos;

        modelo.colunaFixa("ID", Integer.class, 64, Personagem::getId)
                .coluna("Nome", String.class, 190, Personagem::getNome)
                .coluna("Título", String.class, 270, Personagem::getTitulo)
                .coluna("Função", Funcao.class, 140, Personagem::getFuncao)
                .coluna("Casa", Casa.class, 140, Personagem::getCasa);

        adicionarFiltro(filtroCasa);
        adicionarAcao(botaoAssociar);
        botaoAssociar.addActionListener(e -> associarSelecionado());
        iniciar();
    }

    @Override
    public void atualizar() {
        filtroCasa.recarregar(servicos.casas().listarPorNome());
        super.atualizar();
    }

    @Override
    protected List<Personagem> listarItens(String termo) {
        List<Personagem> lista = new ArrayList<>(servicos.personagens().pesquisarPorNome(termo));
        Casa casa = filtroCasa.casaEscolhida();
        if (filtroCasa.filtraSemCasa()) {
            lista.removeIf(Personagem::possuiCasa);
        } else if (casa != null) {
            lista.removeIf(personagem -> !casa.equals(personagem.getCasa()));
        }
        return lista;
    }

    @Override
    protected void atualizarEstadoDosBotoes(boolean haSelecao) {
        botaoAssociar.setEnabled(haSelecao);
    }

    @Override
    protected void aoNovo() {
        PersonagemFormulario formulario = new PersonagemFormulario(servicos.personagens(), null,
                servicos.casas().listarPorNome(), filtroCasa.casaEscolhida());
        if (formulario.exibir(this, "Novo personagem")) {
            notificarAlteracao();
            selecionar(formulario.getPersonagemSalvo());
        }
    }

    @Override
    protected void aoEditar(Personagem personagem) {
        PersonagemFormulario formulario = new PersonagemFormulario(servicos.personagens(), personagem,
                servicos.casas().listarPorNome(), null);
        if (formulario.exibir(this, "Editar personagem")) {
            notificarAlteracao();
            selecionar(formulario.getPersonagemSalvo());
        }
    }

    @Override
    protected void excluirItem(Personagem personagem) {
        servicos.personagens().excluir(personagem);
    }

    /* Associa o personagem selecionado a uma casa, ou remove a associação. */
    private void associarSelecionado() {
        Personagem personagem = itemSelecionado();
        if (personagem == null) {
            Mensagens.aviso(this, "Selecione um personagem para associar a uma casa.");
            return;
        }
        Object escolha = SeletorDeCasa.escolher(this, "Associar à casa",
                "Casa de " + personagem.getNome() + ":", servicos.casas().listarPorNome(),
                personagem.getCasa(), true);
        if (escolha == null) {
            return;
        }
        Casa casa = escolha instanceof Casa c ? c : null;
        try {
            servicos.personagens().associar(personagem, casa);
            notificarAlteracao();
            Mensagens.sucesso(this, casa == null
                    ? personagem.getNome() + " ficou sem casa."
                    : personagem.getNome() + " agora pertence à Casa " + casa.getNome() + ".");
        } catch (RegraDeNegocioException erro) {
            Mensagens.erro(this, erro.getMessage());
        }
    }
}
