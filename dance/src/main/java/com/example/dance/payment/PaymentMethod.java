package com.example.dance.payment;

import com.example.dance.model.Money;

public interface PaymentMethod {
    PaymentResult pay(Money amount);

    default PaymentResult payWithReceipt(Money amount) {
        var result = pay(amount);
        if (result instanceof PaymentResult.Success s) {
            printReceipt(s.txId(), amount);
        }
        return result;
    }

    static PaymentMethod card(String cardNumber) {
        return amount -> {
            // naive simulated card payment
            if (cardNumber == null || cardNumber.isBlank()) return new PaymentResult.Failure("Invalid card");
            return new PaymentResult.Success("tx-" + System.nanoTime());
        };
    }

    private static void printReceipt(String txId, Money amount) {
        System.out.println("Receipt: tx=" + txId + " amount=" + amount);
    }
}

