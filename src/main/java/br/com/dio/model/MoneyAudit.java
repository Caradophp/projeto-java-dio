package br.com.dio.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record MoneyAudit (
        UUID transactionId,
        BankService TargetService,
        String description,
        OffsetDateTime createdAt
){
}
