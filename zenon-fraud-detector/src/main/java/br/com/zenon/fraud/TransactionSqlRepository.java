package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class TransactionSqlRepository implements TransactionRepository {

    public static final int JDBC_BATCH_SIZE = 1_000;

    @Override
    public void save(Transaction transaction) {
        String sql = """
                insert into `transaction` (step, type, amount, name_origin, old_balance_origin, new_balance_origin, name_recipient, old_balance_recipient, new_balance_recipient, is_fraud, is_fraud_flagged)
                values (?,?,?,?,?,?,?,?,?,?,?)
                """;

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, transaction.step());
            ps.setString(2, transaction.type().name());
            ps.setBigDecimal(3, transaction.amount());

            ps.setString(4, transaction.origen().name());
            ps.setBigDecimal(5, transaction.origen().oldbalance());
            ps.setBigDecimal(6, transaction.origen().newbalance());

            ps.setString(7, transaction.recipient().name());
            ps.setBigDecimal(8, transaction.recipient().oldbalance());
            ps.setBigDecimal(9, transaction.recipient().newbalance());

            ps.setBoolean(10, transaction.isFraud());
            ps.setBoolean(11, transaction.isFlaggedFraud());

            ps.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar transação: " + transaction, e);
        }
    }

    @Override
    public Optional<Transaction> findByOriginName(String originName) {
        String sql = """
                SELECT id, step, `type`, amount, name_origin, old_balance_origin, new_balance_origin,\s
                name_recipient, old_balance_recipient, new_balance_recipient, is_fraud, is_fraud_flagged
                FROM zenon_frauds.`transaction`
                WHERE name_origin = ?
                ORDER BY step
                LIMIT 1
                """;

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, originName);


            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Transaction transaction = mapResultSetTotransaction(rs);
                    return Optional.of(transaction);
                } else {
                    return Optional.empty();
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar transação com origem: " + originName, e);
        }
    }

    private Transaction mapResultSetTotransaction(ResultSet rs) {
        try {
            int step = rs.getInt("step");
            TransactionType type = TransactionType.valueOf(rs.getString("type"));
            BigDecimal amount = rs.getBigDecimal("amount");
            TransactionCustomer origin = new TransactionCustomer(
                    rs.getString("name_origin"),
                    rs.getBigDecimal("old_balance_origin"),
                    rs.getBigDecimal("new_balance_origin")
            );
            TransactionCustomer recipient = new TransactionCustomer(
                    rs.getString("name_recipient"),
                    rs.getBigDecimal("old_balance_recipient"),
                    rs.getBigDecimal("new_balance_recipient")
            );
            boolean isFruad = rs.getBoolean("is_fraud");
            boolean isFlaggedFraud = rs.getBoolean("is_fraud_flagged");
            return new Transaction(step, type, amount, origin, recipient, isFruad, isFlaggedFraud);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public void saveAll(List<Transaction> transactions) {
        String sql = """
            insert into `transaction` (
                step, type, amount, name_origin, old_balance_origin, new_balance_origin,
                name_recipient, old_balance_recipient, new_balance_recipient, is_fraud, is_fraud_flagged
            )
            values (?,?,?,?,?,?,?,?,?,?,?)
        """;

        try (Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            int count = 0;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for(Transaction t : transactions) {
                    ps.setInt(1, t.step());
                    ps.setString(2, t.type().name());
                    ps.setBigDecimal(3, t.amount());

                    ps.setString(4, t.origen().name());
                    ps.setBigDecimal(5, t.origen().oldbalance());
                    ps.setBigDecimal(6, t.origen().newbalance());

                    ps.setString(7, t.recipient().name());
                    ps.setBigDecimal(8, t.recipient().oldbalance());
                    ps.setBigDecimal(9, t.recipient().newbalance());

                    ps.setBoolean(10, t.isFraud());
                    ps.setBoolean(11, t.isFlaggedFraud());

                    ps.addBatch();
                    count++;

                    if (count % JDBC_BATCH_SIZE == 0) {
                        IO.println("Executando batch...");
                        ps.executeBatch();
                        conn.commit();
                    }
                }

                IO.println("Executando batch Final...");
                ps.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new RuntimeException("Erro ao executar rollback", ex);
                }
                throw new RuntimeException("Erro ao salvar transação", e);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao conectar com o BD...", e);
        }
    }
}
