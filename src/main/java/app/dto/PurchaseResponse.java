package app.dto;

import app.model.BuyerStatus;

import java.util.List;

public record PurchaseResponse(
        String message,
        int buyerId,
        BuyerStatus buyerStatus,
        int boughtCount,
        int totalPrice,
        int remainingWallet,
        int remainingStock,
        List<Integer> createdOrderIds
) {
}