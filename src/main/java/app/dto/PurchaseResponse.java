package app.dto;

public record PurchaseResponse(
        String message,
        int buyerId,
        String buyerStatus,
        int boughtCount,
        int totalPrice,
        int remainingWallet,
        int remainingStock
) {
}
