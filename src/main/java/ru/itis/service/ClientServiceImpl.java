// ClientServiceImpl.java
package ru.itis.service;

import ru.itis.models.Client;
import ru.itis.repository.ClientRepository;

import java.sql.SQLException;

public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;

    public ClientServiceImpl(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Override
    public Client addClient(String firstName, String lastName, String phone, String email) throws SQLException {
        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("Не указано имя клиента");
        }
        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Не указана фамилия клиента");
        }

        Client client = Client.builder()
                .firstName(firstName.trim())
                .lastName(lastName.trim())
                .phone(phone == null ? null : phone.trim())
                .email(email == null ? null : email.trim())
                .build();

        return clientRepository.save(client);
    }
}