package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class TransactionSqlRepository implements TransactionRepository {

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
}
