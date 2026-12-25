// CreditContractService.java
package ru.itis.service;

import ru.itis.models.CreditContract;

import java.math.BigDecimal;
import java.sql.SQLException;

public interface CreditContractService {
    CreditContract issueCredit(Integer clientId, BigDecimal amount, BigDecimal interestRate, Integer termMonths)
            throws SQLException;
}