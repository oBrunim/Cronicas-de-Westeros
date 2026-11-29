package westeros.util;

import westeros.exception.ValidacaoException;

/* Regras de validação reutilizadas pelo modelo e pelos serviços. */
public final class Validador {

    private Validador() {
    }

    /* Devolve o texto aparado ou lança {@link ValidacaoException} se estiver vazio. */
    public static String textoObrigatorio(String valor, String rotulo) {
        String limpo = Texto.aparar(valor);
        if (limpo.isEmpty()) {
            throw new ValidacaoException("O campo \"" + rotulo + "\" é obrigatório.");
        }
        return limpo;
    }

    public static String textoOpcional(String valor) {
        return Texto.aparar(valor);
    }

    public static <T> T objetoObrigatorio(T valor, String mensagem) {
        if (valor == null) {
            throw new ValidacaoException(mensagem);
        }
        return valor;
    }

    public static int inteiroPositivo(int valor, String mensagem) {
        if (valor <= 0) {
            throw new ValidacaoException(mensagem);
        }
        return valor;
    }
}
