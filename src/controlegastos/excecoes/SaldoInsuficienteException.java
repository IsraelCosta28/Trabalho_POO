package controlegastos.excecoes;

// Exceção para operações que deixariam o saldo negativo
public class SaldoInsuficienteException extends ControleGastosException {

    public SaldoInsuficienteException(String mensagem) {
        super(mensagem);
    }
}