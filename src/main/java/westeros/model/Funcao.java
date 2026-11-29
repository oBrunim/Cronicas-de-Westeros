package westeros.model;

/* Papel de um personagem no reino. */
public enum Funcao {

    REALEZA("Realeza"),
    SENHOR("Senhor da casa"),
    SENHORA("Senhora da casa"),
    HERDEIRO("Herdeiro"),
    MEMBRO("Membro da casa"),
    BASTARDO("Bastardo do senhor"),
    CAVALEIRO("Cavaleiro"),
    CONSELHEIRO("Conselheiro real"),
    MEISTRE("Meistre"),
    PATRULHEIRO("Patrulha da Noite");

    private final String rotulo;

    Funcao(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
