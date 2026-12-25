// DebitAccountServiceImpl.java
package ru.itis.service;

import ru.itis.models.DebitAccount;
import ru.itis.repository.DebitAccountRepository;

import java.math.BigDecimal;
import java.sql.SQLException;

public class DebitAccountServiceImpl implements DebitAccountService {

    private final DebitAccountRepository debitAccountRepository;

    public DebitAccountServiceImpl(DebitAccountRepository debitAccountRepository) {
        this.debitAccountRepository = debitAccountRepository;
    }

    @Override
    public DebitAccount deposit(Integer accountId, BigDecimal amount) throws SQLException {
        if (accountId == null) {
            throw new IllegalArgumentException("Не указан счёт");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Сумма пополнения должна быть больше нуля");
        }

        DebitAccount account = debitAccountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Счёт не найден: " + accountId));

        BigDecimal newBalance = (account.getBalance() == null ? BigDecimal.ZERO : account.getBalance()).add(amount);
        debitAccountRepository.updateBalance(accountId, newBalance);
        account.setBalance(newBalance);
        return account;
    }
}