package br.com.zenon.fraud;

import java.util.List;
import java.util.Optional;

public class TransactionListRepository implements TransactionRepository {

    private final List<Transaction> transactions;

    public TransactionListRepository(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    @Override
    public void save(Transaction transaction) {
        transactions.add(transaction);
    }

    @Override
    public Optional<Transaction> findByOriginName(String originName) {
        return transactions
                .stream()
                .filter(transaction -> transaction.origen().name().equals(originName))
                .findFirst();
    }
}
