package controlegastos.modelo;

import java.time.LocalDate;
import controlegastos.excecoes.ControleGastosException;

// Herança simples: Despesa herda de Transacao
public class Despesa extends Transacao {

    // Construtor
    public Despesa(String nome, String descricao,
            double valor, LocalDate data, Categoria categoria)
            throws ControleGastosException {

        super(nome, descricao, valor, data,
                categoria, TipoTransacao.DESPESA);
    }

    // Polimorfismo por sobrescrita
    @Override
    public double calcularEfeitoSaldo() {
        return -getValor();
    }
}