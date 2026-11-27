package controlegastos.app;

import java.time.LocalDate;
import java.util.Locale;
import controlegastos.modelo.Conta;
import controlegastos.modelo.Titular;
import controlegastos.modelo.Receita;
import controlegastos.modelo.Despesa;
import controlegastos.modelo.Categoria;
import controlegastos.servico.Extrato;
import controlegastos.excecoes.ControleGastosException;

public class Main {

    public static void main(String[] args) {

        // Criação dos objetos
        Titular titular = new Titular("Maria Souza");
        Conta conta = new Conta(titular);

        LocalDate data = LocalDate.now();

        try {

            // Executa as operações válidas
            executarOperacoesValidas(conta, data);

            // Executa as sete situações de exceção
            executarExcecoes(conta, data);

            // Imprime o extrato após as tentativas inválidas
            System.out.println("\nEXTRATO APÓS AS EXCEÇÕES");
            conta.imprimirExtrato();

            // Confere o saldo final
            conferirSaldoFinal(conta);

        } catch (ControleGastosException e) {

            System.out.println("Erro inesperado: " + e.getMessage());
        }
    }

    private static void executarOperacoesValidas(
            Conta conta, LocalDate data)
            throws ControleGastosException {

        System.out.println("===== SISTEMA DE CONTROLE DE GASTOS =====");

        // Polimorfismo por coerção:
        int salario = 3500;

        // Transação 1: receita
        conta.inserir(new Receita(
                "Empresa Alfa Ltda.",
                "Salário mensal",
                salario,
                data,
                Categoria.SALARIOS));

        // Transação 2: despesa
        conta.inserir(new Despesa(
                "Companhia de Energia",
                "Conta de luz",
                180.50,
                data,
                Categoria.LUZ));

        // Transação 3: despesa
        conta.inserir(new Despesa(
                "Supermercado Bom Preço",
                "Compra de alimentos",
                650.00,
                data,
                Categoria.ALIMENTACAO));

        // Transação 4: receita
        conta.inserir(new Receita(
                "João Silva (cliente)",
                "Pagamento de serviços",
                800.00,
                data,
                Categoria.HONORARIOS));

        // Transação 5: despesa
        conta.inserir(new Despesa(
                "Operadora Conecta",
                "Conta de telefone",
                119.90,
                data,
                Categoria.COMUNICACOES));

        // Primeiro extrato
        System.out.println("\nEXTRATO APÓS AS INSERÇÕES");
        conta.imprimirExtrato();

        // Atualização da transação 3
        System.out.println("\nAtualizando a transação 3...");

        conta.atualizar(3, new Despesa(
                "Supermercado Bom Preço",
                "Compra de alimentos",
                700.00,
                data,
                Categoria.ALIMENTACAO));

        // Remoção da transação 4
        System.out.println("Removendo a transação 4...");

        conta.remover(4);

        // Segundo extrato
        System.out.println("\nEXTRATO APÓS ATUALIZAÇÃO E REMOÇÃO");
        conta.imprimirExtrato();

        // Polimorfismo por sobrecarga
        System.out.println("\nEXTRATO FILTRADO POR CATEGORIA");

        Extrato extrato = new Extrato(conta);
        extrato.imprimir(Categoria.LUZ);
    }

    // Situações de exceção
    private static void executarExcecoes(
            Conta conta, LocalDate data) {

        System.out.println("\n===== TESTES DE EXCEÇÕES =====");

        // E1: despesa superior ao saldo disponível
        try {

            conta.inserir(new Despesa(
                    "Concessionária Veloz",
                    "Compra de veículo",
                    5000.00,
                    data,
                    Categoria.TRANSPORTE));

            System.out.println("E1: FALHA - operação aceita.");

        } catch (ControleGastosException e) {
            mostrarExcecao("E1", e, conta);
        }

        // E2: valor negativo
        try {

            conta.inserir(new Despesa(
                    "Padaria Pão Quente",
                    "Compra de alimentos",
                    -50.00,
                    data,
                    Categoria.ALIMENTACAO));

            System.out.println("E2: FALHA - operação aceita.");

        } catch (ControleGastosException e) {
            mostrarExcecao("E2", e, conta);
        }

        // E3: nome vazio
        try {

            conta.inserir(new Despesa(
                    "",
                    "Compra",
                    20.00,
                    data,
                    Categoria.ALIMENTACAO));

            System.out.println("E3: FALHA - operação aceita.");

        } catch (ControleGastosException e) {
            mostrarExcecao("E3", e, conta);
        }

        // E4: transação sem categoria
        try {

            conta.inserir(new Despesa(
                    "Farmácia Vida",
                    "Compra de medicamentos",
                    40.00,
                    data,
                    null));

            System.out.println("E4: FALHA - operação aceita.");

        } catch (ControleGastosException e) {
            mostrarExcecao("E4", e, conta);
        }

        // E5: receita com categoria de despesa
        try {

            conta.inserir(new Receita(
                    "Empresa Exemplo",
                    "Pagamento recebido",
                    100.00,
                    data,
                    Categoria.LUZ));

            System.out.println("E5: FALHA - operação aceita.");

        } catch (ControleGastosException e) {
            mostrarExcecao("E5", e, conta);
        }

        // E6: remoção de receita que deixaria o saldo negativo
        try {

            conta.remover(1);

            System.out.println("E6: FALHA - operação aceita.");

        } catch (ControleGastosException e) {
            mostrarExcecao("E6", e, conta);
        }

        // E7: atualização que deixaria o saldo negativo
        try {

            conta.atualizar(2, new Despesa(
                    "Companhia de Energia",
                    "Conta de luz",
                    9000.00,
                    data,
                    Categoria.LUZ));

            System.out.println("E7: FALHA - operação aceita.");

        } catch (ControleGastosException e) {
            mostrarExcecao("E7", e, conta);
        }
    }

    // Apresentando as exceções
    private static void mostrarExcecao(
            String caso, ControleGastosException e, Conta conta) {

        System.out.println("\n" + caso + " - Operação recusada");

        System.out.println("Exceção: "
                + e.getClass().getSimpleName());

        System.out.println("Mensagem: " + e.getMessage());

        System.out.printf(
                Locale.forLanguageTag("pt-BR"),
                "Saldo atual: R$ %,.2f%n",
                conta.getSaldo());
    }

    // Conferência do saldo 
    private static void conferirSaldoFinal(Conta conta) {

        double saldoEsperado = 2499.60;

        System.out.println("\n===== VERIFICAÇÃO FINAL =====");

        System.out.printf(
                Locale.forLanguageTag("pt-BR"),
                "Saldo esperado: R$ %,.2f%n",
                saldoEsperado);

        System.out.printf(
                Locale.forLanguageTag("pt-BR"),
                "Saldo obtido:   R$ %,.2f%n",
                conta.getSaldo());

        if (conta.getSaldo() == saldoEsperado) {

            System.out.println("RESULTADO: Saldo final correto!");

        } else {

            System.out.println("RESULTADO: Saldo final incorreto!");
        }
    }
}