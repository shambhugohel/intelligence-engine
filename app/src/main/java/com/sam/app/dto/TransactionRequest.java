package com.sam.app.dto;

public record TransactionRequest(String transactionId,
                                 Double amount,
                                 String currency,
                                 String merchant,
                                 String paymentMethod,
                                 String userId) {

}
