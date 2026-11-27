package controlegastos.excecoes;

// Exceção para valores de transações inválidos
public class ValorInvalidoException extends ControleGastosException {

    public ValorInvalidoException(String mensagem) {
        super(mensagem);
    }
}