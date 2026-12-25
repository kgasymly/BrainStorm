// DebitAccountRepository.java
package ru.itis.repository;

import ru.itis.models.DebitAccount;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface DebitAccountRepository {
    DebitAccount save(DebitAccount account) throws SQLException;
    Optional<DebitAccount> findById(Integer id) throws SQLException;
    List<DebitAccount> findByClientId(Integer clientId) throws SQLException;
    void updateBalance(Integer accountId, BigDecimal balance) throws SQLException;
}