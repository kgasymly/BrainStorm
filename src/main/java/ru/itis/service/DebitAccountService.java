// DebitAccountService.java
package ru.itis.service;

import ru.itis.models.DebitAccount;

import java.math.BigDecimal;
import java.sql.SQLException;

public interface DebitAccountService {
    DebitAccount deposit(Integer accountId, BigDecimal amount) throws SQLException;
}