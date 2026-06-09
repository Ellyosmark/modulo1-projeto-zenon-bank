package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.util.Objects;

public record TransactionCustomer(String name, BigDecimal oldbalance, BigDecimal newbalance) {
    public TransactionCustomer {
        if (Objects.isNull(name) || name.isEmpty()) throw new IllegalArgumentException("O name não pode ser nulo ou vazio");
        if (oldbalance.signum() < 0) throw new IllegalArgumentException("O valor de oldBalance não pode ser negativo");
        if (newbalance.signum() < 0) throw new IllegalArgumentException("O valor de newbalance não pode ser negativo");
    }
}
