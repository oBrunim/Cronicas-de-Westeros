package westeros.service;

import java.util.List;
import java.util.Map;
import westeros.model.Casa;
import westeros.model.Funcao;
import westeros.model.TipoUnidade;

/* Retrato dos números gerais do reino. Os campos {@code casaMaior...} podem ser nulos. */
public record Indicadores(
        int totalCasas,
        int totalPersonagens,
        int totalUnidades,
        int totalSoldados,
        double mediaSoldadosPorCasa,
        Casa casaMaiorExercito,
        Casa casaMaisPersonagens,
        List<Casa> casasSemExercito,
        int personagensSemCasa,
        List<Casa> casasPorEfetivo,
        Map<TipoUnidade, Integer> efetivoPorTipo,
        Map<Funcao, Integer> personagensPorFuncao) {
}
