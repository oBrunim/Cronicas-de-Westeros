package westeros.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import westeros.model.Casa;
import westeros.model.Funcao;
import westeros.model.Personagem;
import westeros.model.TipoUnidade;
import westeros.model.UnidadeMilitar;
import westeros.repository.Repositorio;

/* Calcula os indicadores gerais do painel de Westeros. */
public class PainelService {

    private final Repositorio<Casa> casas;
    private final Repositorio<Personagem> personagens;
    private final Repositorio<UnidadeMilitar> unidades;

    public PainelService(Repositorio<Casa> casas, Repositorio<Personagem> personagens,
            Repositorio<UnidadeMilitar> unidades) {
        this.casas = casas;
        this.personagens = personagens;
        this.unidades = unidades;
    }

    public Indicadores calcular() {
        List<Casa> todasAsCasas = casas.listarTodos();
        List<Personagem> todosOsPersonagens = personagens.listarTodos();
        List<UnidadeMilitar> todasAsUnidades = unidades.listarTodos();

        int totalSoldados = 0;
        Map<TipoUnidade, Integer> porTipo = new EnumMap<>(TipoUnidade.class);
        for (TipoUnidade tipo : TipoUnidade.values()) {
            porTipo.put(tipo, 0);
        }
        for (UnidadeMilitar unidade : todasAsUnidades) {
            totalSoldados += unidade.getQuantidade();
            porTipo.merge(unidade.getTipo(), unidade.getQuantidade(), Integer::sum);
        }

        Map<Funcao, Integer> porFuncao = new EnumMap<>(Funcao.class);
        int semCasa = 0;
        for (Personagem personagem : todosOsPersonagens) {
            porFuncao.merge(personagem.getFuncao(), 1, Integer::sum);
            if (!personagem.possuiCasa()) {
                semCasa++;
            }
        }

        List<Casa> porEfetivo = new ArrayList<>(todasAsCasas);
        Comparator<Casa> comparador = Comparator.comparingInt(Casa::getTotalSoldados);
        porEfetivo.sort(comparador.reversed().thenComparing(Casa::getNome, String.CASE_INSENSITIVE_ORDER));

        Casa maiorExercito = porEfetivo.isEmpty() || porEfetivo.get(0).getTotalSoldados() == 0
                ? null : porEfetivo.get(0);

        Casa maisPersonagens = null;
        for (Casa casa : todasAsCasas) {
            int membros = casa.getMembros().size();
            if (membros > 0 && (maisPersonagens == null || membros > maisPersonagens.getMembros().size())) {
                maisPersonagens = casa;
            }
        }

        List<Casa> semExercito = new ArrayList<>();
        for (Casa casa : todasAsCasas) {
            if (casa.getUnidades().isEmpty()) {
                semExercito.add(casa);
            }
        }

        double media = todasAsCasas.isEmpty() ? 0 : (double) totalSoldados / todasAsCasas.size();

        return new Indicadores(todasAsCasas.size(), todosOsPersonagens.size(), todasAsUnidades.size(),
                totalSoldados, media, maiorExercito, maisPersonagens, semExercito, semCasa, porEfetivo,
                porTipo, porFuncao);
    }
}
