package model;

/**
 * Interface para contas que podem render juros (ex: poupança).
 * Demonstra o uso de interfaces para definir um "contrato" de
 * comportamento que pode ser aplicado a diferentes tipos de conta.
 */
public interface Rendavel {

    /**
     * Aplica o rendimento sobre o saldo atual e retorna
     * o valor de juros creditado.
     */
    double aplicarRendimento();
}
