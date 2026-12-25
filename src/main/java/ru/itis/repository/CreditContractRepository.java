// CreditContractRepository.java
package ru.itis.repository;

import ru.itis.models.CreditContract;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface CreditContractRepository {
    CreditContract save(CreditContract contract) throws SQLException;
    Optional<CreditContract> findById(Integer id) throws SQLException;
    List<CreditContract> findByClientId(Integer clientId) throws SQLException;
}