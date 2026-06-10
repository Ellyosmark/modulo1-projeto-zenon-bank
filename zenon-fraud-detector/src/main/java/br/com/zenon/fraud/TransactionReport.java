package br.com.zenon.fraud;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

public class TransactionReport {

    private record ReportTransaction(BigDecimal amount, boolean isFraud) {}

    public record Statistics(long totalTransactions, long totalFrauds, BigDecimal totalAmount) {

        private static final Statistics ZERO = new Statistics(0 , 0, BigDecimal.ZERO);

        private Statistics addReportTransaction(ReportTransaction rt) {
            return new Statistics(
                    totalTransactions + 1,
                    totalFrauds + (rt.isFraud ? 1 : 0),
                    totalAmount.add(rt.amount)
            );
        }

        private Statistics add(Statistics other) {
            return new Statistics(
                    totalTransactions + other.totalTransactions,
                    totalFrauds + other.totalFrauds,
                    totalAmount.add(other.totalAmount)
            );
        }
    }

    public Statistics generateReport(String fileName) {
        Path path = Path.of(fileName);
        try (Stream<String> lines = Files.lines(path)) {
            return lines
                    .skip(1)
                    .map(this::parseReportTransaction)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .reduce(Statistics.ZERO, Statistics::addReportTransaction, Statistics::add);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler o arquivo: " + fileName, e);
        }
    }

    private Optional<ReportTransaction> parseReportTransaction(String line) {
        try {
            String[] chuncks = line.split(",");
            int step = Integer.parseInt(chuncks[0]);
            TransactionType type = TransactionType.valueOf(chuncks[1]);
            ReportTransaction transaction = getTransaction(chuncks, step, type);
            return Optional.of(transaction);
        } catch (IllegalArgumentException e) {
            System.err.println("Erro ao fazer parse da linha: " + line + " | " + e);
            return Optional.empty();
        }

    }

    private ReportTransaction getTransaction(String[] chuncks, int step, TransactionType type) {
        if (Objects.isNull(chuncks[2]) || chuncks[2].isEmpty()) {
            throw new IllegalArgumentException("O valor de amount não pode ser nulo nem vazio");
        }
        BigDecimal amount = new BigDecimal(chuncks[2]);
        boolean isFraud = "1".equals(chuncks[9]);
        return new ReportTransaction(amount, isFraud);
    }
}
