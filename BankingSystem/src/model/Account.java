package model;

import exception.InsufficientBalanceException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Classe abstrata que define o comportamento comum a qualquer
 * tipo de conta bancária. Cada subclasse decide COMO o saque é
 * validado (polimorfismo) através da implementação de withdraw().
 */
public abstract class Account implements Serializable {

    private static final long serialVersionUID = 1L;

    protected final String number;
    protected final Client owner;
    protected double balance;
    protected final List<Transaction> history;

    protected Account(String number, Client owner, double initialBalance) {
        this.number = number;
        this.owner = owner;
        this.balance = initialBalance;
        this.history = new ArrayList<>();
    }

    public String getNumber() {
        return number;
    }

    public Client getOwner() {
        return owner;
    }

    public double getBalance() {
        return balance;
    }

    /**
     * Retorna o histórico como lista não modificável — quem quiser
     * percorrer usa um Iterator (ver BankService.printHistory).
     */
    public List<Transaction> getHistory() {
        return Collections.unmodifiableList(history);
    }

    /**
     * Depósito é igual para qualquer tipo de conta, então fica
     * implementado aqui na classe base (não precisa ser abstrato).
     */
    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("O valor do depósito deve ser positivo.");
        }
        balance += amount;
        history.add(new Transaction(TransactionType.DEPOSITO, amount, "Depósito em conta"));
    }

    /**
     * Cada subclasse define suas próprias regras de saque
     * (limite de cheque especial, impossibilidade de saldo negativo etc.)
     */
    public abstract void withdraw(double amount) throws InsufficientBalanceException;

    public void registerTransaction(TransactionType type, double amount, String description) {
        history.add(new Transaction(type, amount, description));
    }

    /**
     * Cada subclasse descreve o próprio tipo (polimorfismo).
     */
    public abstract String getType();

    @Override
    public String toString() {
        return String.format("Conta %s [%s] - Titular: %s - Saldo: R$ %.2f",
                number, getType(), owner.getName(), balance);
    }
}
