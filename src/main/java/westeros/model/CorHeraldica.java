package westeros.model;

/* Cor principal do brasão de uma casa. Identifica a casa nas tabelas e gráficos. */
public enum CorHeraldica {

    CARMESIM("Carmesim", 0x8F1D2C),
    VERMELHO("Vermelho", 0xC8372D),
    LARANJA("Laranja", 0xD9772B),
    OURO("Ouro", 0xC9A02E),
    VERDE("Verde", 0x3C7A45),
    AZUL("Azul", 0x2F5F98),
    NEGRO("Negro", 0x2A2D34),
    PRATA("Prata", 0x9AA3AE),
    PURPURA("Púrpura", 0x800080),
    AZULCLARO("Azul Claro", 0x87CEEB),
    ROSA("Rosa", 0xFFC0CB);

    private final String rotulo;
    private final int rgb;

    CorHeraldica(String rotulo, int rgb) {
        this.rotulo = rotulo;
        this.rgb = rgb;
    }

    public String getRotulo() {
        return rotulo;
    }

    public int getRgb() {
        return rgb;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
