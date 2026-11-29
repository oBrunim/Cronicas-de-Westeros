package westeros.exception;

/* Exclusão bloqueada por registros associados */
public class ExclusaoNaoPermitidaException extends RegraDeNegocioException {

    private static final long serialVersionUID = 1L;

    public ExclusaoNaoPermitidaException(String mensagem) {
        super(mensagem);
    }
}
