package westeros.exception;

/* Campo obrigatório vazio ou valor inválido */
public class ValidacaoException extends RegraDeNegocioException {

    private static final long serialVersionUID = 1L;

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
