package westeros.model;

/* Soldados a pé, lanceiros e espadachins que formam a linha de frente. */
public class Infantaria extends UnidadeMilitar {

    public Infantaria(int id, String nome, int quantidade) {
        super(id, nome, quantidade);
    }

    @Override
    public TipoUnidade getTipo() {
        return TipoUnidade.INFANTARIA;
    }

    @Override
    public String getEquipamentoPadrao() {
        return "Espadas, lanças e escudos";
    }
}
