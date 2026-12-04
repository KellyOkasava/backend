package app.dto;

import app.model.BuyerStatus;

public record PurchaseResponse(
        String message,
        int buyerId,
        BuyerStatus buyerStatus,
        int boughtCount,
        int totalPrice,
        int remainingWallet,
        int remainingStock
) {
}
