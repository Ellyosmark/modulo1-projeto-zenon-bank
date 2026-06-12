package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.util.List;

public class DBMain {
    void main() {
        ConnectionFactory.getConnection();
        IO.println("Conexão com o BD criada com sucesso! \uD83D\uDE00");

        var repository = new TransactionSqlRepository();

        var transactionIngestor = new TransactionIngestor();
        long startTime = System.nanoTime();

        List<Transaction> transactions = transactionIngestor.read("data/PS_20174392719_1491204439457_log.csv");
        IO.println("Total de Transações: " + transactions.size());

        IO.println("Iniciando a inserção de transações no BD...");

        transactions.forEach(repository::save);
        long endTime = System.nanoTime();
        IO.println("Tempo de inserção no BD (ms): " + (endTime - startTime) / 1_000_000.0);

        repository.findByOriginName("C1231006815").ifPresentOrElse(
                IO::println, () -> IO.println("Transação não encontrada para origin: C1000001")
        );
    }
}
