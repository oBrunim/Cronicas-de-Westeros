package westeros.service;

import westeros.model.Casa;
import westeros.model.Personagem;
import westeros.model.UnidadeMilitar;
import westeros.repository.RepositorioEmMemoria;

/*
Raiz de composição: cria os repositórios em memória e os serviços que os usam.
A interface recebe uma instância desta classe e nunca toca nos repositórios.
*/
public final class Servicos {

    private final RepositorioEmMemoria<Casa> repositorioCasas = new RepositorioEmMemoria<>();
    private final RepositorioEmMemoria<Personagem> repositorioPersonagens = new RepositorioEmMemoria<>();
    private final RepositorioEmMemoria<UnidadeMilitar> repositorioUnidades = new RepositorioEmMemoria<>();

    private final CasaService casas = new CasaService(repositorioCasas);
    private final PersonagemService personagens = new PersonagemService(repositorioPersonagens, repositorioCasas);
    private final UnidadeMilitarService unidades = new UnidadeMilitarService(repositorioUnidades, repositorioCasas);
    private final PainelService painel = new PainelService(repositorioCasas, repositorioPersonagens,
            repositorioUnidades);

    public CasaService casas() {
        return casas;
    }

    public PersonagemService personagens() {
        return personagens;
    }

    public UnidadeMilitarService unidades() {
        return unidades;
    }

    public PainelService painel() {
        return painel;
    }

    public void carregarDadosDeDemonstracao() {
        DadosDemonstracao.carregar(casas, personagens, unidades);
    }

    /** Descarta todos os registros e reinicia a numeração. */
    public void limparDados() {
        repositorioUnidades.limpar();
        repositorioPersonagens.limpar();
        repositorioCasas.limpar();
    }

    public void restaurarDadosDeDemonstracao() {
        limparDados();
        carregarDadosDeDemonstracao();
    }
}
