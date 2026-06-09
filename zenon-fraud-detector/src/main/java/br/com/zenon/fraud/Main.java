package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Main {
    void main() {
        Transaction t1 = new Transaction(
                1,
                TransactionType.PAYMENT,
                new BigDecimal("9839.64"),
                new TransactionCustomer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
                new TransactionCustomer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0")),
                false,
                false
        );
        Transaction t2 = new Transaction(
                743,
                TransactionType.CASH_OUT,
                new BigDecimal("850002.52"),
                new TransactionCustomer("C1280323807", new BigDecimal("850002.52"), new BigDecimal("0.0")),
                new TransactionCustomer("C873221189", new BigDecimal("6510099.11"), new BigDecimal("7360101.63")),
                true,
                false
        );

        IO.println(t1);
        IO.println(t2);

        IO.println("--------------------------------------------------------------");
        TransactionIngestor transactionIngestor = new TransactionIngestor();
        List<Transaction> transactionsBadData = transactionIngestor.read("data/paysim_with_bad_data.csv");
        IO.println(transactionsBadData.size());
        transactionsBadData.forEach(IO::println);

        IO.println("--------------------------------------------------------------");
        List<Transaction> transactions = transactionIngestor.read("data/PS_20174392719_1491204439457_log.csv");
        FraudAnalyzer fraudAnalyzer = new FraudAnalyzer(transactions);

        long fraudsCount = fraudAnalyzer.countFruads();
        IO.println("1. Total de fraudes: %d".formatted(fraudsCount));

        List<BigDecimal> highestFraudAmouts = fraudAnalyzer.findHighestFraudAmouts(3);
        IO.println("2. Top 3 Fruades de maior valor: ");
        highestFraudAmouts.forEach(amount -> IO.println("%.2f".formatted(amount)));

        List<String> suspiciosCustomerNames = fraudAnalyzer.findTopSuspiciousClients(5);
        IO.println("3. Clientes Suspeitos: ");
        suspiciosCustomerNames.forEach(IO::println);

        BigDecimal totalFraudLoss = fraudAnalyzer.calculatFraudLoss();
        IO.println("4. Prejuizo Total: " + "%.2f".formatted(totalFraudLoss));

        Map<TransactionType, Long> fraudCountByType = fraudAnalyzer.countFraudsByType();
        IO.println("5. Fraudes por Tipo: ");
        fraudCountByType.forEach((tipo, contador) -> IO.println("- %s: %d".formatted(tipo, contador)));

        IO.println("--------------------------------------------------------------");
        TransactionRepository transactionRepository;
        transactionRepository = new TransactionListRepository(transactions);
        String notFoundOriginName = "C12345";
        Optional<Transaction> transactionNotFound = transactionRepository.findByOriginName(notFoundOriginName);
        transactionNotFound.ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada: " + notFoundOriginName));


        String existingOriginName = "C1868032458";

        long startTime = System.nanoTime();
        transactionRepository.findByOriginName(existingOriginName).ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada: " + existingOriginName));
        long endTime = System.nanoTime();
        IO.println("Tempo de busca - List (ms): " + (endTime - startTime) / 1_000_000.0);

        transactionRepository = new TransactionMapRepository(transactions);
        startTime = System.nanoTime();
        transactionRepository.findByOriginName(existingOriginName).ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada: " + existingOriginName));
        endTime = System.nanoTime();
        IO.println("Tempo de busca - Map (ms): " + (endTime - startTime) / 1_000_000.0);
    }
}
