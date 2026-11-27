package controlegastos.servico;

import java.math.BigDecimal;
import java.util.Locale;

import controlegastos.modelo.Conta;
import controlegastos.modelo.Transacao;
import controlegastos.modelo.Categoria;

// Implementação da interface Imprimivel
public class Extrato implements Imprimivel {

    private final Conta conta;

    public Extrato(Conta conta) {
        this.conta = conta;
    }

    // Sobrescrita do método da interface
    @Override
    public void imprimir() {
        imprimir(null);
    }

    // Polimorfismo por sobrecarga: extrato por categoria
    public void imprimir(Categoria categoria) {

        BigDecimal saldoAcumulado = BigDecimal.ZERO;

        System.out.println();
        System.out.println("========== EXTRATO ==========");
        System.out.println("Titular: " + conta.getTitular().getNome());

        if (categoria != null) {
            System.out.println("Filtro: " + categoria.getNome());
        }

        System.out.println();

        System.out.printf(
                "%-5s %-10s %-28s %-20s %14s %14s%n",
                "ID", "Tipo", "Nome", "Categoria",
                "Valor (R$)", "Saldo (R$)");

        System.out.println(
                "------------------------------------------------"
                + "-----------------------------------------------");

        // Percorre as transações na ordem de registro
        for (int i = 0; i < conta.getQuantidadeTransacoes(); i++) {

            // Polimorfismo por inclusão
            Transacao transacao = conta.getTransacao(i);

            BigDecimal efeito = BigDecimal.valueOf(
                    transacao.calcularEfeitoSaldo());

            // Calcula o saldo acumulado
            saldoAcumulado = saldoAcumulado.add(efeito);

            // Exibe todas as transações ou apenas a categoria escolhida
            if (categoria == null
                    || transacao.getCategoria() == categoria) {

                System.out.printf(
                        "%-5d %-10s %-28s %-20s %14s %14s%n",
                        transacao.getIdentificador(),
                        transacao.getTipo(),
                        transacao.getNome(),
                        transacao.getCategoria().getNome(),
                        formatarEfeito(efeito),
                        formatarValor(saldoAcumulado));
            }
        }

        System.out.println(
                "------------------------------------------------"
                + "-----------------------------------------------");

        System.out.println(
                "SALDO FINAL: R$ " + formatarValor(saldoAcumulado));
    }

    // Método estático auxiliar para formatação monetária
    private static String formatarValor(BigDecimal valor) {

        return String.format(
                Locale.forLanguageTag("pt-BR"),
                "%,.2f", valor);
    }

    // Método estático auxiliar para exibir o sinal do valor
    private static String formatarEfeito(BigDecimal valor) {

        return String.format(
                Locale.forLanguageTag("pt-BR"),
                "%+,.2f", valor);
    }
}