package model;

/**
 * Tipos de transação que podem aparecer no histórico de uma conta.
 * Usar um enum aqui evita "strings mágicas" espalhadas pelo código.
 */
public enum TransactionType {
    DEPOSITO,
    SAQUE,
    TRANSFERENCIA_ENVIADA,
    TRANSFERENCIA_RECEBIDA,
    RENDIMENTO
}
