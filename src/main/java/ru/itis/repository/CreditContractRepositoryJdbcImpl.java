// CreditContractRepositoryJdbcImpl.java
package ru.itis.repository;

import ru.itis.models.CreditContract;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CreditContractRepositoryJdbcImpl implements CreditContractRepository {

    private final DataSource dataSource;

    private static final String SQL_SELECT_BY_ID =
            "SELECT id, client_id, amount, interest_rate, term_months, status, issued_at " +
                    "FROM credit_contracts WHERE id = ?";
    private static final String SQL_SELECT_BY_CLIENT =
            "SELECT id, client_id, amount, interest_rate, term_months, status, issued_at " +
                    "FROM credit_contracts WHERE client_id = ? ORDER BY id DESC";
    private static final String SQL_INSERT =
            "INSERT INTO credit_contracts (client_id, amount, interest_rate, term_months, status, issued_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";

    public CreditContractRepositoryJdbcImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public CreditContract save(CreditContract contract) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_INSERT)) {
            preparedStatement.setInt(1, contract.getClientId());
            preparedStatement.setBigDecimal(2, contract.getAmount());
            preparedStatement.setBigDecimal(3, contract.getInterestRate());
            if (contract.getTermMonths() == null) {
                preparedStatement.setNull(4, Types.INTEGER);
            } else {
                preparedStatement.setInt(4, contract.getTermMonths());
            }
            preparedStatement.setString(5, contract.getStatus() == null ? "active" : contract.getStatus());
            if (contract.getIssuedAt() == null) {
                preparedStatement.setNull(6, Types.TIMESTAMP);
            } else {
                preparedStatement.setTimestamp(6, Timestamp.valueOf(contract.getIssuedAt()));
            }

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    contract.setId(resultSet.getInt("id"));
                }
            }
            return contract;
        }
    }

    @Override
    public Optional<CreditContract> findById(Integer id) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SELECT_BY_ID)) {
            preparedStatement.setInt(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        }
    }

    @Override
    public List<CreditContract> findByClientId(Integer clientId) throws SQLException {
        List<CreditContract> result = new ArrayList<>();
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

    private CreditContract map(ResultSet resultSet) throws SQLException {
        Timestamp issuedAt = resultSet.getTimestamp("issued_at");
        return CreditContract.builder()
                .id(resultSet.getInt("id"))
                .clientId(resultSet.getInt("client_id"))
                .amount(resultSet.getBigDecimal("amount"))
                .interestRate(resultSet.getBigDecimal("interest_rate"))
                .termMonths(resultSet.getInt("term_months"))
                .status(resultSet.getString("status"))
                .issuedAt(issuedAt != null ? issuedAt.toLocalDateTime() : null)
                .build();
    }
}