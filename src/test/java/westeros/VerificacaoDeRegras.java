package westeros;

import java.util.List;
import westeros.exception.ExclusaoNaoPermitidaException;
import westeros.exception.RegistroDuplicadoException;
import westeros.exception.RegraDeNegocioException;
import westeros.exception.ValidacaoException;
import westeros.model.Casa;
import westeros.model.CorHeraldica;
import westeros.model.Funcao;
import westeros.model.Personagem;
import westeros.model.TipoUnidade;
import westeros.model.UnidadeMilitar;
import westeros.repository.RepositorioEmMemoria;
import westeros.service.Indicadores;
import westeros.service.Servicos;

/**
 * Verificação das regras de negócio sem interface gráfica e sem frameworks.
 *
 * <p>Execute o método {@code main} (no NetBeans: botão direito neste arquivo, "Run File").
 * Cada linha mostra o requisito verificado; o programa termina com código 1 se algo falhar.</p>
 */
public final class VerificacaoDeRegras {

    private interface Verificacao {
        void executar() throws Exception;
    }

    private static int aprovadas = 0;
    private static int reprovadas = 0;

    private VerificacaoDeRegras() {
    }

    public static void main(String[] args) {
        System.out.println("Verificando as regras de negocio de Cronicas de Westeros\n");

        verificar("RN01  Nome de casa unico (ignora caixa, acento e o prefixo 'Casa')", () -> {
            Servicos s = novo();
            s.casas().cadastrar("Stark", "", "", "Winterfell", "Norte", CorHeraldica.PRATA);
            esperar(RegistroDuplicadoException.class,
                    () -> s.casas().cadastrar("stark", "", "", "X", "Y", null));
            esperar(RegistroDuplicadoException.class,
                    () -> s.casas().cadastrar("Casa Stark", "", "", "X", "Y", null));
            s.casas().cadastrar("Mormont", "", "", "Ilha dos Ursos", "Norte", null);
            esperar(RegistroDuplicadoException.class,
                    () -> s.casas().cadastrar("M\u00f3rmont", "", "", "X", "Y", null));
            Casa lannister = s.casas().cadastrar("Lannister", "", "", "Rochedo Casterly", "Oeste", null);
            esperar(RegistroDuplicadoException.class,
                    () -> s.casas().atualizar(lannister, "STARK", "", "", "Rochedo Casterly", "Oeste", null));
            s.casas().atualizar(lannister, "Lannister", "Ouçam-me Rugir!", "", "Rochedo Casterly", "Oeste", null);
            exigir(s.casas().listar().size() == 3, "deveriam existir 3 casas");
        });

        verificar("RN02  Identificacao unica de personagens (IDs sequenciais, repositorio recusa repetidos)", () -> {
            Servicos s = novo();
            Personagem a = s.personagens().cadastrar("Walder Frey", "", Funcao.SENHOR, null);
            Personagem b = s.personagens().cadastrar("Walder Frey", "", Funcao.MEMBRO, null);
            exigir(a.getId() == 1 && b.getId() == 2, "IDs deveriam ser 1 e 2");
            exigir(!a.equals(b), "personagens homonimos devem ser distintos");
            RepositorioEmMemoria<Personagem> repositorio = new RepositorioEmMemoria<>();
            repositorio.adicionar(new Personagem(1, "Arya Stark", "", Funcao.MEMBRO));
            esperar(RegistroDuplicadoException.class,
                    () -> repositorio.adicionar(new Personagem(1, "Outra Pessoa", "", Funcao.MEMBRO)));
        });

        verificar("RN03/RN04/RF09  Personagem com ou sem casa; casa com varios personagens; troca de casa", () -> {
            Servicos s = novo();
            Casa stark = casa(s, "Stark");
            Casa lannister = casa(s, "Lannister");
            Personagem ned = s.personagens().cadastrar("Eddard Stark", "", Funcao.SENHOR, stark);
            Personagem arya = s.personagens().cadastrar("Arya Stark", "", Funcao.MEMBRO, stark);
            Personagem varys = s.personagens().cadastrar("Varys", "", Funcao.CONSELHEIRO, null);
            exigir(stark.getMembros().size() == 2, "Stark deveria ter 2 membros");
            exigir(!varys.possuiCasa(), "Varys nao tem casa");
            s.personagens().associar(arya, lannister);
            exigir(stark.getMembros().size() == 1 && lannister.getMembros().size() == 1, "troca deveria atualizar as duas casas");
            exigir(arya.getCasa() == lannister, "Arya deveria estar na casa Lannister");
            s.personagens().associar(arya, null);
            exigir(lannister.getMembros().isEmpty() && !arya.possuiCasa(), "remover a associacao");
            exigir(s.personagens().listarPorCasa(null).size() == 2, "dois personagens sem casa");
            exigir(s.personagens().listarPorCasa(stark).contains(ned), "Ned deveria estar na Stark");
        });

        verificar("RN06  Toda unidade pertence a uma casa cadastrada", () -> {
            Servicos s = novo();
            esperar(ValidacaoException.class,
                    () -> s.unidades().cadastrar(TipoUnidade.INFANTARIA, "Sem casa", 100, null));
            Servicos outro = novo();
            Casa deOutroSistema = casa(outro, "Fantasma");
            esperar(RegraDeNegocioException.class,
                    () -> s.unidades().cadastrar(TipoUnidade.INFANTARIA, "Casa inexistente", 100, deOutroSistema));
        });

        verificar("RN07  Quantidade de soldados maior que zero (cadastro e edicao)", () -> {
            Servicos s = novo();
            Casa stark = casa(s, "Stark");
            esperar(ValidacaoException.class, () -> s.unidades().cadastrar(TipoUnidade.INFANTARIA, "Zero", 0, stark));
            esperar(ValidacaoException.class, () -> s.unidades().cadastrar(TipoUnidade.INFANTARIA, "Negativa", -5, stark));
            UnidadeMilitar u = s.unidades().cadastrar(TipoUnidade.INFANTARIA, "Lanceiros", 100, stark);
            esperar(ValidacaoException.class, () -> s.unidades().atualizar(u, TipoUnidade.INFANTARIA, "Novo nome", 0, stark));
            exigir(u.getNome().equals("Lanceiros") && u.getQuantidade() == 100, "edicao invalida nao pode alterar nada");
        });

        verificar("RN08/RF15  Efetivo total = soma das unidades (cadastro, edicao, transferencia e exclusao)", () -> {
            Servicos s = novo();
            Casa stark = casa(s, "Stark");
            Casa tully = casa(s, "Tully");
            UnidadeMilitar a = s.unidades().cadastrar(TipoUnidade.INFANTARIA, "A", 1000, stark);
            UnidadeMilitar b = s.unidades().cadastrar(TipoUnidade.ARQUEIROS, "B", 500, stark);
            exigir(stark.getTotalSoldados() == 1500, "total 1500");
            exigir(s.unidades().totalSoldados(stark) == 1500, "servico deveria devolver 1500");
            s.unidades().atualizar(a, TipoUnidade.INFANTARIA, "A", 1200, stark);
            exigir(stark.getTotalSoldados() == 1700, "total 1700 apos editar");
            s.unidades().associar(b, tully);
            exigir(stark.getTotalSoldados() == 1200 && tully.getTotalSoldados() == 500, "transferencia move os soldados");
            s.unidades().excluir(a);
            exigir(stark.getTotalSoldados() == 0 && stark.getUnidades().isEmpty(), "exclusao zera a casa");
            List<Casa> ranking = s.casas().listarPorEfetivo();
            exigir(ranking.get(0) == tully, "Tully (500) deveria liderar o ranking");
        });

        verificar("RN09  Casa com personagens ou unidades nao pode ser excluida", () -> {
            Servicos s = novo();
            Casa stark = casa(s, "Stark");
            Casa tully = casa(s, "Tully");
            Casa livre = casa(s, "Livre");
            Personagem p = s.personagens().cadastrar("Robb Stark", "", Funcao.HERDEIRO, stark);
            UnidadeMilitar u = s.unidades().cadastrar(TipoUnidade.CAVALARIA, "Cavaleiros", 10, tully);
            esperar(ExclusaoNaoPermitidaException.class, () -> s.casas().excluir(stark));
            esperar(ExclusaoNaoPermitidaException.class, () -> s.casas().excluir(tully));
            s.casas().excluir(livre);
            s.personagens().excluir(p);
            s.casas().excluir(stark);
            s.unidades().excluir(u);
            s.casas().excluir(tully);
            exigir(s.casas().listar().isEmpty(), "todas as casas deveriam ter sido excluidas");
        });

        verificar("RN10  Campos obrigatorios nao podem ficar vazios", () -> {
            Servicos s = novo();
            Casa stark = casa(s, "Stark");
            esperar(ValidacaoException.class, () -> s.casas().cadastrar("  ", "", "", "Sede", "Regiao", null));
            esperar(ValidacaoException.class, () -> s.casas().cadastrar("Nova", "", "", "", "Regiao", null));
            esperar(ValidacaoException.class, () -> s.casas().cadastrar("Nova", "", "", "Sede", "   ", null));
            esperar(ValidacaoException.class, () -> s.personagens().cadastrar("", "", Funcao.MEMBRO, null));
            esperar(ValidacaoException.class, () -> s.personagens().cadastrar("Fulano", "", null, null));
            esperar(ValidacaoException.class, () -> s.unidades().cadastrar(TipoUnidade.MARINHA, " ", 10, stark));
            esperar(ValidacaoException.class, () -> s.unidades().cadastrar(null, "Sem tipo", 10, stark));
            exigir(s.casas().listar().size() == 1, "nenhuma casa invalida deveria ter sido gravada");
            exigir(s.personagens().listar().isEmpty() && s.unidades().listar().isEmpty(), "nada deveria ter sido gravado");
        });

        verificar("RF03/RF07/RF12  Edicao atomica; trocar o tipo da unidade mantem ID, casa e efetivo", () -> {
            Servicos s = novo();
            Casa stark = casa(s, "Stark");
            Casa tully = casa(s, "Tully");
            esperar(ValidacaoException.class,
                    () -> s.casas().atualizar(stark, "Stark", "lema novo", "", "", "Norte", null));
            exigir(stark.getLema().isEmpty(), "falha na edicao nao pode alterar o lema");
            UnidadeMilitar infantaria = s.unidades().cadastrar(TipoUnidade.INFANTARIA, "Guarda", 300, stark);
            int id = infantaria.getId();
            UnidadeMilitar marinha = s.unidades().atualizar(infantaria, TipoUnidade.MARINHA, "Frota", 450, tully);
            exigir(marinha.getId() == id && marinha.getTipo() == TipoUnidade.MARINHA, "mesmo ID, novo tipo");
            exigir(stark.getTotalSoldados() == 0 && tully.getTotalSoldados() == 450, "efetivo migrou para Tully");
            exigir(s.unidades().listar().size() == 1 && s.unidades().listar().get(0) == marinha, "so a nova instancia fica");
            exigir(!infantaria.getEquipamentoPadrao().equals(marinha.getEquipamentoPadrao()),
                    "polimorfismo: equipamentos diferentes por tipo");
        });

        verificar("RF17  Pesquisa por nome (ignora caixa e acentos; parte do nome)", () -> {
            Servicos s = novo();
            s.casas().cadastrar("Lannister", "", "", "Rochedo Casterly", "Oeste", null);
            s.casas().cadastrar("Tyrell", "", "", "Jardim de Cima", "Campina", null);
            s.personagens().cadastrar("Jorah Mormont", "", Funcao.CAVALEIRO, null);
            s.personagens().cadastrar("Théon Greyjoy", "", Funcao.HERDEIRO, null);
            exigir(s.casas().pesquisarPorNome("LANNI").size() == 1, "busca parcial com caixa diferente");
            exigir(s.casas().pesquisarPorNome("").size() == 2, "termo vazio devolve tudo");
            exigir(s.casas().pesquisarPorNome("xyz").isEmpty(), "sem resultados");
            exigir(s.personagens().pesquisarPorNome("theon").size() == 1, "busca sem acento acha nome acentuado");
            exigir(s.personagens().pesquisarPorNome("mormont").size() == 1, "busca por sobrenome");
        });

        verificar("RF16  Indicadores gerais com os dados de demonstracao", () -> {
            Servicos s = novo();
            s.carregarDadosDeDemonstracao();
            Indicadores i = s.painel().calcular();
            exigir(i.totalCasas() == 12, "12 casas, obtido " + i.totalCasas());
            exigir(i.totalPersonagens() == 43, "43 personagens, obtido " + i.totalPersonagens());
            exigir(i.totalUnidades() == 26, "26 unidades, obtido " + i.totalUnidades());
            exigir(i.totalSoldados() == 115600, "115.600 soldados, obtido " + i.totalSoldados());
            exigir(i.casaMaiorExercito().getNome().equals("Tyrell"), "maior exercito: Tyrell");
            exigir(i.casaMaisPersonagens().getNome().equals("Stark"), "mais personagens: Stark");
            exigir(i.personagensSemCasa() == 4, "4 personagens sem casa");
            exigir(i.casasSemExercito().size() == 1 && i.casasSemExercito().get(0).getNome().equals("Targaryen"),
                    "somente a Targaryen esta sem exercito");
            exigir(i.efetivoPorTipo().size() == TipoUnidade.values().length, "todos os tipos presentes");
        });

        verificar("Demonstracao  Restaurar e limpar dados reinicia a numeracao", () -> {
            Servicos s = novo();
            s.carregarDadosDeDemonstracao();
            s.restaurarDadosDeDemonstracao();
            exigir(s.casas().listar().size() == 12 && s.personagens().listar().size() == 43, "sem duplicar ao restaurar");
            exigir(s.personagens().listar().get(0).getId() == 1, "numeracao recomecou em 1");
            s.limparDados();
            exigir(s.casas().listar().isEmpty() && s.unidades().listar().isEmpty(), "tudo limpo");
            exigir(s.painel().calcular().totalSoldados() == 0, "indicadores zerados");
        });

        System.out.printf("%nResultado: %d verificacoes aprovadas, %d reprovadas.%n", aprovadas, reprovadas);
        if (reprovadas > 0) {
            System.exit(1);
        }
    }

    // ---------- auxiliares ----------

    private static Servicos novo() {
        return new Servicos();
    }

    private static Casa casa(Servicos s, String nome) {
        return s.casas().cadastrar(nome, "", "", "Sede de " + nome, "Regiao", CorHeraldica.PRATA);
    }

    private static void verificar(String descricao, Verificacao verificacao) {
        try {
            verificacao.executar();
            aprovadas++;
            System.out.println("[OK]     " + descricao);
        } catch (Throwable erro) {
            reprovadas++;
            System.out.println("[FALHA]  " + descricao + "\n         -> " + erro);
        }
    }

    private static void exigir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }

    private static void esperar(Class<? extends RuntimeException> tipo, Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException erro) {
            if (tipo.isInstance(erro)) {
                return;
            }
            throw new AssertionError("esperava " + tipo.getSimpleName() + " mas veio " + erro, erro);
        }
        throw new AssertionError("esperava " + tipo.getSimpleName() + ", mas nada foi lancado");
    }
}
