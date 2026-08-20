package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Representa um lançamento no extrato de uma conta.
 * É um objeto imutável: uma vez criado, seus dados não mudam
 * (boa prática para registros históricos).
 */
public class Transaction implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final TransactionType type;
    private final double amount;
    private final String description;
    private final LocalDateTime date;

    public Transaction(TransactionType type, double amount, String description) {
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.date = LocalDateTime.now();
    }

    public TransactionType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getDate() {
        return date;
    }

    @Override
    public String toString() {
        return String.format("[%s] %-22s R$ %10.2f  (%s)",
                date.format(FORMATTER), type, amount, description);
    }
}
