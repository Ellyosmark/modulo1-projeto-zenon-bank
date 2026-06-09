package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class FraudAnalyzer {
    private final List<Transaction> fraudsList;

    public FraudAnalyzer(List<Transaction> fraudsList) {
        this.fraudsList = fraudsList;
    }

    public long countFruads() {
        return fraudsList
                .stream()
                .filter(Transaction::isFraud)
                .count();
    }

    public List<BigDecimal> findHighestFraudAmouts(int limit) {
        return fraudsList
                .stream()
                .filter(Transaction::isFraud)
                .sorted(Comparator.comparing(Transaction::amount).reversed())
                .map(Transaction::amount)
                .limit(limit)
                .toList();
    }

    public List<String> findTopSuspiciousClients(int limit) {
        return fraudsList
                .stream()
                .filter(Transaction::isFraud)
                .sorted(Comparator.comparing(Transaction::amount).reversed())
                .limit(limit)
                .map(transaction -> transaction.origen().name())
                .toList();
    }

    public BigDecimal calculatFraudLoss() {
        return fraudsList
                .stream()
                .filter(Transaction::isFraud)
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<TransactionType, Long> countFraudsByType() {
        return fraudsList
                .stream()
                .filter(Transaction::isFraud)
                .collect(Collectors.groupingBy(Transaction::type, Collectors.counting()));
    }
}
