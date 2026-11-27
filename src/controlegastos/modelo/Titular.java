package controlegastos.modelo;

// Classe responsável por representar o proprietário da conta
public class Titular {

    private final String nome;

    public Titular(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }
}