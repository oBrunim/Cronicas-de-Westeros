package westeros.service;

import java.util.ArrayList;
import java.util.List;
import westeros.exception.RegraDeNegocioException;
import westeros.model.Casa;
import westeros.model.Funcao;
import westeros.model.Personagem;
import westeros.repository.Repositorio;

/* Regras de negócio dos personagens. */
public class PersonagemService {

    private final Repositorio<Personagem> repositorio;
    private final Repositorio<Casa> casas;

    public PersonagemService(Repositorio<Personagem> repositorio, Repositorio<Casa> casas) {
        this.repositorio = repositorio;
        this.casas = casas;
    }

    /* A casa é opcional, o identificador é gerado pelo repositório. */
    public Personagem cadastrar(String nome, String titulo, Funcao funcao, Casa casa) {
        exigirCasaCadastradaSeInformada(casa);
        Personagem personagem = new Personagem(repositorio.proximoId(), nome, titulo, funcao);
        repositorio.adicionar(personagem);
        personagem.setCasa(casa);
        return personagem;
    }

    public void atualizar(Personagem personagem, String nome, String titulo, Funcao funcao, Casa casa) {
        exigirCadastrado(personagem);
        exigirCasaCadastradaSeInformada(casa);
        personagem.atualizarDados(nome, titulo, funcao);
        personagem.setCasa(casa);
    }

    /* Associa o personagem a uma casa, ou remove a associação quando {@code casa} é nula. */
    public void associar(Personagem personagem, Casa casa) {
        exigirCadastrado(personagem);
        exigirCasaCadastradaSeInformada(casa);
        personagem.setCasa(casa);
    }

    public void excluir(Personagem personagem) {
        exigirCadastrado(personagem);
        personagem.setCasa(null);
        repositorio.remover(personagem);
    }

    public List<Personagem> listar() {
        return repositorio.listarTodos();
    }

    public List<Personagem> pesquisarPorNome(String termo) {
        return repositorio.buscarPorNome(termo);
    }

    /* Personagens de uma casa; com {@code casa} nula, os que não têm casa. */
    public List<Personagem> listarPorCasa(Casa casa) {
        List<Personagem> resultado = new ArrayList<>();
        for (Personagem personagem : repositorio.listarTodos()) {
            if (casa == null ? !personagem.possuiCasa() : casa.equals(personagem.getCasa())) {
                resultado.add(personagem);
            }
        }
        return resultado;
    }

    private void exigirCadastrado(Personagem personagem) {
        if (personagem == null || !repositorio.contem(personagem)) {
            throw new RegraDeNegocioException("O personagem informado não está cadastrado.");
        }
    }

    private void exigirCasaCadastradaSeInformada(Casa casa) {
        if (casa != null && !casas.contem(casa)) {
            throw new RegraDeNegocioException("A casa informada não está cadastrada.");
        }
    }
}
