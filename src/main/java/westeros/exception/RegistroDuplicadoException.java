package westeros.exception;

/* Tentativa de cadastrar um registro que viola uma unicidade */
public class RegistroDuplicadoException extends RegraDeNegocioException {

    private static final long serialVersionUID = 1L;

    public RegistroDuplicadoException(String mensagem) {
        super(mensagem);
    }
}
