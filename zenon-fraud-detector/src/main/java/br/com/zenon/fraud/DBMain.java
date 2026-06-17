package br.com.zenon.fraud;

public class DBMain {
    void main() {
        ConnectionFactory.getConnection();
        IO.println("Conexão com o BD criada com sucesso! \uD83D\uDE00");

        var repository = new TransactionSqlRepository();

        var transactionIngestor = new EficientTransactionIngestor();
        long startTime = System.nanoTime();

        transactionIngestor.readAsBatch("data/PS_20174392719_1491204439457_log.csv", repository::saveAll);

        IO.println("Iniciando a inserção de transações no BD...");
        long endTime = System.nanoTime();
        IO.println("Tempo de inserção no BD (ms): " + (endTime - startTime) / 1_000_000.0);

        repository.findByOriginName("C1231006815").ifPresentOrElse(
                IO::println, () -> IO.println("Transação não encontrada para origin: C1000001")
        );

        /*
            1. tempo JDBC em (ms) -> 487998
            2. tempo JDBC com Batch em (ms) -> 32774
            3. tempo JDBC com Batch e rewriteBatchedStatements em (ms) -> 17011
            4. tempo JDBC com Batch e rewriteBatchedStatements e lendo arquivo com Stream em (ms) -> 1958
            5. tempo JDBC com Batch e rewriteBatchedStatements e lendo arquivo com Stream e
                enviando linhas em batch de 5.000 em (ms) -> 1929
            6. tempo abordagem 4 + utilizando paralelismo em (ms) -> 1645

            tempo total todas as linhas por abordagem
                1 -> 86 horas
                2 -> 06 horas
                3 -> 03 horas
                4 -> 21 minutos
                5 -> 20 minutos
                6 -> 17 minutos

            total de linhas-> 6.362.620
        */
    }
}
