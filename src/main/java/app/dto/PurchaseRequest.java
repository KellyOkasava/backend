package app.dto;

import jakarta.validation.constraints.NotNull;

public class PurchaseRequest {

    @NotNull(message = "Поле buyerId обязательно для покупки")
    private Integer buyerId;

    private Integer bunId;
    private Integer quantity;

    public PurchaseRequest() {
    }

    public PurchaseRequest(Integer buyerId, Integer bunId, Integer quantity) {
        this.buyerId = buyerId;
        this.bunId = bunId;
        this.quantity = quantity;
    }

    public Integer getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(Integer buyerId) {
        this.buyerId = buyerId;
    }

    public Integer getBunId() {
        return bunId;
    }

    public void setBunId(Integer bunId) {
        this.bunId = bunId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
