package app.dto;

import app.model.BuyerStatus;

import java.time.OffsetDateTime;

public record OrderResponse(
        int id,
        int buyerId,
        BuyerStatus buyerStatus,
        Integer bunId,
        String bunName,
        int bunPriceSnapshot,
        int totalPaid,
        String comment,
        OffsetDateTime createdAt
) {
}