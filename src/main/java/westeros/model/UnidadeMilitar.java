package westeros.model;

import westeros.util.Texto;
import westeros.util.Validador;

/*
Unidade militar de uma casa. Cada tipo define o próprio equipamento padrão e 
identifica a si mesmo.
*/
public abstract class UnidadeMilitar extends Entidade {

    private int quantidade;
    private Casa casa;

    protected UnidadeMilitar(int id, String nome, int quantidade) {
        super(id, nome);
        this.quantidade = validarQuantidade(quantidade);
    }

    public abstract TipoUnidade getTipo();

    public abstract String getEquipamentoPadrao();

    /* Atualiza nome e efetivo de uma vez só. Se algo for inválido, nada é alterado. */
    public final void atualizarDados(String nome, int quantidade) {
        String nomeValido = Validador.textoObrigatorio(nome, "Nome da unidade");
        int quantidadeValida = validarQuantidade(quantidade);
        setNome(nomeValido);
        this.quantidade = quantidadeValida;
    }

    public final int getQuantidade() {
        return quantidade;
    }

    public final Casa getCasa() {
        return casa;
    }

    /* Vincula (ou transfere) a unidade a uma casa. Toda unidade precisa de uma casa. */
    public final void setCasa(Casa casa) {
        Validador.objetoObrigatorio(casa, "Toda unidade militar deve pertencer a uma casa cadastrada.")
                .adicionarUnidade(this);
    }

    /* Uso interno do pacote: mantém os dois lados da associação consistentes. */
    final void definirCasaInterna(Casa casa) {
        this.casa = casa;
    }

    @Override
    public String getDescricaoResumida() {
        String origem = casa == null ? "" : ", Casa " + casa.getNome();
        return getNome() + " (" + getTipo() + ", " + Texto.plural(quantidade, "soldado", "soldados") + origem + ")";
    }

    private static int validarQuantidade(int quantidade) {
        return Validador.inteiroPositivo(quantidade, "A quantidade de soldados deve ser maior que zero.");
    }
}
