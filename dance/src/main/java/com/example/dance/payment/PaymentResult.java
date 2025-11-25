package com.example.dance.payment;

public sealed interface PaymentResult permits PaymentResult.Success, PaymentResult.Failure {
    record Success(String txId) implements PaymentResult {}
    record Failure(String reason) implements PaymentResult {}
}

