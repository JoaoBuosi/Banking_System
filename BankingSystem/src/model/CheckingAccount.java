package model;

import exception.InsufficientBalanceException;

/**
 * Conta corrente: permite saldo negativo até um limite de
 * cheque especial (overdraftLimit).
 */
public class CheckingAccount extends Account {

    private static final long serialVersionUID = 1L;
    private final double overdraftLimit;

    public CheckingAccount(String number, Client owner, double initialBalance, double overdraftLimit) {
        super(number, owner, initialBalance);
        this.overdraftLimit = overdraftLimit;
    }

    public double getOverdraftLimit() {
        return overdraftLimit;
    }

    @Override
    public void withdraw(double amount) throws InsufficientBalanceException {
        if (amount <= 0) {
            throw new IllegalArgumentException("O valor do saque deve ser positivo.");
        }
        double saldoAposSaque = balance - amount;
        if (saldoAposSaque < -overdraftLimit) {
            throw new InsufficientBalanceException(String.format(
                    "Saldo insuficiente. Saldo atual: R$ %.2f, limite de cheque especial: R$ %.2f",
                    balance, overdraftLimit));
        }
        balance = saldoAposSaque;
        registerTransaction(TransactionType.SAQUE, amount, "Saque em conta corrente");
    }

    @Override
    public String getType() {
        return "Conta Corrente";
    }
}
