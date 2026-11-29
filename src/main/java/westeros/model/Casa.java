package westeros.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import westeros.util.Validador;

/*
Casas nobres de Westeros. Agrega personagens e unidades militares e calcula o 
efetivo total.
*/
public final class Casa extends Entidade {

    private String lema;
    private String brasao;
    private String sede;
    private String regiao;
    private CorHeraldica cor;
    private final List<Personagem> membros = new ArrayList<>();
    private final List<UnidadeMilitar> unidades = new ArrayList<>();

    public Casa(int id, String nome, String lema, String brasao, String sede, String regiao, CorHeraldica cor) {
        super(id, nome);
        atualizarDados(nome, lema, brasao, sede, regiao, cor);
    }

    public final void atualizarDados(String nome, String lema, String brasao, String sede, String regiao,
            CorHeraldica cor) {
        String nomeValido = Validador.textoObrigatorio(nome, "Nome da casa");
        String sedeValida = Validador.textoObrigatorio(sede, "Sede");
        String regiaoValida = Validador.textoObrigatorio(regiao, "Região");
        setNome(nomeValido);
        this.sede = sedeValida;
        this.regiao = regiaoValida;
        this.lema = Validador.textoOpcional(lema);
        this.brasao = Validador.textoOpcional(brasao);
        this.cor = cor == null ? CorHeraldica.PRATA : cor;
    }

    public String getLema() {
        return lema;
    }

    public String getBrasao() {
        return brasao;
    }

    public String getSede() {
        return sede;
    }

    public String getRegiao() {
        return regiao;
    }

    public CorHeraldica getCor() {
        return cor;
    }

    public List<Personagem> getMembros() {
        return Collections.unmodifiableList(membros);
    }

    public List<UnidadeMilitar> getUnidades() {
        return Collections.unmodifiableList(unidades);
    }

    /* o efetivo total é a soma dos soldados de todas as unidades da casa. */
    public int getTotalSoldados() {
        int total = 0;
        for (UnidadeMilitar unidade : unidades) {
            total += unidade.getQuantidade();
        }
        return total;
    }

    /* uma casa com personagens ou unidades associados não pode ser excluída. */
    public boolean possuiRegistrosAssociados() {
        return !membros.isEmpty() || !unidades.isEmpty();
    }

    /* Adiciona o personagem à casa, retirando-o da casa anterior, se houver. */
    public void adicionarMembro(Personagem personagem) {
        Objects.requireNonNull(personagem, "personagem");
        Casa anterior = personagem.getCasa();
        if (anterior == this) {
            return;
        }
        if (anterior != null) {
            anterior.membros.remove(personagem);
        }
        membros.add(personagem);
        personagem.definirCasaInterna(this);
    }

    public void removerMembro(Personagem personagem) {
        if (membros.remove(personagem)) {
            personagem.definirCasaInterna(null);
        }
    }

    /* Adiciona a unidade à casa, retirando-a da casa anterior, se houver. */
    public void adicionarUnidade(UnidadeMilitar unidade) {
        Objects.requireNonNull(unidade, "unidade");
        Casa anterior = unidade.getCasa();
        if (anterior == this) {
            return;
        }
        if (anterior != null) {
            anterior.unidades.remove(unidade);
        }
        unidades.add(unidade);
        unidade.definirCasaInterna(this);
    }

    public void removerUnidade(UnidadeMilitar unidade) {
        if (unidades.remove(unidade)) {
            unidade.definirCasaInterna(null);
        }
    }

    @Override
    public String getDescricaoResumida() {
        return "Casa " + getNome() + " (" + sede + ", " + regiao + ")";
    }
}
