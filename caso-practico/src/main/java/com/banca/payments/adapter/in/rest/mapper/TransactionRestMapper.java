package com.banca.payments.adapter.in.rest.mapper;

import com.banca.payments.adapter.in.rest.dto.TransactionResponse;
import com.banca.payments.domain.model.Transaction;
import org.springframework.stereotype.Component;

/**
 * Maps between Transaction domain model and REST DTOs.
 */
@Component
public class TransactionRestMapper {

    public TransactionResponse toResponse(Transaction transaction) {
        TransactionResponse response = new TransactionResponse();
        response.setId(transaction.getId());
        response.setIdempotencyKey(transaction.getIdempotencyKey());
        response.setSourceAccountId(transaction.getSourceAccountId().getValue());
        response.setDestinationAccountId(transaction.getDestinationAccountId().getValue());
        response.setAmount(transaction.getMoney().getAmount());
        response.setCurrency(transaction.getMoney().getCurrency().name());
        response.setStatus(transaction.getStatus().name());
        response.setCreatedAt(transaction.getCreatedAt());
        response.setUpdatedAt(transaction.getUpdatedAt());
        return response;
    }
}
