package br.com.zenon.fraud;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class EficientTransactionIngestor {

    public static final int MAX_LIMITE = 10_000;
    public static final int LINE_BATCH_SIZE = 5_000;

    public void readAsBatch(String fileName, Consumer<List<Transaction>> batchConsumer) {
        try (ExecutorService executor = Executors.newFixedThreadPool(4);
             Stream<String> lines = Files.lines(Path.of(fileName)).skip(1).limit(MAX_LIMITE)
        ) {
            Iterator<String> iterator = lines.iterator();
            List<String> lineBatch = new ArrayList<>(LINE_BATCH_SIZE);

            while (iterator.hasNext()) {
                lineBatch.add(iterator.next());

                if (lineBatch.size() >= LINE_BATCH_SIZE) {
                    IO.println("Executando line batch...");
                    List<String> currentLineBatch = List.copyOf(lineBatch);
                    executor.submit(() -> executeBach(currentLineBatch, batchConsumer));
                    lineBatch.clear();
                }
            }

            if (!lineBatch.isEmpty()) {
                IO.println("Executando line batch final...");
                List<String> currentLineBatch = List.copyOf(lineBatch);
                executor.submit(() -> executeBach(currentLineBatch, batchConsumer));
            }
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler o arquivo: " + fileName, e);
        }
    }

    private void executeBach(List<String> lineBatch, Consumer<List<Transaction>> batchConsumer) {
        List<Transaction> transactionList = lineBatch
                .stream()
                .map(this::parseToTransaction)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
        batchConsumer.accept(transactionList);
    }

    public void readAsStream(String fileName, Consumer<Transaction> consumer) {
        try (Stream<String> lines = Files.lines(Path.of(fileName))) {
            lines
                .skip(1)
                .limit(MAX_LIMITE)
                .map(this::parseToTransaction)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .forEach(consumer);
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
