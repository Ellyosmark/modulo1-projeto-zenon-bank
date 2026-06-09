package br.com.zenon.fraud;

import java.math.BigDecimal;

public record Transaction(
        int step,
        TransactionType type,
        BigDecimal amount,
        TransactionCustomer origen,
        TransactionCustomer recipient,
        boolean isFraud,
        boolean isFlaggedFraud
) {
    public Transaction {
        if (step <= 0) throw new IllegalArgumentException("O valor de step deve ser maior que 0");
        if (amount.signum() < 0) throw new IllegalArgumentException("O valor de amount não pode ser meno que 0");
    }
}
