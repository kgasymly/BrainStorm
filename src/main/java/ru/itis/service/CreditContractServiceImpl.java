// CreditContractServiceImpl.java
package ru.itis.service;

import ru.itis.models.CreditContract;
import ru.itis.repository.ClientRepository;
import ru.itis.repository.CreditContractRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class CreditContractServiceImpl implements CreditContractService {

    private final CreditContractRepository creditContractRepository;
    private final ClientRepository clientRepository;

    public CreditContractServiceImpl(CreditContractRepository creditContractRepository,
                                     ClientRepository clientRepository) {
        this.creditContractRepository = creditContractRepository;
        this.clientRepository = clientRepository;
    }

    @Override
    public CreditContract issueCredit(Integer clientId, BigDecimal amount, BigDecimal interestRate, Integer termMonths)
            throws SQLException {
        if (clientId == null) {
            throw new IllegalArgumentException("Не указан клиент");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Сумма кредита должна быть больше нуля");
        }
        if (interestRate == null || interestRate.signum() < 0) {
            throw new IllegalArgumentException("Процентная ставка не может быть отрицательной");
        }
        if (termMonths == null || termMonths <= 0) {
            throw new IllegalArgumentException("Срок кредита должен быть больше нуля");
        }
        if (clientRepository.findById(clientId).isEmpty()) {
            throw new IllegalArgumentException("Клиент не найден: " + clientId);
        }

        CreditContract contract = CreditContract.builder()
                .clientId(clientId)
                .amount(amount)
                .interestRate(interestRate)
                .termMonths(termMonths)
                .status("active")
                .issuedAt(LocalDateTime.now())
                .build();

        return creditContractRepository.save(contract);
    }
}