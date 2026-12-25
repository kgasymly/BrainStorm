// ClientService.java
package ru.itis.service;

import ru.itis.models.Client;

import java.sql.SQLException;

public interface ClientService {
    Client addClient(String firstName, String lastName, String phone, String email) throws SQLException;
}