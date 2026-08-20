package model;

import exception.InsufficientBalanceException;

/**
 * Conta poupança: não permite saldo negativo, mas rende juros
 * periodicamente (implementa a interface Rendavel).
 */
public class SavingsAccount extends Account implements Rendavel {

    private static final long serialVersionUID = 1L;
    private final double interestRate; // taxa mensal, ex: 0.005 = 0.5%

    public SavingsAccount(String number, Client owner, double initialBalance, double interestRate) {
        super(number, owner, initialBalance);
        this.interestRate = interestRate;
    }

    public double getInterestRate() {
        return interestRate;
    }

    @Override
    public void withdraw(double amount) throws InsufficientBalanceException {
        if (amount <= 0) {
            throw new IllegalArgumentException("O valor do saque deve ser positivo.");
        }
        if (amount > balance) {
            throw new InsufficientBalanceException(String.format(
                    "Saldo insuficiente. Saldo atual: R$ %.2f", balance));
        }
        balance -= amount;
        registerTransaction(TransactionType.SAQUE, amount, "Saque em conta poupança");
    }

    @Override
    public double aplicarRendimento() {
        double juros = balance * interestRate;
        balance += juros;
        registerTransaction(TransactionType.RENDIMENTO, juros, "Rendimento mensal aplicado");
        return juros;
    }

    @Override
    public String getType() {
        return "Conta Poupança";
    }
}
