package westeros.model;

/* Cavaleiros montados, usados para investidas e flancos. */
public class Cavalaria extends UnidadeMilitar {

    public Cavalaria(int id, String nome, int quantidade) {
        super(id, nome, quantidade);
    }

    @Override
    public TipoUnidade getTipo() {
        return TipoUnidade.CAVALARIA;
    }

    @Override
    public String getEquipamentoPadrao() {
        return "Cavalos de guerra, lanças e espadas longas";
    }
}
