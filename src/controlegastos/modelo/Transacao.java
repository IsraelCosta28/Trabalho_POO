package controlegastos.modelo;

import java.time.LocalDate;

import controlegastos.excecoes.ControleGastosException;
import controlegastos.excecoes.NomeInvalidoOuNuloException;
import controlegastos.excecoes.CategoriaNaoDefinidaException;
import controlegastos.excecoes.ValorInvalidoException;

// Superclasse abstrata de Receita e Despesa
public abstract class Transacao {

    // ID entre transações
    private static int proximoId = 1;

    // Atributos de instância
    private int identificador;
    private final String nome;
    private final String descricao;
    private final double valor;
    private final LocalDate data;
    private final Categoria categoria;
    private final TipoTransacao tipo;

    // Construtor protegido
    protected Transacao(String nome, String descricao,
            double valor, LocalDate data,
            Categoria categoria, TipoTransacao tipo)
            throws ControleGastosException {

        // Validação 1: nome e descrição
        if (nome == null || nome.isBlank()) {
            throw new NomeInvalidoOuNuloException(
                    "O nome não pode ser nulo ou vazio.");
        }

        if (descricao == null || descricao.isBlank()) {
            throw new NomeInvalidoOuNuloException(
                    "A descrição não pode ser nula ou vazia.");
        }

        // Validação 2: categoria
        if (categoria == null) {
            throw new CategoriaNaoDefinidaException(
                    "A transação deve possuir uma categoria.");
        }

        if (categoria.getTipo() != tipo) {
            throw new CategoriaNaoDefinidaException(
                    "Categoria incompatível com o tipo da transação.");
        }

        // Validação 3: valor
        if (valor <= 0 || !Double.isFinite(valor)) {
            throw new ValorInvalidoException(
                    "O valor da transação deve ser positivo e finito.");
        }

        // Inicialização dos atributos após as validações
        this.nome = nome;
        this.descricao = descricao;
        this.valor = valor;
        this.data = data;
        this.categoria = categoria;
        this.tipo = tipo;

        this.identificador = 0;
    }

    // Acesso de pacote
    void gerarIdentificador() {
        if (identificador == 0) {
            identificador = proximoId;
            proximoId++;
        }
    }

    // Preserva o identificador durante uma atualização
    void preservarIdentificador(int identificador) {
        this.identificador = identificador;
    }

    public int getIdentificador() {
        return identificador;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getValor() {
        return valor;
    }

    public LocalDate getData() {
        return data;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public TipoTransacao getTipo() {
        return tipo;
    }

    // Método abstrato
    public abstract double calcularEfeitoSaldo();
}