package westeros.service;

import java.util.ArrayList;
import java.util.List;
import westeros.exception.RegraDeNegocioException;
import westeros.exception.ValidacaoException;
import westeros.model.Casa;
import westeros.model.TipoUnidade;
import westeros.model.UnidadeMilitar;
import westeros.repository.Repositorio;
import westeros.util.Validador;

/* Regras de negócio das unidades militares. */
public class UnidadeMilitarService {

    private static final String MSG_TIPO = "O campo \"Tipo\" é obrigatório.";

    private final Repositorio<UnidadeMilitar> repositorio;
    private final Repositorio<Casa> casas;

    public UnidadeMilitarService(Repositorio<UnidadeMilitar> repositorio, Repositorio<Casa> casas) {
        this.repositorio = repositorio;
        this.casas = casas;
    }

    /* Exige casa cadastrada e quantidade maior que zero. */
    public UnidadeMilitar cadastrar(TipoUnidade tipo, String nome, int quantidade, Casa casa) {
        Validador.objetoObrigatorio(tipo, MSG_TIPO);
        exigirCasaCadastrada(casa);
        UnidadeMilitar unidade = tipo.criar(repositorio.proximoId(), nome, quantidade);
        repositorio.adicionar(unidade);
        unidade.setCasa(casa);
        return unidade;
    }

    /*
    Se o tipo mudar, a unidade é recriada na subclasse certa mantendo o 
    identificador. Devolve a instância que ficou valendo.
    */
    public UnidadeMilitar atualizar(UnidadeMilitar unidade, TipoUnidade tipo, String nome, int quantidade,
            Casa casa) {
        exigirCadastrada(unidade);
        Validador.objetoObrigatorio(tipo, MSG_TIPO);
        exigirCasaCadastrada(casa);

        if (unidade.getTipo() == tipo) {
            unidade.atualizarDados(nome, quantidade);
            unidade.setCasa(casa);
            return unidade;
        }

        UnidadeMilitar nova = tipo.criar(unidade.getId(), nome, quantidade);
        if (unidade.getCasa() != null) {
            unidade.getCasa().removerUnidade(unidade);
        }
        nova.setCasa(casa);
        repositorio.substituir(unidade, nova);
        return nova;
    }

    /* Transfere a unidade para outra casa. */
    public void associar(UnidadeMilitar unidade, Casa casa) {
        exigirCadastrada(unidade);
        exigirCasaCadastrada(casa);
        unidade.setCasa(casa);
    }

    public void excluir(UnidadeMilitar unidade) {
        exigirCadastrada(unidade);
        if (unidade.getCasa() != null) {
            unidade.getCasa().removerUnidade(unidade);
        }
        repositorio.remover(unidade);
    }

    public List<UnidadeMilitar> listar() {
        return repositorio.listarTodos();
    }

    public List<UnidadeMilitar> pesquisarPorNome(String termo) {
        return repositorio.buscarPorNome(termo);
    }

    public List<UnidadeMilitar> listarPorCasa(Casa casa) {
        List<UnidadeMilitar> resultado = new ArrayList<>();
        for (UnidadeMilitar unidade : repositorio.listarTodos()) {
            if (casa != null && casa.equals(unidade.getCasa())) {
                resultado.add(unidade);
            }
        }
        return resultado;
    }

    /* Total de soldados de uma casa. */
    public int totalSoldados(Casa casa) {
        return Validador.objetoObrigatorio(casa, "Informe a casa para calcular o efetivo.").getTotalSoldados();
    }

    private void exigirCadastrada(UnidadeMilitar unidade) {
        if (unidade == null || !repositorio.contem(unidade)) {
            throw new RegraDeNegocioException("A unidade militar informada não está cadastrada.");
        }
    }

    private void exigirCasaCadastrada(Casa casa) {
        if (casa == null) {
            throw new ValidacaoException("Toda unidade militar deve pertencer a uma casa. Selecione a casa.");
        }
        if (!casas.contem(casa)) {
            throw new RegraDeNegocioException("A casa informada não está cadastrada.");
        }
    }
}
