package westeros.model;

import java.util.Objects;
import westeros.exception.ValidacaoException;
import westeros.util.Validador;

/*
Base de todos os registros do sistema. Reúne o que Casa, Personagem e
UnidadeMilitar têm em comum: identificador imutável e nome obrigatório.
*/
public abstract class Entidade implements Descritivel {

    private final int id;
    private String nome;

    protected Entidade(int id, String nome) {
        if (id <= 0) {
            throw new ValidacaoException("O identificador deve ser um número positivo.");
        }
        this.id = id;
        setNome(nome);
    }

    public final int getId() {
        return id;
    }

    public final String getNome() {
        return nome;
    }

    public final void setNome(String nome) {
        this.nome = Validador.textoObrigatorio(nome, "Nome");
    }

    /* Dois registros são iguais quando têm a mesma classe e o mesmo identificador. */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (outro == null || getClass() != outro.getClass()) {
            return false;
        }
        return id == ((Entidade) outro).id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass().getName(), id);
    }

    /* Usado por listas e caixas de seleção do Swing. */
    @Override
    public String toString() {
        return nome;
    }
}
