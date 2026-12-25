// dto/CreditForm.java
package ru.itis.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreditForm {
    private Integer clientId;
    private BigDecimal amount;
    private BigDecimal interestRate;
    private Integer termMonths;
}