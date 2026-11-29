package westeros.model;

import westeros.util.Validador;

/*
Personagem do universo de As Crônicas de Gelo e Fogo. A associação com uma
casa é opcional. O identificador é único e imutável.
*/
public final class Personagem extends Entidade {

    private String titulo;
    private Funcao funcao;
    private Casa casa;

    public Personagem(int id, String nome, String titulo, Funcao funcao) {
        super(id, nome);
        atualizarDados(nome, titulo, funcao);
    }

    /* Nome e função são obrigatórios; o título é opcional. */
    public final void atualizarDados(String nome, String titulo, Funcao funcao) {
        String nomeValido = Validador.textoObrigatorio(nome, "Nome do personagem");
        Funcao funcaoValida = Validador.objetoObrigatorio(funcao, "O campo \"Função\" é obrigatório.");
        setNome(nomeValido);
        this.titulo = Validador.textoOpcional(titulo);
        this.funcao = funcaoValida;
    }

    public String getTitulo() {
        return titulo;
    }

    public Funcao getFuncao() {
        return funcao;
    }

    public Casa getCasa() {
        return casa;
    }

    public boolean possuiCasa() {
        return casa != null;
    }

    /* Associa o personagem a uma casa; {@code null} remove a associação. */
    public void setCasa(Casa novaCasa) {
        if (novaCasa == null) {
            if (casa != null) {
                casa.removerMembro(this);
            }
        } else {
            novaCasa.adicionarMembro(this);
        }
    }

    /* Uso interno do pacote: mantém os dois lados da associação consistentess. */
    final void definirCasaInterna(Casa casa) {
        this.casa = casa;
    }

    @Override
    public String getDescricaoResumida() {
        String complemento = titulo.isEmpty() ? "" : ", " + titulo;
        String origem = casa == null ? "" : " (Casa " + casa.getNome() + ")";
        return getNome() + complemento + origem;
    }
}
