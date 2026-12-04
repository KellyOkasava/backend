package app.dto;

import app.model.BuyerStatus;
import jakarta.validation.constraints.Min;

public class BuyerUpdateRequest {

    private BuyerStatus status;

    @Min(value = 0, message = "Баланс не может быть отрицательным")
    private Integer wallet;

    public BuyerUpdateRequest() {
    }

    public BuyerUpdateRequest(BuyerStatus status, Integer wallet) {
        this.status = status;
        this.wallet = wallet;
    }

    public BuyerStatus getStatus() {
        return status;
    }

    public void setStatus(BuyerStatus status) {
        this.status = status;
    }

    public Integer getWallet() {
        return wallet;
    }

    public void setWallet(Integer wallet) {
        this.wallet = wallet;
    }
}
