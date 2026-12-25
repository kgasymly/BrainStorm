// dto/DepositForm.java
package ru.itis.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DepositForm {
    private Integer accountId;
    private BigDecimal amount;
}