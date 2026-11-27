package controlegastos.servico;

import java.util.ArrayList;
import controlegastos.modelo.Transacao;

// Polimorfismo paramétrico
public class Repositorio<T extends Transacao> {

    private final ArrayList<T> elementos;

    public Repositorio() {
        elementos = new ArrayList<T>();
    }

    // Adiciona um elemento ao repositório
    public void adicionar(T elemento) {
        elementos.add(elemento);
    }

    // Consulta de elementos pela posição
    public T consultar(int indice) {
        return elementos.get(indice);
    }

    // Substitui um elemento, mantendo sua posição
    public void atualizar(int indice, T elemento) {
        elementos.set(indice, elemento);
    }

    // Remove um elemento pela sua posição
    public void remover(int indice) {
        elementos.remove(indice);
    }

    // Retorna a quantidade de elementos
    public int tamanho() {
        return elementos.size();
    }

    // Procura a posição de uma transação pelo identificador
    public int buscarIndicePorId(int identificador) {

        for (int i = 0; i < elementos.size(); i++) {

            if (elementos.get(i).getIdentificador() == identificador) {
                return i;
            }
        }

        return -1;
    }
}