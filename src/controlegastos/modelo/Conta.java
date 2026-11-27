package controlegastos.modelo;

import java.math.BigDecimal;
import controlegastos.servico.Imprimivel;
import controlegastos.servico.Extrato;
import controlegastos.servico.Repositorio;
import controlegastos.excecoes.SaldoInsuficienteException;

// Classe responsável pelo gerenciamento da conta
public class Conta {

    private final Titular titular;
    private BigDecimal saldo;
    private final Repositorio<Transacao> transacoes;

    public Conta(Titular titular) {
        if (titular == null) {
            throw new IllegalArgumentException(
                    "A conta deve possuir um titular.");
        }

        this.titular = titular;
        this.saldo = BigDecimal.ZERO;
        this.transacoes = new Repositorio<Transacao>();
    }

    // Inserção de uma transação
    public void inserir(Transacao transacao)
            throws SaldoInsuficienteException {

        validarNovaTransacao(transacao);

        // Calcula o saldo antes de modificar a conta
        BigDecimal novoSaldo = saldo.add(
                BigDecimal.valueOf(transacao.calcularEfeitoSaldo()));

        validarSaldo(novoSaldo);

        // Efetiva a operação somente após a validação
        transacao.gerarIdentificador();
        transacoes.adicionar(transacao);
        saldo = novoSaldo;
    }

    // Atualização de uma transação existente
    public void atualizar(int identificador, Transacao novaTransacao)
            throws SaldoInsuficienteException {

        validarNovaTransacao(novaTransacao);

        int indice = buscarIndice(identificador);

        Transacao antigaTransacao = transacoes.consultar(indice);

        // Desfaz o efeito antigo e aplica o novo
        BigDecimal novoSaldo = saldo.subtract(
                BigDecimal.valueOf(antigaTransacao.calcularEfeitoSaldo()));

        novoSaldo = novoSaldo.add(
                BigDecimal.valueOf(novaTransacao.calcularEfeitoSaldo()));

        validarSaldo(novoSaldo);

        // Preserva o identificador e a posição original
        novaTransacao.preservarIdentificador(identificador);

        transacoes.atualizar(indice, novaTransacao);
        saldo = novoSaldo;
    }

    // Remoção de uma transação existente
    public void remover(int identificador)
            throws SaldoInsuficienteException {

        int indice = buscarIndice(identificador);

        Transacao transacao = transacoes.consultar(indice);

        // Desfaz o efeito da transação
        BigDecimal novoSaldo = saldo.subtract(
                BigDecimal.valueOf(transacao.calcularEfeitoSaldo()));

        validarSaldo(novoSaldo);

        // Efetiva a remoção somente após a validação
        transacoes.remover(indice);
        saldo = novoSaldo;
    }

    // Verifica se o saldo resultante seria negativo
    private void validarSaldo(BigDecimal novoSaldo)
            throws SaldoInsuficienteException {

        if (novoSaldo.signum() < 0) {
            throw new SaldoInsuficienteException(
                    "Saldo insuficiente. Saldo disponível: R$ "
                    + saldo.toPlainString()
                    + ". A operação resultaria em R$ "
                    + novoSaldo.toPlainString());
        }
    }

    // Impede o registro repetido de um mesmo objeto
    private void validarNovaTransacao(Transacao transacao) {

        if (transacao == null) {
            throw new IllegalArgumentException(
                    "A transação não pode ser nula.");
        }

        if (transacao.getIdentificador() != 0) {
            throw new IllegalArgumentException(
                    "A transação já recebeu um identificador.");
        }
    }

    // Localiza uma transação pelo identificador
    private int buscarIndice(int identificador) {

        int indice = transacoes.buscarIndicePorId(identificador);

        if (indice == -1) {
            throw new IllegalArgumentException(
                    "Transação não encontrada. ID: " + identificador);
        }

        return indice;
    }

    // Consulta o titular da conta
    public Titular getTitular() {
        return titular;
    }

    // Consulta o saldo atual
    public double getSaldo() {
        return saldo.doubleValue();
    }

    // Consulta a quantidade de transações
    public int getQuantidadeTransacoes() {
        return transacoes.tamanho();
    }

    // Consulta uma transação pela posição na lista
    public Transacao getTransacao(int indice) {
        return transacoes.consultar(indice);
    }
    
    // Emite o extrato utilizando uma referência da interface
    public void imprimirExtrato() {

        Imprimivel extrato = new Extrato(this);

        extrato.imprimir();
    }
}