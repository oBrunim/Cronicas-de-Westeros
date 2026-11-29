package westeros.model;

/* Marinheiros que tripulam as frotas da casa. */
public class Marinha extends UnidadeMilitar {

    public Marinha(int id, String nome, int quantidade) {
        super(id, nome, quantidade);
    }

    @Override
    public TipoUnidade getTipo() {
        return TipoUnidade.MARINHA;
    }

    @Override
    public String getEquipamentoPadrao() {
        return "Galés, navios de guerra e ganchos de abordagem";
    }
}
