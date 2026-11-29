package westeros.model;

/* Atiradores que dão apoio à distância. */
public class Arqueiros extends UnidadeMilitar {

    public Arqueiros(int id, String nome, int quantidade) {
        super(id, nome, quantidade);
    }

    @Override
    public TipoUnidade getTipo() {
        return TipoUnidade.ARQUEIROS;
    }

    @Override
    public String getEquipamentoPadrao() {
        return "Arcos longos e aljavas de flechas";
    }
}
