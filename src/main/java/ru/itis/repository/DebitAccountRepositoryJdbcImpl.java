// DebitAccountRepositoryJdbcImpl.java
package ru.itis.repository;

import ru.itis.models.DebitAccount;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DebitAccountRepositoryJdbcImpl implements DebitAccountRepository {

    private final DataSource dataSource;

    private static final String SQL_SELECT_BY_ID =
            "SELECT id, client_id, balance, created_at FROM debit_accounts WHERE id = ?";
    private static final String SQL_SELECT_BY_CLIENT =
            "SELECT id, client_id, balance, created_at FROM debit_accounts WHERE client_id = ? ORDER BY id";
    private static final String SQL_INSERT =
            "INSERT INTO debit_accounts (client_id, balance, created_at) VALUES (?, ?, ?) RETURNING id";
    private static final String SQL_UPDATE_BALANCE =
            "UPDATE debit_accounts SET balance = ? WHERE id = ?";

    public DebitAccountRepositoryJdbcImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public DebitAccount save(DebitAccount account) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_INSERT)) {
            preparedStatement.setInt(1, account.getClientId());
            preparedStatement.setBigDecimal(2, account.getBalance() == null ? BigDecimal.ZERO : account.getBalance());
            if (account.getCreatedAt() == null) {
                preparedStatement.setNull(3, Types.TIMESTAMP);
            } else {
                preparedStatement.setTimestamp(3, Timestamp.valueOf(account.getCreatedAt()));
            }

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    account.setId(resultSet.getInt("id"));
                }
            }
            return account;
        }
    }

    @Override
    public Optional<DebitAccount> findById(Integer id) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SELECT_BY_ID)) {
            preparedStatement.setInt(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        }
    }

    @Override
    public List<DebitAccount> findByClientId(Integer clientId) throws SQLException {
        List<DebitAccount> result = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SELECT_BY_CLIENT)) {
            preparedStatement.setInt(1, clientId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    result.add(map(resultSet));
                }
            }
        }
        return result;
    }

    @Override
    public void updateBalance(Integer accountId, BigDecimal balance) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_UPDATE_BALANCE)) {
            preparedStatement.setBigDecimal(1, balance);
            preparedStatement.setInt(2, accountId);
            preparedStatement.executeUpdate();
        }
    }

    private DebitAccount map(ResultSet resultSet) throws SQLException {
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        return DebitAccount.builder()
                .id(resultSet.getInt("id"))
                .clientId(resultSet.getInt("client_id"))
                .balance(resultSet.getBigDecimal("balance"))
                .createdAt(createdAt != null ? createdAt.toLocalDateTime() : null)
                .build();
    }
}