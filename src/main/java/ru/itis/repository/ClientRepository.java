// ClientRepository.java
package ru.itis.repository;

import ru.itis.models.Client;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ClientRepository {
    Client save(Client client) throws SQLException;
    Optional<Client> findById(Integer id) throws SQLException;
    List<Client> findAll() throws SQLException;
}