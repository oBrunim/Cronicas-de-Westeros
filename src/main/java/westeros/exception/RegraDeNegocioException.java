package westeros.exception;

/* Raiz das exceções de domínio. A camada de interface captura este tipo e
   apresenta a mensagem ao usuário.
*/
public class RegraDeNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
