package controlegastos.excecoes;

// Exceção para nomes ou descrições inválidos
public class NomeInvalidoOuNuloException extends ControleGastosException {

    public NomeInvalidoOuNuloException(String mensagem) {
        super(mensagem);
    }
}