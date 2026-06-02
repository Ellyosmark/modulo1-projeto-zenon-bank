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

}
