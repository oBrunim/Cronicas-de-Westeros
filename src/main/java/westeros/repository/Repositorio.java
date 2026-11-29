package westeros.repository;

import java.util.List;
import java.util.Optional;
import westeros.model.Entidade;

/* Contrato de armazenamento dos registros. A implementação atual guarda tudo em memória. */
public interface Repositorio<T extends Entidade> {

    /* Próximo identificador livre. Só é consumido quando o registro é adicionado. */
    int proximoId();

    void adicionar(T entidade);

    boolean remover(T entidade);

    /* Troca um registro por outro mantendo a posição na lista. */
    void substituir(T antigo, T novo);

    boolean contem(T entidade);

    Optional<T> buscarPorId(int id);

    /* Devolve uma cópia da lista. Quem recebe pode ordená-la sem afetar o repositório. */
    List<T> listarTodos();

    /* Busca por parte do nome, ignorando maiúsculas e acentos. Termo vazio devolve tudo. */
    List<T> buscarPorNome(String termo);

    void limpar();
}
