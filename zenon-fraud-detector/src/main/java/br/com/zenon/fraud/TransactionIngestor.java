package br.com.zenon.fraud;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class TransactionIngestor {

    public static final int MAX_LIMITE = 100_000;

    public List<Transaction> read(String fileName) {
        try {
            List<String> lines = Files.readAllLines(Path.of(fileName));
            return lines.stream()
                    .skip(1)
                    .limit(MAX_LIMITE)
                    .map(this::parseToTransaction)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .toList();
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler o arquivo: " + fileName, e);
        }
    }

    private Optional<Transaction> parseToTransaction(String line) {
        try {
            String[] chuncks = line.split(",");
            int step = Integer.parseInt(chuncks[0]);
            TransactionType type = TransactionType.valueOf(chuncks[1]);
            Transaction transaction = getTransaction(chuncks, step, type);
            return Optional.of(transaction);
        } catch (IllegalArgumentException e) {
            System.err.println("Erro ao fazer parse da linha: " + line + " | " + e);
            return Optional.empty();
        }

    }

    private Transaction getTransaction(String[] chuncks, int step, TransactionType type) {
        if (Objects.isNull(chuncks[2]) || chuncks[2].isEmpty()) {
            throw new IllegalArgumentException("O valor de amount não pode ser nulo nem vazio");
        }
        BigDecimal amount = new BigDecimal(chuncks[2]);
        TransactionCustomer origin = new TransactionCustomer(chuncks[3], new BigDecimal(chuncks[4]), new BigDecimal(chuncks[5]));
        TransactionCustomer recipient = new TransactionCustomer(chuncks[6], new BigDecimal(chuncks[7]), new BigDecimal(chuncks[8]));
        boolean isFraud = "1".equals(chuncks[9]);
        boolean isFlaggedFraud = "1".equals(chuncks[9]);
        return new Transaction(step, type, amount, origin, recipient, isFraud, isFlaggedFraud);
    }
}
