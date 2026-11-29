package westeros.model;

/*
Tipos de unidade militar. Cada constante sabe criar a subclasse correspondente: 
o restante do sistema nunca precisa de um "if" por tipo.
*/
public enum TipoUnidade {

    INFANTARIA("Infantaria") {
        @Override
        public UnidadeMilitar criar(int id, String nome, int quantidade) {
            return new Infantaria(id, nome, quantidade);
        }
    },
    CAVALARIA("Cavalaria") {
        @Override
        public UnidadeMilitar criar(int id, String nome, int quantidade) {
            return new Cavalaria(id, nome, quantidade);
        }
    },
    ARQUEIROS("Arqueiros") {
        @Override
        public UnidadeMilitar criar(int id, String nome, int quantidade) {
            return new Arqueiros(id, nome, quantidade);
        }
    },
    MARINHA("Marinha") {
        @Override
        public UnidadeMilitar criar(int id, String nome, int quantidade) {
            return new Marinha(id, nome, quantidade);
        }
    };

    private final String rotulo;

    TipoUnidade(String rotulo) {
        this.rotulo = rotulo;
    }

    public abstract UnidadeMilitar criar(int id, String nome, int quantidade);

    public String getRotulo() {
        return rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
