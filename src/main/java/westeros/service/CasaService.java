package westeros.service;

import java.util.Comparator;
import java.util.List;
import westeros.exception.ExclusaoNaoPermitidaException;
import westeros.exception.RegistroDuplicadoException;
import westeros.exception.RegraDeNegocioException;
import westeros.model.Casa;
import westeros.model.CorHeraldica;
import westeros.repository.Repositorio;
import westeros.util.Texto;
import westeros.util.Validador;

/* Regras de negócio do cadastro de casas. */
public class CasaService {

    private final Repositorio<Casa> repositorio;

    public CasaService(Repositorio<Casa> repositorio) {
        this.repositorio = repositorio;
    }

    /* Nome único e campos obrigatórios. */
    public Casa cadastrar(String nome, String lema, String brasao, String sede, String regiao, CorHeraldica cor) {
        String nomeValido = Validador.textoObrigatorio(nome, "Nome da casa");
        garantirNomeUnico(nomeValido, null);
        Casa casa = new Casa(repositorio.proximoId(), nomeValido, lema, brasao, sede, regiao, cor);
        repositorio.adicionar(casa);
        return casa;
    }

    /* O nome continua único, desconsiderando a própria casa. */
    public void atualizar(Casa casa, String nome, String lema, String brasao, String sede, String regiao,
            CorHeraldica cor) {
        exigirCadastrada(casa);
        String nomeValido = Validador.textoObrigatorio(nome, "Nome da casa");
        garantirNomeUnico(nomeValido, casa);
        casa.atualizarDados(nomeValido, lema, brasao, sede, regiao, cor);
    }

    /* Lança exceção se a casa ainda tiver personagens ou unidades associados. */
    public void validarExclusao(Casa casa) {
        exigirCadastrada(casa);
        if (casa.possuiRegistrosAssociados()) {
            throw new ExclusaoNaoPermitidaException("A casa " + casa.getNome()
                    + " não pode ser excluída porque ainda tem "
                    + Texto.plural(casa.getMembros().size(), "personagem", "personagens") + " e "
                    + Texto.plural(casa.getUnidades().size(), "unidade militar", "unidades militares")
                    + ". Exclua ou transfira esses registros e tente novamente.");
        }
    }

    public void excluir(Casa casa) {
        validarExclusao(casa);
        repositorio.remover(casa);
    }

    public List<Casa> listar() {
        return repositorio.listarTodos();
    }

    public List<Casa> pesquisarPorNome(String termo) {
        return repositorio.buscarPorNome(termo);
    }

    /* Casas em ordem alfabética, para caixas de seleção e filtros. */
    public List<Casa> listarPorNome() {
        List<Casa> casas = repositorio.listarTodos();
        casas.sort(Comparator.comparing(Casa::getNome, String.CASE_INSENSITIVE_ORDER));
        return casas;
    }

    /* Casas ordenadas do maior para o menor efetivo total. */
    public List<Casa> listarPorEfetivo() {
        List<Casa> casas = repositorio.listarTodos();
        Comparator<Casa> porEfetivo = Comparator.comparingInt(Casa::getTotalSoldados);
        casas.sort(porEfetivo.reversed().thenComparing(Casa::getNome, String.CASE_INSENSITIVE_ORDER));
        return casas;
    }

    private void garantirNomeUnico(String nome, Casa ignorada) {
        String chave = chaveDoNome(nome);
        for (Casa existente : repositorio.listarTodos()) {
            if (existente != ignorada && chaveDoNome(existente.getNome()).equals(chave)) {
                throw new RegistroDuplicadoException("Já existe a casa \"" + existente.getNome()
                        + "\". O nome de cada casa deve ser único.");
            }
        }
    }

    /* "Stark", "stark" e "Casa Stark" representam a mesma casa. */
    private static String chaveDoNome(String nome) {
        String chave = Texto.normalizar(nome);
        return chave.startsWith("casa ") ? chave.substring(5).strip() : chave;
    }

    private void exigirCadastrada(Casa casa) {
        if (casa == null || !repositorio.contem(casa)) {
            throw new RegraDeNegocioException("A casa informada não está cadastrada.");
        }
    }
}
