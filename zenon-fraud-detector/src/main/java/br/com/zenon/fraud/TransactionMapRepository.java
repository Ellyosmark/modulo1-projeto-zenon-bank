package br.com.zenon.fraud;

import jdk.jshell.spi.ExecutionControl;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class TransactionMapRepository implements TransactionRepository {

    private final Map<String, Transaction> transactionsByOriginName;

    public TransactionMapRepository(List<Transaction> transactions) {
        transactionsByOriginName = transactions
                .stream()
                .collect(Collectors.toMap(
                        transaction -> transaction.origen().name(), Function.identity())
                );
    }

    @Override
    public void save(Transaction transaction) {
        transactionsByOriginName.putIfAbsent(transaction.origen().name(), transaction);
    }

    @Override
    public void saveAll(List<Transaction> transactions) {
        try {
            throw new ExecutionControl.NotImplementedException("Não Implementado");
        } catch (ExecutionControl.NotImplementedException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Transaction> findByOriginName(String originName) {
        return Optional.ofNullable(transactionsByOriginName.get(originName));
    }
}
