package westeros.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import westeros.exception.RegistroDuplicadoException;
import westeros.exception.RegraDeNegocioException;
import westeros.model.Entidade;
import westeros.util.Texto;

/* Repositório genérico apoiado em um {@link ArrayList}. */
public class RepositorioEmMemoria<T extends Entidade> implements Repositorio<T> {

    private final List<T> itens = new ArrayList<>();
    private int ultimoId = 0;

    @Override
    public int proximoId() {
        return ultimoId + 1;
    }

    /* Garante a unicidade do identificador. */
    @Override
    public void adicionar(T entidade) {
        Objects.requireNonNull(entidade, "entidade");
        if (buscarPorId(entidade.getId()).isPresent()) {
            throw new RegistroDuplicadoException("Já existe um registro com o identificador " + entidade.getId() + ".");
        }
        itens.add(entidade);
        ultimoId = Math.max(ultimoId, entidade.getId());
    }

    @Override
    public boolean remover(T entidade) {
        return itens.remove(entidade);
    }

    @Override
    public void substituir(T antigo, T novo) {
        int posicao = itens.indexOf(antigo);
        if (posicao < 0) {
            throw new RegraDeNegocioException("O registro não foi encontrado. Atualize a tela e tente novamente.");
        }
        itens.set(posicao, novo);
    }

    @Override
    public boolean contem(T entidade) {
        return itens.contains(entidade);
    }

    @Override
    public Optional<T> buscarPorId(int id) {
        for (T item : itens) {
            if (item.getId() == id) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<T> listarTodos() {
        return new ArrayList<>(itens);
    }

    @Override
    public List<T> buscarPorNome(String termo) {
        String chave = Texto.normalizar(termo);
        List<T> encontrados = new ArrayList<>();
        for (T item : itens) {
            if (chave.isEmpty() || Texto.normalizar(item.getNome()).contains(chave)) {
                encontrados.add(item);
            }
        }
        return encontrados;
    }

    @Override
    public void limpar() {
        itens.clear();
        ultimoId = 0;
    }
}
