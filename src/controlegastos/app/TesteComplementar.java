package controlegastos.app;

import java.time.LocalDate;

import controlegastos.modelo.Conta;
import controlegastos.modelo.Titular;
import controlegastos.modelo.Transacao;
import controlegastos.modelo.Receita;
import controlegastos.modelo.Despesa;
import controlegastos.modelo.Categoria;

import controlegastos.excecoes.ControleGastosException;
import controlegastos.excecoes.ValorInvalidoException;
import controlegastos.excecoes.NomeInvalidoOuNuloException;
import controlegastos.excecoes.CategoriaNaoDefinidaException;

public class TesteComplementar {

    public static void main(String[] args) {

        Titular titular = new Titular("Titular Teste");
        Conta conta = new Conta(titular);

        LocalDate data = LocalDate.now();

        System.out.println("===== TESTES COMPLEMENTARES =====");

        try {

            // Inicialização da conta com R$ 100,00
            Transacao receita = new Receita(
                    "Empresa Teste",
                    "Pagamento",
                    100.00,
                    data,
                    Categoria.SALARIOS);

            conta.inserir(receita);

            // T1: valor igual a zero
            try {

                conta.inserir(new Despesa(
                        "Mercado", "Compra", 0.00,
                        data, Categoria.ALIMENTACAO));

                verificar("T1 - Valor zero", false);

            } catch (ControleGastosException e) {

                verificar("T1 - Valor zero",
                        e instanceof ValorInvalidoException
                        && estadoOriginal(conta, receita));
            }

            // T2: nome nulo
            try {

                conta.inserir(new Despesa(
                        null, "Compra", 10.00,
                        data, Categoria.ALIMENTACAO));

                verificar("T2 - Nome nulo", false);

            } catch (ControleGastosException e) {

                verificar("T2 - Nome nulo",
                        e instanceof NomeInvalidoOuNuloException
                        && estadoOriginal(conta, receita));
            }

            // T3: nome contendo somente espaços
            try {

                conta.inserir(new Despesa(
                        "   ", "Compra", 10.00,
                        data, Categoria.ALIMENTACAO));

                verificar("T3 - Nome com espaços", false);

            } catch (ControleGastosException e) {

                verificar("T3 - Nome com espaços",
                        e instanceof NomeInvalidoOuNuloException
                        && estadoOriginal(conta, receita));
            }

            // T4: descrição vazia
            try {

                conta.inserir(new Despesa(
                        "Mercado", "", 10.00,
                        data, Categoria.ALIMENTACAO));

                verificar("T4 - Descrição vazia", false);

            } catch (ControleGastosException e) {

                verificar("T4 - Descrição vazia",
                        e instanceof NomeInvalidoOuNuloException
                        && estadoOriginal(conta, receita));
            }

            // T5: nome vazio e valor negativo
            try {

                conta.inserir(new Despesa(
                        "", "Compra", -10.00,
                        data, Categoria.ALIMENTACAO));

                verificar("T5 - Prioridade do nome", false);

            } catch (ControleGastosException e) {

                verificar("T5 - Prioridade do nome",
                        e instanceof NomeInvalidoOuNuloException
                        && estadoOriginal(conta, receita));
            }

            // T6: categoria incompatível e valor negativo
            try {

                conta.inserir(new Receita(
                        "Empresa", "Pagamento", -10.00,
                        data, Categoria.LUZ));

                verificar("T6 - Prioridade da categoria", false);

            } catch (ControleGastosException e) {

                verificar("T6 - Prioridade da categoria",
                        e instanceof CategoriaNaoDefinidaException
                        && estadoOriginal(conta, receita));
            }

            // T7: despesa exatamente igual ao saldo
            Despesa despesa = new Despesa(
                    "Mercado",
                    "Compra",
                    100.00,
                    data,
                    Categoria.ALIMENTACAO);

            conta.inserir(despesa);

            verificar("T7 - Despesa igual ao saldo",
                    conta.getSaldo() == 0.00
                    && conta.getQuantidadeTransacoes() == 2);

            // Guarda o identificador antes da remoção
            int idRemovido = despesa.getIdentificador();

            // T8: remoção de uma despesa
            conta.remover(idRemovido);

            verificar("T8 - Remoção de despesa",
                    estadoOriginal(conta, receita));

            // T9: não reaproveitamento de identificadores
            Despesa novaDespesa = new Despesa(
                    "Padaria",
                    "Compra de pão",
                    20.00,
                    data,
                    Categoria.ALIMENTACAO);

            conta.inserir(novaDespesa);

            verificar("T9 - Identificador sequencial",
                    novaDespesa.getIdentificador() == idRemovido + 1
                    && conta.getSaldo() == 80.00
                    && conta.getQuantidadeTransacoes() == 2);

            System.out.println("\n===== EXTRATO FINAL =====");

            conta.imprimirExtrato();

        } catch (ControleGastosException e) {

            System.out.println("Erro inesperado: " + e.getMessage());
        }
    }

    // Verifica se a conta mantém seu estado original
    private static boolean estadoOriginal(
            Conta conta, Transacao receita) {

        return conta.getSaldo() == 100.00
                && conta.getQuantidadeTransacoes() == 1
                && conta.getTransacao(0) == receita;
    }

    // Apresenta o resultado de cada teste
    private static void verificar(String teste, boolean resultado) {

        if (resultado) {
            System.out.println(teste + ": APROVADO");
        } else {
            System.out.println(teste + ": REPROVADO");
        }
    }
}