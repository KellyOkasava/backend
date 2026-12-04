package app.dto;

import app.model.BuyerStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class BuyerCreateRequest {

    private BuyerStatus status;

    @NotNull(message = "Баланс кошелька обязателен")
    @Min(value = 0, message = "Баланс кошелька не может быть отрицательным")
    private Integer wallet;

    public BuyerCreateRequest() {
    }

    public BuyerCreateRequest(BuyerStatus status, Integer wallet) {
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
