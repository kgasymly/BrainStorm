// ClientRepositoryJdbcImpl.java
package ru.itis.repository;

import ru.itis.models.Client;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientRepositoryJdbcImpl implements ClientRepository {

    private final DataSource dataSource;

    private static final String SQL_SELECT_BY_ID =
            "SELECT id, first_name, last_name, phone, email FROM clients WHERE id = ?";
    private static final String SQL_SELECT_ALL =
            "SELECT id, first_name, last_name, phone, email FROM clients ORDER BY id";
    private static final String SQL_INSERT =
            "INSERT INTO clients (first_name, last_name, phone, email) VALUES (?, ?, ?, ?) RETURNING id";

    public ClientRepositoryJdbcImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Client save(Client client) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_INSERT)) {
            preparedStatement.setString(1, client.getFirstName());
            preparedStatement.setString(2, client.getLastName());
            preparedStatement.setString(3, client.getPhone());
            preparedStatement.setString(4, client.getEmail());

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    client.setId(resultSet.getInt("id"));
                }
            }
            return client;
        }
    }

    @Override
    public Optional<Client> findById(Integer id) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SELECT_BY_ID)) {
            preparedStatement.setInt(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Client> findAll() throws SQLException {
        List<Client> result = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL_SELECT_ALL);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()) {
                result.add(map(resultSet));
            }
        }
        return result;
    }

    private Client map(ResultSet resultSet) throws SQLException {
        return Client.builder()
                .id(resultSet.getInt("id"))
                .firstName(resultSet.getString("first_name"))
                .lastName(resultSet.getString("last_name"))
                .phone(resultSet.getString("phone"))
                .email(resultSet.getString("email"))
                .build();
    }
}