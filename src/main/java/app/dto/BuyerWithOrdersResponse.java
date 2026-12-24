package app.dto;

import app.model.BuyerStatus;

import java.util.List;

public record BuyerWithOrdersResponse(
        int id,
        BuyerStatus status,
        int wallet,
        int ordersCount,
        List<OrderResponse> orders
) {
}