package app.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum BuyerStatus {
    STANDART,
    VIP,
    ADMIN;

    @JsonCreator
    public static BuyerStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            return STANDART;
        }
        try {
            return BuyerStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Недопустимый статус: " + value + ". Разрешены: STANDART, VIP, ADMIN");
        }
    }
}
