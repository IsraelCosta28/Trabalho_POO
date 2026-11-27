package controlegastos.modelo;

import java.time.LocalDate;
import controlegastos.excecoes.ControleGastosException;

public class Receita extends Transacao {

    public Receita(String nome, String descricao,
            double valor, LocalDate data, Categoria categoria)
            throws ControleGastosException {

        super(nome, descricao, valor, data,
                categoria, TipoTransacao.RECEITA);
    }

    @Override
    public double calcularEfeitoSaldo() {
        return getValor();
    }
}